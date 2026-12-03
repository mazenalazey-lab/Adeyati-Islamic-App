package com.example

import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import com.google.gson.GsonBuilder
import com.google.gson.reflect.TypeToken
import com.example.data.QuranSura
import kotlinx.coroutines.runBlocking

@RunWith(AndroidJUnit4::class)
@Config(sdk = [33])
class RegexFixTest {
    @Test
    fun testRawJsonParse() = runBlocking {
        val gson = GsonBuilder().create()
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val rawJson = context.assets.open("quran.json").bufferedReader().use { it.readText() }
        
        val qType = object : TypeToken<List<QuranSura>>() {}.type
        val quranSuras: List<QuranSura> = gson.fromJson(rawJson, qType)
        org.junit.Assert.assertEquals(114, quranSuras.size)
        println("Suras loaded successfully: " + quranSuras.size)
        println("Surah 6 Ayah 78: " + quranSuras[5].ayas[77].text)
    }
}
