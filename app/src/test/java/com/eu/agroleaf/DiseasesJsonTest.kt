package com.eu.agroleaf

import org.json.JSONArray
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

// Guards assets/diseases.json (Nazim's content). The app builds its database from this file on
// first start, so a broken edit would break the Disease List and the Result screen.
class DiseasesJsonTest {

    private val all: JSONArray =
        JSONArray(File("src/main/assets/diseases.json").readText(Charsets.UTF_8))

    private val ids = (0 until all.length()).map { all.getJSONObject(it).getString("id") }

    @Test
    fun ids_areUnique() {
        assertEquals(ids.size, ids.toSet().size)
    }

    // Every class the AI model can answer must have an entry, or the Result screen has no text
    @Test
    fun everyModelClass_hasAnEntry() {
        for (classId in ModelConfig.CLASSES) {
            assertTrue("diseases.json has no entry for '$classId'", classId in ids)
        }
    }

    @Test
    fun notSureMessage_exists() {
        assertTrue("not_sure" in ids)
    }

    @Test
    fun everyEntry_hasBothNames() {
        for (i in 0 until all.length()) {
            val item = all.getJSONObject(i)
            val name = item.getJSONObject("name")
            assertTrue("${item.getString("id")}: English name empty", name.getString("en").isNotBlank())
            assertTrue("${item.getString("id")}: Bangla name empty", name.getString("bn").isNotBlank())
        }
    }

    // A real disease card must explain itself: at least one symptom in both languages
    @Test
    fun diseases_haveSymptomsInBothLanguages() {
        for (i in 0 until all.length()) {
            val item = all.getJSONObject(i)
            val id = item.getString("id")
            if (id in com.eu.agroleaf.data.AgroDatabase.NOT_DISEASES) continue
            val symptoms = item.getJSONArray("symptoms")
            assertTrue("$id: no symptoms", symptoms.length() > 0)
            for (s in 0 until symptoms.length()) {
                assertTrue("$id: symptom $s missing en", symptoms.getJSONObject(s).optString("en").isNotBlank())
                assertTrue("$id: symptom $s missing bn", symptoms.getJSONObject(s).optString("bn").isNotBlank())
            }
        }
    }
}
