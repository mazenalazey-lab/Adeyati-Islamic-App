package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = DataRepository(application)
    private val database = AppDatabase.getDatabase(application)
    private val favoritesDao = database.favoritesDao()
    private val bookmarksDao = database.bookmarksDao()
    private val prefsManager = UserPreferencesManager(application)

    private val _readingFontSize = MutableStateFlow(prefsManager.getReadingFontSize())
    val readingFontSize: StateFlow<Float> = _readingFontSize.asStateFlow()
    private val _tajweedEnabled = MutableStateFlow(prefsManager.isTajweedEnabled())
    val tajweedEnabled: StateFlow<Boolean> = _tajweedEnabled.asStateFlow()
    private val _lastRead = MutableStateFlow<LastRead?>(prefsManager.getLastRead())
    val lastRead: StateFlow<LastRead?> = _lastRead.asStateFlow()

    fun getReadingFontSize() = _readingFontSize.value
    fun saveReadingFontSize(size: Float) {
        val safe = size.coerceIn(16f, 42f)
        _readingFontSize.value = safe
        prefsManager.saveReadingFontSize(safe)
    }
    fun isTajweedEnabled() = _tajweedEnabled.value
    fun setTajweedEnabled(enabled: Boolean) {
        _tajweedEnabled.value = enabled
        prefsManager.setTajweedEnabled(enabled)
    }
    fun saveLastRead(suraId: Int, ayahId: Int, page: Int) {
        prefsManager.saveLastRead(suraId, ayahId, page)
        _lastRead.value = LastRead(suraId, ayahId, page)
    }

    private val _isDataLoaded = MutableStateFlow(false)
    val isDataLoaded: StateFlow<Boolean> = _isDataLoaded.asStateFlow()

    init
 {
        viewModelScope.launch {
            repository.loadData()
            _isDataLoaded.value = true
        }
    }

    val quranSuras get() = repository.quranSuras
    val categories get() = repository.categories
    fun getUiDuas(type: String): List<UiDua> = repository.getAllUiDuas(type)





fun buildUiDua(duaId: String): UiDua? =
    repository.buildUiDua(duaId)
    fun getCategoryDuas(categoryId: String): List<UiDua> {
        val cat = categories.find { it.id == categoryId } ?: return emptyList()
        return cat.duaIds.mapNotNull { repository.buildUiDua(it.duaId) }
    }

    fun getAyahText(surah: Int, ayah: Int) = repository.getAyahText(surah, ayah)

    fun getTajweedAnnotations(surah: Int, ayah: Int): List<TajweedAnnotation> =
        repository.getTajweedAnnotations(surah, ayah)

    fun getSura(suraId: Int) = quranSuras.find { it.id == suraId }
    fun getAyahsByPage(pageNumber: Int) = repository.getAyahsByPage(pageNumber)

    val favorites = favoritesDao.getAllFavorites()
    fun isFavorite(id: String) = favoritesDao.isFavorite(id)
    fun toggleFavorite(id: String, type: String, isFav: Boolean) {
        viewModelScope.launch {
            if (isFav) favoritesDao.removeFavorite(FavoriteEntity(id, type))
            else favoritesDao.addFavorite(FavoriteEntity(id, type))
        }
    }

    val bookmarks = bookmarksDao.observeAll()
    fun isBookmarked(suraId: Int, ayahId: Int) = bookmarksDao.exists(suraId, ayahId)
    fun saveBookmark(
        suraId: Int,
        ayahId: Int,
        page: Int,
        note: String = "",
        onResult: ((Boolean) -> Unit)? = null
    ) {
        viewModelScope.launch {
            val saved = runCatching {
                bookmarksDao.insert(
                    BookmarkEntity(suraId = suraId, ayahId = ayahId, page = page, note = note)
                )
            }.isSuccess
            onResult?.invoke(saved)
        }
    }
    fun updateBookmarkNote(id: Long, note: String) {
        viewModelScope.launch { bookmarksDao.updateNote(id, note) }
    }
    fun deleteBookmark(id: Long) {
        viewModelScope.launch { bookmarksDao.delete(id) }
    }

    suspend fun searchQuran(query: String, surahId: Int? = null): List<Pair<QuranSura, QuranAyah>> =
        withContext(kotlinx.coroutines.Dispatchers.Default) {
            if (query.isBlank()) return@withContext emptyList()
            val results = mutableListOf<Pair<QuranSura, QuranAyah>>()
            val normalizedQuery = normalizeArabicText(query)
            for (sura in quranSuras.filter { surahId == null || it.id == surahId }) {
                for (ayah in sura.ayas) {
                    val text = normalizeArabicText(ayah.textSearch ?: ayah.text)
                    if (text.contains(normalizedQuery)) results.add(sura to ayah)
                }
            }
            results
        }

    fun search(query: String): SearchResults {
        if (query.isBlank()) return SearchResults(emptyList(), emptyList(), emptyList())
        val duaResults = mutableListOf<UiDua>()
        val suraResults = mutableListOf<QuranSura>()
        val ayahResults = mutableListOf<Pair<QuranSura, QuranAyah>>()
        val qLow = query.lowercase()
        val normalizedQuery = normalizeArabicText(query)
        val allDuas = repository.getAllUiDuas("quranic") + repository.getAllUiDuas("prophets")
        duaResults.addAll(allDuas.filter {
            it.title.lowercase().contains(qLow) ||
                it.meaning.lowercase().contains(qLow) ||
                it.subtitle?.lowercase()?.contains(qLow) == true ||
                it.quranText.contains(query)
        })
        for (sura in quranSuras) {
            if (sura.name.contains(query) || sura.id.toString() == query) suraResults.add(sura)
            for (ayah in sura.ayas) {
                if (normalizeArabicText(ayah.text).contains(normalizedQuery) ||
                    ayah.id.toString() == query) ayahResults.add(sura to ayah)
            }
        }
        return SearchResults(duaResults.distinctBy { it.id }, suraResults, ayahResults)
    }
}

data class SearchResults(
    val duas: List<UiDua>,
    val suras: List<QuranSura>,
    val ayahs: List<Pair<QuranSura, QuranAyah>>
)
