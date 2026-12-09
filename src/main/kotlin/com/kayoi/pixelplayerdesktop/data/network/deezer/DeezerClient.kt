package com.kayoi.pixelplayerdesktop.data.network.deezer

import com.kayoi.pixelplayerdesktop.BuildConfig
import com.kayoi.pixelplayerdesktop.utils.DesktopPathProvider
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.security.MessageDigest
import java.util.Collections
import java.util.LinkedHashMap
import java.util.concurrent.ConcurrentHashMap

/**
 * Resolves artist portraits from Deezer and stores small copies in the app cache.
 *
 * The cache is deliberately disposable: it lives under the operating system's cache
 * directory, is capped by size/count, and can be rebuilt at any time.
 */
object DeezerClient {
    private const val MAX_IMAGE_BYTES = 2 * 1024 * 1024
    private const val MAX_API_RESPONSE_BYTES = 1024 * 1024
    private const val MAX_DISK_CACHE_BYTES = 64L * 1024L * 1024L
    private const val MAX_DISK_CACHE_FILES = 500
    private const val NEGATIVE_CACHE_TTL_MS = 15L * 60L * 1000L

    private val json = Json { ignoreUnknownKeys = true }
    private val memoryCache = Collections.synchronizedMap(
        object : LinkedHashMap<String, String>(100, 0.75f, true) {
            override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, String>?): Boolean {
                return size > 100
            }
        }
    )
    private val cacheDir: File by lazy {
        File(DesktopPathProvider.cacheDir, "artist_cache").apply { mkdirs() }
    }
    private val failedArtists = ConcurrentHashMap<String, Long>()
    private val inFlight = ConcurrentHashMap<String, Deferred<String?>>()
    private val requestScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val networkPermits = Semaphore(permits = 3)
    private val cacheLock = Any()
    @Volatile private var cachePruned = false

    suspend fun getArtistImageUrl(
        artistName: String,
        fetchEnabled: Boolean = true
    ): String? = withContext(Dispatchers.IO) {
        if (artistName.isBlank()) return@withContext null

        val normalized = artistName.trim().lowercase()
        memoryCache[normalized]?.let { return@withContext it }

        pruneCacheOnce()
        val diskFile = getCacheFile(normalized)
        if (diskFile.isFile && diskFile.length() in 1..MAX_IMAGE_BYTES.toLong()) {
            diskFile.setLastModified(System.currentTimeMillis())
            val path = diskFile.absolutePath
            memoryCache[normalized] = path
            return@withContext path
        }

        if (!fetchEnabled) return@withContext null

        val failedAt = failedArtists[normalized]
        if (failedAt != null) {
            if (System.currentTimeMillis() - failedAt < NEGATIVE_CACHE_TTL_MS) {
                return@withContext null
            }
            failedArtists.remove(normalized, failedAt)
        }

        val pending = inFlight.computeIfAbsent(normalized) {
            requestScope.async {
                networkPermits.withPermit {
                    fetchAndCacheArtistImage(artistName.trim(), normalized, diskFile)
                }
            }
        }
        pending.invokeOnCompletion {
            inFlight.remove(normalized, pending)
        }

        pending.await()
    }

    private suspend fun fetchAndCacheArtistImage(
        artistName: String,
        normalized: String,
        diskFile: File
    ): String? {
        try {
            val encodedName = URLEncoder.encode(artistName, "UTF-8")
            val apiUrl = "https://api.deezer.com/search/artist?q=$encodedName&limit=5"
            val responseText = readTextResponse(apiUrl) ?: return markFailed(normalized)
            val root = json.parseToJsonElement(responseText).jsonObject
            val dataArray = root["data"]?.jsonArray
            val matchedArtist = dataArray?.asSequence()
                ?.mapNotNull { runCatching { it.jsonObject }.getOrNull() }
                ?.firstOrNull { artistObject ->
                    artistObject["name"]?.jsonPrimitive?.content
                        ?.trim()
                        ?.equals(artistName, ignoreCase = true) == true
                }

            // A medium portrait is enough for the artist cards and avoids storing
            // unnecessarily large originals. Fall back only when medium is absent.
            val imageUrl = matchedArtist?.let { artistObject ->
                sequenceOf("picture_medium", "picture", "picture_big")
                    .mapNotNull { key ->
                        artistObject[key]?.jsonPrimitive?.content
                            ?.takeIf(String::isNotBlank)
                    }
                    .firstOrNull()
            }?.takeUnless { url ->
                url.contains("/artist//") ||
                    url.contains("2a96cbd8b46e442fc41c2b86b821562f")
            } ?: return markFailed(normalized)

            val bytes = downloadImage(imageUrl) ?: return markFailed(normalized)
            synchronized(cacheLock) {
                val tempFile = File.createTempFile("artist_", ".tmp", cacheDir)
                try {
                    tempFile.writeBytes(bytes)
                    if (diskFile.exists()) diskFile.delete()
                    if (!tempFile.renameTo(diskFile)) {
                        tempFile.copyTo(diskFile, overwrite = true)
                        tempFile.delete()
                    }
                    diskFile.setLastModified(System.currentTimeMillis())
                    pruneDiskCacheLocked()
                } finally {
                    if (tempFile.exists()) tempFile.delete()
                }
            }

            failedArtists.remove(normalized)
            val path = diskFile.absolutePath
            memoryCache[normalized] = path
            return path
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            return markFailed(normalized)
        }
    }

    private fun readTextResponse(url: String): String? {
        val connection = URL(url).openConnection() as HttpURLConnection
        return try {
            connection.requestMethod = "GET"
            connection.connectTimeout = 5_000
            connection.readTimeout = 5_000
            connection.instanceFollowRedirects = true
            connection.setRequestProperty(
                "User-Agent",
                "PixelPlayerDesktop/${BuildConfig.APP_VERSION_NAME}"
            )
            if (connection.responseCode != HttpURLConnection.HTTP_OK) return null
            if (connection.contentLengthLong > MAX_API_RESPONSE_BYTES) return null
            connection.inputStream.use { input ->
                val bytes = input.readNBytes(MAX_API_RESPONSE_BYTES + 1)
                if (bytes.size > MAX_API_RESPONSE_BYTES) null
                else bytes.toString(Charsets.UTF_8)
            }
        } finally {
            connection.disconnect()
        }
    }

    private fun downloadImage(url: String): ByteArray? {
        val connection = URL(url).openConnection() as HttpURLConnection
        return try {
            connection.requestMethod = "GET"
            connection.connectTimeout = 8_000
            connection.readTimeout = 8_000
            connection.instanceFollowRedirects = true
            connection.setRequestProperty(
                "User-Agent",
                "PixelPlayerDesktop/${BuildConfig.APP_VERSION_NAME}"
            )
            if (connection.responseCode != HttpURLConnection.HTTP_OK) return null
            if (connection.contentLengthLong > MAX_IMAGE_BYTES) return null
            connection.inputStream.use { input ->
                input.readNBytes(MAX_IMAGE_BYTES + 1).takeIf { it.isNotEmpty() && it.size <= MAX_IMAGE_BYTES }
            }
        } finally {
            connection.disconnect()
        }
    }

    private fun markFailed(normalized: String): String? {
        failedArtists[normalized] = System.currentTimeMillis()
        memoryCache.remove(normalized)
        return null
    }

    private fun pruneCacheOnce() {
        if (cachePruned) return
        synchronized(cacheLock) {
            if (!cachePruned) {
                pruneDiskCacheLocked()
                cachePruned = true
            }
        }
    }

    private fun pruneDiskCacheLocked() {
        val files = cacheDir.listFiles()?.filter { it.isFile } ?: return
        val validFiles = mutableListOf<File>()
        var totalBytes = 0L

        files.forEach { file ->
            val size = file.length()
            val isInvalidCacheEntry = file.name.endsWith(".tmp") ||
                size <= 0L ||
                size > MAX_IMAGE_BYTES.toLong()
            if (isInvalidCacheEntry) {
                file.delete()
            } else {
                validFiles += file
                totalBytes += size
            }
        }

        var remainingFiles = validFiles.size
        if (totalBytes <= MAX_DISK_CACHE_BYTES && remainingFiles <= MAX_DISK_CACHE_FILES) return

        for (file in validFiles.sortedBy { it.lastModified() }) {
            if (totalBytes <= MAX_DISK_CACHE_BYTES && remainingFiles <= MAX_DISK_CACHE_FILES) break
            val size = file.length()
            if (file.delete()) {
                totalBytes -= size
                remainingFiles--
            }
        }
    }

    private fun getCacheFile(normalizedName: String): File {
        val hash = MessageDigest.getInstance("MD5")
            .digest(normalizedName.toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }
        return File(cacheDir, "artist_$hash.jpg")
    }

    fun clearCache() {
        memoryCache.clear()
        failedArtists.clear()
    }
}
