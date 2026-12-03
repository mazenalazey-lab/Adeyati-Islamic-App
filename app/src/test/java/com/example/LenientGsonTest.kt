package com.example

import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import com.example.data.DataRepository
import kotlinx.coroutines.runBlocking
import com.google.gson.GsonBuilder
import com.google.gson.reflect.TypeToken
import com.example.data.QuranSura

@RunWith(AndroidJUnit4::class)
@Config(sdk = [33])
class LenientGsonTest {
    @Test
    fun testLenientGson() = runBlocking {
        val gson = GsonBuilder().setLenient().create()
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val quranJson = context.assets.open("quran.json").bufferedReader().use { it.readText() }
        val qType = object : TypeToken<List<QuranSura>>() {}.type
        try {
            val quranSuras: List<QuranSura> = gson.fromJson(quranJson, qType)
            println("Suras loaded: " + quranSuras.size)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
