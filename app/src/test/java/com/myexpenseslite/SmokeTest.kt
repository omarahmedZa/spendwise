package com.myexpenseslite

import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class SmokeTest {
    @Test
    fun `app name is Spendwise`() {
        val stringsXml = File("src/main/res/values/strings.xml").readText()
        assertTrue(
            "Expected app_name to be Spendwise",
            stringsXml.contains("<string name=\"app_name\">Spendwise</string>")
        )
    }
}
