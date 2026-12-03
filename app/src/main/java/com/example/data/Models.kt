package com.example.data

import com.google.gson.annotations.SerializedName

data class QuranSura(
    val id: Int,
    val name: String,
    val tname: String,
    val ename: String,
    val type: String,
    @SerializedName("total_ayas") val totalAyas: Int,
    val ayas: List<QuranAyah>
)

data class QuranAyah(
    val id: Int,
    val text: String,
    @SerializedName("text_search") val textSearch: String?,
    val bismillah: String?,
    val page: Int
)

data class AyahRef(
    val surahNumber: Int,
    val ayahNumber: Int
)

data class QuranicDua(
    val id: String,
    val title: String,
    val meaning: String,
    val ayahReferences: List<AyahRef>,
    val categories: List<String>? = null
)

data class ProphetDua(
    val id: String,
    val prophet: String,
    val title: String? = null,
    val meaning: String,
    val ayahReferences: List<AyahRef>,
    val categories: List<String>? = null
)

data class DuaCategory(
    val id: String,
    val nameArabic: String,
    val description: String,
    val duaIds: List<DuaRef>
)

data class DuaRef(
    val duaId: String,
    val reason: String
)

// UI wrapper for a Dua (unifying Quranic and Prophet)
data class UiDua(
    val id: String,
    val title: String,
    val subtitle: String?, // For prophet name or extra info
    val meaning: String,
    val ayahReferences: List<AyahRef>,
    val quranText: String // fetched from quran.json
)


data class TajweedAyahAnnotations(
    val surah: Int,
    val ayah: Int,
    val annotations: List<TajweedAnnotation>
)

data class TajweedAnnotation(
    val start: Int,
    val end: Int,
    val rule: String
)
