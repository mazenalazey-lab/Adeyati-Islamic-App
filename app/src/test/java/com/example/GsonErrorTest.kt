package com.example

import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(sdk = [33])
class GsonErrorTest {
    @Test
    fun testGsonNoError() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val text = context.assets.open("quran.json").bufferedReader().use { it.readText() }
        val gson = com.google.gson.Gson()
        val qType = object : com.google.gson.reflect.TypeToken<List<com.example.data.QuranSura>>() {}.type
        val suras: List<com.example.data.QuranSura> = gson.fromJson(text, qType)
        org.junit.Assert.assertEquals(114, suras.size)
        println("Standard Gson successfully parsed all 114 suras without errors.")
    }
}
