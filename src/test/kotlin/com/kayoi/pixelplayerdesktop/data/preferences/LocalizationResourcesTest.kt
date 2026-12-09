package com.kayoi.pixelplayerdesktop.data.preferences

import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class LocalizationResourcesTest {
    private val stringTag = Regex("""<string\s+name="([^"]+)"[^>]*>(.*?)</string>""", RegexOption.DOT_MATCHES_ALL)
    private val formatToken = Regex("""%(?:[0-9]+\$)?[sd]""")

    @Test
    fun englishAndSpanishResourcesHaveIdenticalKeysAndPlaceholders() {
        val english = readResources("src/main/composeResources/values/strings.xml")
        val spanish = readResources("src/main/composeResources/values-es/strings.xml")

        assertEquals(english.keys, spanish.keys, "Every English string must have a Spanish translation and vice versa.")

        english.forEach { (key, englishValue) ->
            val spanishValue = spanish.getValue(key)
            assertTrue(englishValue.isNotBlank(), "English resource '$key' must not be blank.")
            assertTrue(spanishValue.isNotBlank(), "Spanish resource '$key' must not be blank.")
            assertEquals(
                formatToken.findAll(englishValue).map { it.value }.toList(),
                formatToken.findAll(spanishValue).map { it.value }.toList(),
                "Format placeholders must match for '$key'."
            )
        }
    }

    private fun readResources(path: String): Map<String, String> {
        val file = File(path)
        assertTrue(file.isFile, "Missing localization resource file: $path")
        val matches = stringTag.findAll(file.readText()).toList()
        val keys = matches.map { it.groupValues[1] }
        assertEquals(keys.size, keys.toSet().size, "Duplicate string resource key in $path.")
        return matches.associate { it.groupValues[1] to it.groupValues[2] }
    }
}
