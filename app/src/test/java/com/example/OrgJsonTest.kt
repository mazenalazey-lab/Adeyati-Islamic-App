package com.example

import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.json.JSONArray

@RunWith(AndroidJUnit4::class)
@Config(sdk = [33])
class OrgJsonTest {
    @Test
    fun testOrgJson() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val text = context.assets.open("quran.json").bufferedReader().use { it.readText() }
        try {
            val jsonArray = JSONArray(text)
            println("Suras loaded: " + jsonArray.length())
        } catch (e: Exception) {
            e.printStackTrace()
            throw e
        }
    }
}
