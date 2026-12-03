package com.example

import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import com.example.data.DataRepository
import kotlinx.coroutines.runBlocking

@RunWith(AndroidJUnit4::class)
@Config(sdk = [33])
class LoadDataTest {
    @Test
    fun testLoadData() = runBlocking {
        val repo = DataRepository(ApplicationProvider.getApplicationContext())
        repo.loadData()
        println("Suras loaded: " + repo.quranSuras.size)
        org.junit.Assert.assertEquals(114, repo.quranSuras.size)
        val totalAyas = repo.quranSuras.sumOf { it.ayas.size }
        println("Ayas loaded: $totalAyas")
        org.junit.Assert.assertEquals(6236, totalAyas)
        org.junit.Assert.assertEquals(20, repo.quranicDuas.size)
        org.junit.Assert.assertEquals(41, repo.prophetDuas.size)
        org.junit.Assert.assertEquals(20, repo.categories.size)
        
        // Verify ayah text retrieval
        val alFatiha1 = repo.getAyahText(1, 1)
       org.junit.Assert.assertEquals(
    "بِسْمِ ٱللَّهِ ٱلرَّحْمَـٰنِ ٱلرَّحِيمِ",
    alFatiha1
)
        val baqarah1 = repo.getAyahText(2, 1)
        org.junit.Assert.assertEquals("الٓمٓ", baqarah1)
        
        // Verify UI dua text generation from quran.json
        val uiDua = repo.buildUiDua(repo.quranicDuas[0].id)
        org.junit.Assert.assertNotNull(uiDua)
        org.junit.Assert.assertTrue(uiDua!!.quranText.isNotEmpty())
        println("Dua text successfully verified from quran.json: ${uiDua.quranText.take(50)}...")
    }
}
