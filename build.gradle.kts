import java.net.URI
import java.nio.ByteBuffer
import java.nio.ByteOrder
import org.gradle.api.tasks.testing.Test

plugins {
    kotlin("jvm") version "2.4.20"
    kotlin("plugin.serialization") version "2.4.20"
    id("org.jetbrains.compose") version "1.12.1"
    id("org.jetbrains.kotlin.plugin.compose") version "2.4.20"
}

val appVersionName: String = providers.gradleProperty("APP_VERSION_NAME").getOrElse("0.1.0")
val appVersionCode: Int = providers.gradleProperty("APP_VERSION_CODE").map { it.toIntOrNull() ?: 1 }.getOrElse(1)

// Compose Desktop strictly enforces "MAJOR.MINOR.BUILD" numeric format (max 3 parts)
val windowsVersion: String = run {
    val base = appVersionName.substringBefore("-").trim()
    val parts = base.split(".").mapNotNull { it.toIntOrNull() }
    val major = parts.getOrElse(0) { 1 }
    val minor = parts.getOrElse(1) { 0 }
    val patch = parts.getOrElse(2) { 0 }
    "$major.$minor.$patch"
}

group = "com.kayoi.pixelplayerdesktop"
version = appVersionName

repositories {
    google()
    mavenCentral()
    maven("https://jitpack.io")
}

dependencies {
    implementation(compose.desktop.currentOs)
    implementation(compose.material3)
    implementation(compose.components.resources)
    implementation("androidx.navigationevent:navigationevent-compose:1.1.1")

    // Native Windows multi-touch and Surface Pen input for Compose Desktop.
    implementation("dev.nihildigit:compose-windows-touch:0.1.0")

    // Coroutines
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.10.1")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-swing:1.10.1")

    // Serialization
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.8.0")
    implementation("org.yaml:snakeyaml:2.4")

    // HTTP Client (OkHttp)
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("com.squareup.okhttp3:logging-interceptor:4.12.0")

    // DI (Koin)
    implementation("io.insert-koin:koin-core:4.0.2")
    implementation("io.insert-koin:koin-compose:4.0.2")

    // Database (SQLite JDBC)
    implementation("org.xerial:sqlite-jdbc:3.47.2.0")

    // Audio Tag Reader & libmpv Audio Engine
    implementation("net.jthink:jaudiotagger:3.0.1")
    implementation("org.gagravarr:vorbis-java-core:0.8")
    implementation("net.java.dev.jna:jna:5.16.0")
    implementation("net.java.dev.jna:jna-platform:5.16.0")
    implementation("io.methvin:directory-watcher:0.19.1")

    // Reorderable LazyList
    implementation("sh.calvin.reorderable:reorderable:2.4.3")

    // MaterialKolor (M3 Dynamic Colors & Quantizer)
    implementation("com.materialkolor:material-kolor:2.0.2")

    // Lyrics Romanization
    implementation("com.atilika.kuromoji:kuromoji-ipadic:0.9.0")
    implementation("com.belerweb:pinyin4j:2.5.1")
    implementation("com.ibm.icu:icu4j:76.1")

    // FileKit (Native File & Directory Picker)
    implementation("io.github.vinceglb:filekit-dialogs:0.16.0")

    // Testing
    testImplementation(kotlin("test"))
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.10.1")
}

configurations.all {
    resolutionStrategy.dependencySubstitution {
        substitute(module("net.java.dev.jna:jna-jpms"))
            .using(module("net.java.dev.jna:jna:5.19.1"))
        substitute(module("net.java.dev.jna:jna-platform-jpms"))
            .using(module("net.java.dev.jna:jna-platform:5.19.1"))
        substitute(module("org.jetbrains.androidx.navigationevent:navigationevent-compose"))
            .using(module("androidx.navigationevent:navigationevent-compose:1.1.1"))
        substitute(module("org.jetbrains.androidx.navigationevent:navigationevent-compose-desktop"))
            .using(module("androidx.navigationevent:navigationevent-compose-desktop:1.1.1"))
    }
}

val generateBuildConfig = tasks.register("generateBuildConfig") {
    val outputDir = layout.buildDirectory.dir("generated/sources/buildConfig/main")
    val vName = appVersionName
    val vCode = appVersionCode

    inputs.property("versionName", vName)
    inputs.property("versionCode", vCode)
    outputs.dir(outputDir)

    doLast {
        val dir = outputDir.get().asFile
        val file = File(dir, "com/kayoi/pixelplayerdesktop/BuildConfig.kt")
        file.parentFile.mkdirs()
        file.writeText(
            """
            package com.kayoi.pixelplayerdesktop

            object BuildConfig {
                const val APP_NAME: String = "PixelPlayer"
                const val APP_VERSION_NAME: String = "$vName"
                const val APP_VERSION_CODE: Int = $vCode
                const val APPLICATION_ID: String = "com.kayoi.pixelplayerdesktop"
            }
            """.trimIndent() + "\n"
        )
    }
}

kotlin {
    // The native pointer bridge uses the finalized Foreign Function & Memory API (JDK 22+).
    jvmToolchain(23)
    sourceSets.getByName("main").kotlin.srcDir(generateBuildConfig)
}

val functionalTestLauncher = javaToolchains.launcherFor {
    // Compile/package with JDK 25 for the FFM touch bridge, but execute tests on JDK 21.
    // Microsoft OpenJDK 25.0.5 ARM64 currently crashes inside KERNELBASE while running
    // the existing native-backed test suite; tests do not need the FFM runtime.
    languageVersion.set(JavaLanguageVersion.of(21))
}

tasks.test {
    useJUnitPlatform()
    javaLauncher.set(functionalTestLauncher)
    jvmArgs("--enable-native-access=ALL-UNNAMED")
    maxParallelForks = 1
}

// CI runs functional tests; timing-sensitive benchmarks remain available via the full "test" task.
tasks.register<Test>("ciTest") {
    group = "verification"
    description = "Runs functional tests without timing-sensitive benchmarks."
    dependsOn("testClasses")
    testClassesDirs = sourceSets["test"].output.classesDirs
    classpath = sourceSets["test"].runtimeClasspath
    useJUnitPlatform()
    javaLauncher.set(functionalTestLauncher)
    jvmArgs("--enable-native-access=ALL-UNNAMED")
    maxParallelForks = 1
    exclude("**/*Benchmark*")
}

tasks.register<JavaExec>("runCli") {
    group = "application"
    description = "Runs the CLI debug verification runner"
    mainClass.set("com.kayoi.pixelplayerdesktop.cli.CliRunnerKt")
    classpath = sourceSets["main"].runtimeClasspath
    standardInput = System.`in`
}

compose.desktop {
    application {
        mainClass = "MainKt"

        jvmArgs(
            "-Dfile.encoding=UTF-8",
            "--enable-native-access=ALL-UNNAMED",
            "-Dsun.jnu.encoding=UTF-8",
            "-Djna.encoding=UTF-8",
            "-Xms48m",
            "-Xmx384m",
            "-XX:+UseG1GC",
            "-XX:G1HeapRegionSize=4m",
            "-XX:MinHeapFreeRatio=20",
            "-XX:MaxHeapFreeRatio=40",
            "-XX:G1PeriodicGCInterval=3000",
            "-XX:+UseStringDeduplication"
        )

        buildTypes.release.proguard {
            configurationFiles.from(project.file("proguard-rules.pro"))
        }

        nativeDistributions {
            modules(
                "java.sql",
                "java.naming",
                "java.desktop",
                "jdk.unsupported",
                "jdk.security.auth",
                "jdk.crypto.ec",
                "jdk.net",
                "java.instrument"
            )
            appResourcesRootDir.set(project.layout.projectDirectory.dir("src/main/resources-packaged"))

            targetFormats(org.jetbrains.compose.desktop.application.dsl.TargetFormat.Exe)

            packageName = "PixelPlayer"
            packageVersion = windowsVersion
            description = "PixelPlayer Desktop - Modern Material 3 Music Player"
            vendor = "PixelPlayer"
            copyright = "Copyright (C) 2026 Theo Vilardo"

            windows {
                iconFile.set(project.file("src/main/resources/icons/icon.ico"))
                packageVersion = windowsVersion
                exePackageVersion = windowsVersion
                menuGroup = "PixelPlayer"
                upgradeUuid = "d7bfb9d0-6243-4f9e-a81d-e4b5efc4e723"
            }

        }
    }
}

tasks.register("setupMpvWindows") {
    group = "mpv"
    description = "Downloads and bundles the native libmpv build for Windows"
    val targetDir = layout.projectDirectory.dir("src/main/resources-packaged/windows/mpv").asFile
    val mpvArch = when (System.getProperty("os.arch").lowercase()) {
        "aarch64", "arm64" -> "aarch64"
        else -> throw GradleException("PixelPlayer is built only on native Windows ARM64. Detected JVM architecture: " + System.getProperty("os.arch"))
    }
    val mpvUrl = "https://github.com/shinchiro/mpv-winbuild-cmake/releases/download/20261021/mpv-dev-$mpvArch-20261021-git-e471496c56.7z"
    val downloadDir = layout.buildDirectory.dir("downloads").get().asFile
    val archiveFile = downloadDir.resolve("mpv-dev-$mpvArch.7z")

    outputs.dir(targetDir)
    onlyIf {
        val dll = targetDir.resolve("libmpv-2.dll")
        val expectedMachine = 0xAA64
        val isCorrectArchitecture = runCatching {
            if (!dll.isFile || dll.length() < 0x40) {
                false
            } else {
                val bytes = dll.readBytes()
                val peOffset = ByteBuffer.wrap(bytes)
                    .order(ByteOrder.LITTLE_ENDIAN)
                    .getInt(0x3c)
                if (peOffset < 0 || peOffset + 6 > bytes.size) {
                    false
                } else {
                    val machine = ByteBuffer.wrap(bytes)
                        .order(ByteOrder.LITTLE_ENDIAN)
                        .getShort(peOffset + 4).toInt() and 0xffff
                    machine == expectedMachine
                }
            }
        }.getOrDefault(false)
        !isCorrectArchitecture
    }

    doLast {
        downloadDir.mkdirs()
        targetDir.mkdirs()
        if (!archiveFile.exists()) {
            println("Downloading libmpv Windows $mpvArch from $mpvUrl...")
            val tempFile = downloadDir.resolve("mpv-dev-$mpvArch.7z.part")
            tempFile.delete()
            URI(mpvUrl).toURL().openStream().use { input ->
                tempFile.outputStream().use { output -> input.copyTo(output) }
            }
            if (!tempFile.renameTo(archiveFile)) {
                tempFile.copyTo(archiveFile, overwrite = true)
                tempFile.delete()
            }
        }

        val candidates = listOf(
            "7z",
            "C:\\Program Files\\7-Zip\\7z.exe",
            "C:\\Program Files (x86)\\7-Zip\\7z.exe"
        )
        val sevenZip = candidates.firstOrNull { bin ->
            try {
                ProcessBuilder(bin, "-h")
                    .redirectErrorStream(true)
                    .redirectOutput(ProcessBuilder.Redirect.DISCARD)
                    .start()
                    .waitFor() == 0
            } catch (_: Exception) {
                false
            }
        } ?: throw GradleException("7-Zip (7z) not found. Please install 7-Zip (e.g. 'winget install 7zip.7zip' or https://www.7-zip.org/)")

        println("Extracting libmpv to $targetDir...")
        val cmd = listOf(sevenZip, "e", "-y", archiveFile.absolutePath, "-o${targetDir.absolutePath}", "libmpv-2.dll")
        val process = ProcessBuilder(cmd).redirectErrorStream(true).start()
        val output = process.inputStream.bufferedReader().readText()
        val exitCode = process.waitFor()
        if (exitCode != 0) {
            archiveFile.delete()
            throw GradleException("Failed to extract libmpv archive with 7z (exit code $exitCode):\n$output")
        }

        val dll = targetDir.resolve("libmpv-2.dll")
        if (!dll.exists()) {
            throw GradleException("libmpv-2.dll was not extracted from the Windows $mpvArch archive.")
        }
        val bytes = dll.readBytes()
        if (bytes.size < 0x40) {
            throw GradleException("The extracted libmpv-2.dll is too small to be a valid PE binary.")
        }
        val peOffset = ByteBuffer.wrap(bytes)
            .order(ByteOrder.LITTLE_ENDIAN)
            .getInt(0x3c)
        if (peOffset < 0 || peOffset + 6 > bytes.size) {
            throw GradleException("The extracted libmpv-2.dll has an invalid PE header.")
        }
        val machine = ByteBuffer.wrap(bytes)
            .order(ByteOrder.LITTLE_ENDIAN)
            .getShort(peOffset + 4).toInt() and 0xffff
        val expectedMachine = if (mpvArch == "aarch64") 0xAA64 else 0x8664
        if (machine != expectedMachine) {
            throw GradleException(
                "Wrong libmpv architecture: expected $mpvArch (PE 0x${expectedMachine.toString(16)}), " +
                    "got PE 0x${machine.toString(16)}."
            )
        }
        println("Verified libmpv Windows $mpvArch (PE 0x${machine.toString(16)}).")
    }
}

tasks.matching {
    it.name.contains("Resource", ignoreCase = true) ||
    it.name.startsWith("package") ||
    it.name == "createDistributable"
}.configureEach {
    if (name != "setupMpvWindows") {
        dependsOn("setupMpvWindows")
    }
}

compose.resources {
    packageOfResClass = "com.kayoi.pixelplayerdesktop.generated.resources"
    generateResClass = always
}


