package com.example.data

import android.content.Context
import android.util.Log
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.google.gson.stream.JsonReader
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class DataRepository(private val context: Context) {
    private val gson = Gson()
    @Volatile private var tajweedByAyah: Map<Pair<Int, Int>, List<TajweedAnnotation>> = emptyMap()
    
    private var cachedSuraId: Int = -1
    private var cachedSuraTafsir: Map<String, String>? = null

    
    var quranSuras: List<QuranSura> = emptyList()
        private set
        
    var quranicDuas: List<QuranicDua> = emptyList()
        private set
        
    var prophetDuas: List<ProphetDua> = emptyList()
        private set
        
    var categories: List<DuaCategory> = emptyList()
        private set

    suspend fun loadData() = withContext(Dispatchers.IO) {
        if (quranSuras.isNotEmpty()) return@withContext

        quranSuras = loadJsonSafely("quran.json", object : TypeToken<List<QuranSura>>() {}.type) ?: emptyList()
        quranicDuas = loadJsonSafely("duas/quranic_duas.json", object : TypeToken<List<QuranicDua>>() {}.type) ?: emptyList()
        prophetDuas = loadJsonSafely("duas/prophets_duas.json", object : TypeToken<List<ProphetDua>>() {}.type) ?: emptyList()
        categories = loadJsonSafely("duas/categories.json", object : TypeToken<List<DuaCategory>>() {}.type) ?: emptyList()
        val tajweedRows = loadJsonSafely("tajweed_annotations.json", object : TypeToken<List<TajweedAyahAnnotations>>() {}.type).orEmpty()
        tajweedByAyah = tajweedRows.associate { row ->
            (row.surah to row.ayah) to row.annotations.filter { it.start >= 0 && it.end > it.start }
        }
        if (quranSuras.isEmpty()) {
            throw IllegalStateException("تعذر تحميل نص القرآن من ملفات التطبيق")
        }
    }

    private fun <T> loadJsonSafely(fileName: String, typeOfT: java.lang.reflect.Type): T? {
        return try {
            context.assets.open(fileName).bufferedReader().use { reader ->
                gson.fromJson(reader, typeOfT)
            }
        } catch (e: Exception) {
            Log.e("DataRepository", "Critical parsing failure for file: $fileName", e)
            null
        }
    }

    fun getTajweedAnnotations(surah: Int, ayah: Int): List<TajweedAnnotation> =
        tajweedByAyah[surah to ayah].orEmpty()

    fun getAyahText(surah: Int, ayah: Int): String {
        val s = quranSuras.find { it.id == surah } ?: return ""
        return s.ayas.find { it.id == ayah }?.text ?: ""
    }

    fun getAyahsByPage(pageNumber: Int): List<Pair<QuranSura, QuranAyah>> {
        val result = mutableListOf<Pair<QuranSura, QuranAyah>>()
        for (sura in quranSuras) {
            for (ayah in sura.ayas) {
                if (ayah.page == pageNumber) {
                    result.add(Pair(sura, ayah))
                } else if (ayah.page > pageNumber) {
                    break
                }
            }
        }
        return result
    }

    fun buildUiDua(duaId: String): UiDua? {
        val qDua = quranicDuas.find { it.id == duaId }
        if (qDua != null) {
            val combinedText = qDua.ayahReferences.joinToString(" ۝ ") { ref ->
                getAyahText(ref.surahNumber, ref.ayahNumber)
            } + " ۝"
            return UiDua(qDua.id, qDua.title, null, qDua.meaning, qDua.ayahReferences, combinedText)
        }
        
        val pDua = prophetDuas.find { it.id == duaId }
        if (pDua != null) {
            val combinedText = pDua.ayahReferences.joinToString(" ۝ ") { ref ->
                getAyahText(ref.surahNumber, ref.ayahNumber)
            } + " ۝"
            return UiDua(pDua.id, pDua.title ?: "دعاء ${pDua.prophet}", pDua.prophet, pDua.meaning, pDua.ayahReferences, combinedText)
        }
        
        return null
    }

    fun getAllUiDuas(type: String): List<UiDua> {
        return when (type) {
            "quranic" -> quranicDuas.mapNotNull { buildUiDua(it.id) }
            "prophets" -> prophetDuas.mapNotNull { buildUiDua(it.id) }
            else -> emptyList()
        }
    }
}
