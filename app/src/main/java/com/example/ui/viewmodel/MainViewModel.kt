package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.AudioPlayerState
import com.example.audio.QuranAudioController
import com.example.data.local.PreferencesManager
import com.example.data.local.QuranDatabase
import com.example.data.local.UserPreferences
import com.example.data.model.AyahEntity
import com.example.data.model.BookmarkEntity
import com.example.data.model.DownloadRecordEntity
import com.example.data.model.KhatmahEntity
import com.example.data.model.MushafStyle
import com.example.data.model.QuranCatalog
import com.example.data.model.ReadingSessionEntity
import com.example.data.model.ScrollDirectionMode
import com.example.data.model.TafsirEntryEntity
import com.example.data.remote.QuranApiService
import com.example.data.repository.QuranRepository
import com.example.ui.theme.MushafBgTheme
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

enum class SessionSortOrder(val labelAr: String) {
    NEWEST("الأحدث"),
    LONGEST("الأطول وقتاً"),
    MOST_PAGES("الأكثر صفحات"),
    BY_TYPE("حسب النوع")
}

data class DailyReadingSummary(
    val dayKey: Long,
    val labelAr: String,
    val dateFormatted: String,
    val totalMinutes: Int,
    val totalPages: Int,
    val sessions: List<ReadingSessionEntity>
)

data class ReadingStatsUiState(
    val todayMinutes: Int = 0,
    val todayPages: Int = 0,
    val yesterdayMinutes: Int = 0,
    val yesterdayPages: Int = 0,
    val totalMinutes: Int = 0,
    val totalPages: Int = 0,
    val last7Days: List<DailyReadingSummary> = emptyList()
)

data class SearchUiState(
    val query: String = "",
    val isSearching: Boolean = false,
    val results: List<AyahEntity> = emptyList(),
    val usedOnlineSearch: Boolean = false,
    val hasSearched: Boolean = false
)

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val database = QuranDatabase.getInstance(application)
    private val preferencesManager = PreferencesManager(application)
    private val apiService = QuranApiService(application)
    private val repository = QuranRepository(
        context = application,
        dao = database.quranDao(),
        preferencesManager = preferencesManager,
        apiService = apiService
    )
    val audioController = QuranAudioController(application, apiService)

    val preferences: StateFlow<UserPreferences> = repository.preferences
        .stateIn(viewModelScope, SharingStarted.Eagerly, UserPreferences())

    private val _currentPage = MutableStateFlow(1)
    val currentPage: StateFlow<Int> = _currentPage.asStateFlow()

    private val _highlightedAyahKey = MutableStateFlow<String?>(null)
    val highlightedAyahKey: StateFlow<String?> = _highlightedAyahKey.asStateFlow()

    private val _isPageLoading = MutableStateFlow(false)
    val isPageLoading: StateFlow<Boolean> = _isPageLoading.asStateFlow()

    private val _pageNetworkMessage = MutableStateFlow<String?>(null)
    val pageNetworkMessage: StateFlow<String?> = _pageNetworkMessage.asStateFlow()

    val currentPageAyahs: StateFlow<List<AyahEntity>> = _currentPage
        .flatMapLatest { page -> repository.observePageAyahs(page) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Tafsir sheet state
    private val _selectedTafsirAyah = MutableStateFlow<AyahEntity?>(null)
    val selectedTafsirAyah: StateFlow<AyahEntity?> = _selectedTafsirAyah.asStateFlow()

    private val _isTafsirLoading = MutableStateFlow(false)
    val isTafsirLoading: StateFlow<Boolean> = _isTafsirLoading.asStateFlow()

    val currentTafsirEntries: StateFlow<List<TafsirEntryEntity>> = combine(
        _currentPage,
        _selectedTafsirAyah,
        preferences
    ) { page, selectedAyah, prefs ->
        val surahNum = selectedAyah?.surahNumber ?: QuranCatalog.surahForPage(page).number
        surahNum to prefs.selectedTafsirId
    }.flatMapLatest { (surahNum, tafsirId) ->
        repository.observeTafsirForSurah(surahNum, tafsirId)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val audioState: StateFlow<AudioPlayerState> = audioController.state

    val bookmarks: StateFlow<List<BookmarkEntity>> = repository.allBookmarks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val isCurrentPageBookmarked: StateFlow<Boolean> = combine(_currentPage, bookmarks) { page, list ->
        list.any { it.page == page }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val khatmat: StateFlow<List<KhatmahEntity>> = repository.allKhatmat
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val downloads: StateFlow<List<DownloadRecordEntity>> = repository.allDownloads
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val cachedSurahNumbers: StateFlow<Set<Int>> = repository.cachedSurahNumbers
        .map { it.toSet() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    val readingStats: StateFlow<ReadingStatsUiState> = combine(
        repository.allSessions,
        preferences
    ) { sessions, prefs ->
        computeReadingStats(sessions, prefs.startOfDayHour)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ReadingStatsUiState())

    private val _sessionSortOrder = MutableStateFlow(SessionSortOrder.NEWEST)
    val sessionSortOrder: StateFlow<SessionSortOrder> = _sessionSortOrder.asStateFlow()

    private val _searchState = MutableStateFlow(SearchUiState())
    val searchState: StateFlow<SearchUiState> = _searchState.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private var pageEnterTimestamp = System.currentTimeMillis()
    private var lastAutoLoggedPage = 1

    init {
        viewModelScope.launch {
            repository.ensureInitialized()
            val savedPage = preferences.value.lastReadPage
            _currentPage.value = savedPage
            lastAutoLoggedPage = savedPage
            fetchPageIfNeeded(savedPage)
        }
    }

    fun navigateToPage(page: Int, highlightSurah: Int? = null, highlightAyah: Int? = null) {
        val target = page.coerceIn(1, 604)
        val previousPage = _currentPage.value
        val now = System.currentTimeMillis()
        val elapsedSec = ((now - pageEnterTimestamp) / 1000L).toInt()
        if (previousPage != target && elapsedSec >= 20) {
            val surah = QuranCatalog.surahForPage(previousPage)
            viewModelScope.launch {
                repository.logReadingSession(
                    surahNumber = surah.number,
                    fromPage = previousPage,
                    toPage = previousPage,
                    durationMinutes = (elapsedSec / 60).coerceAtLeast(1),
                    readingType = "تلاوة"
                )
            }
        }
        pageEnterTimestamp = now
        _currentPage.value = target
        _highlightedAyahKey.value = if (highlightSurah != null && highlightAyah != null) {
            "$highlightSurah:$highlightAyah"
        } else null

        viewModelScope.launch {
            preferencesManager.setLastReadPage(target)
            // Update active Khatmah automatically if user advances forward
            val activeKhatmah = khatmat.value.firstOrNull { it.isActive && !it.isCompleted }
            if (activeKhatmah != null && target > activeKhatmah.currentPage && target - activeKhatmah.currentPage <= 15) {
                repository.updateKhatmahProgress(activeKhatmah, target)
            }
            fetchPageIfNeeded(target)
        }
    }

    private suspend fun fetchPageIfNeeded(page: Int) {
        _pageNetworkMessage.value = null
        // Always try background hydration if page ayahs are sparse/empty
        _isPageLoading.value = true
        val res = repository.ensurePageLoaded(page)
        _isPageLoading.value = false
        if (res.isFailure && currentPageAyahs.value.isEmpty()) {
            _pageNetworkMessage.value = "هذه الصفحة غير محمّلة محلياً حالياً. اتصل بالإنترنت لتنزيلها، أو انتقل إلى الصفحات المحفوظة (١، ٤٢، ٥٦٢-٥٦٤، ٥٩٦-٦٠٤)."
        }
    }

    fun retryLoadCurrentPage() {
        viewModelScope.launch { fetchPageIfNeeded(_currentPage.value) }
    }

    fun openTafsirForAyah(ayah: AyahEntity?) {
        _selectedTafsirAyah.value = ayah
        val surahNum = ayah?.surahNumber ?: QuranCatalog.surahForPage(_currentPage.value).number
        val tafsirId = preferences.value.selectedTafsirId
        viewModelScope.launch {
            _isTafsirLoading.value = true
            repository.ensureTafsirLoaded(surahNum, tafsirId)
            _isTafsirLoading.value = false
        }
    }

    fun closeTafsir() {
        _selectedTafsirAyah.value = null
    }

    fun selectTafsirSource(tafsirId: String) {
        viewModelScope.launch {
            preferencesManager.setSelectedTafsir(tafsirId)
            val surahNum = _selectedTafsirAyah.value?.surahNumber
                ?: QuranCatalog.surahForPage(_currentPage.value).number
            _isTafsirLoading.value = true
            repository.ensureTafsirLoaded(surahNum, tafsirId)
            _isTafsirLoading.value = false
        }
    }

    fun toggleCurrentPageBookmark() {
        val page = _currentPage.value
        viewModelScope.launch {
            if (isCurrentPageBookmarked.value) {
                repository.removeBookmark(page)
                showToast("تمت إزالة العلامة المرجعية")
            } else {
                repository.toggleBookmark(page)
                showToast("تم حفظ علامة مرجعية في صفحة ${QuranCatalog.toArabicDigits(page)}")
            }
        }
    }

    fun playSurahAudio(surahNumber: Int) {
        audioController.playSurah(surahNumber, preferences.value.selectedReciterId)
    }

    fun setReciter(reciterId: String) {
        viewModelScope.launch {
            preferencesManager.setSelectedReciter(reciterId)
            audioController.setReciter(reciterId)
        }
    }

    // Downloads
    fun downloadSurahText(surahNumber: Int) {
        viewModelScope.launch {
            val res = repository.downloadSurahText(surahNumber)
            if (res.isSuccess) {
                showToast("تم تنزيل سورة ${QuranCatalog.surahByNumber(surahNumber).nameAr} للقراءة بدون إنترنت")
            } else {
                showToast("تعذر تنزيل السورة. تحقق من الاتصال بالإنترنت")
            }
        }
    }

    fun downloadTafsirForSurah(surahNumber: Int, tafsirId: String) {
        viewModelScope.launch {
            val res = repository.ensureTafsirLoaded(surahNumber, tafsirId)
            if (res.isSuccess) {
                showToast("تم حفظ التفسير للعمل بدون إنترنت")
            } else {
                showToast("تعذر تنزيل التفسير. تحقق من الاتصال بالإنترنت")
            }
        }
    }

    fun downloadSurahAudio(surahNumber: Int, reciterId: String = preferences.value.selectedReciterId) {
        viewModelScope.launch {
            val res = repository.downloadSurahAudio(surahNumber, reciterId)
            if (res.isSuccess) {
                showToast("تم تحميل تلاوة سورة ${QuranCatalog.surahByNumber(surahNumber).nameAr}")
            } else {
                showToast("تعذر تحميل الملف الصوتي. تحقق من الاتصال بالإنترنت")
            }
        }
    }

    fun downloadStarterOfflinePack() {
        viewModelScope.launch {
            val popularSurahs = listOf(1, 18, 36, 55, 56, 67, 78, 112, 113, 114)
            var successCount = 0
            popularSurahs.forEach { surahNum ->
                if (repository.downloadSurahText(surahNum).isSuccess) {
                    repository.ensureTafsirLoaded(surahNum, preferences.value.selectedTafsirId)
                    successCount++
                }
            }
            showToast(
                if (successCount > 0) "تم تنزيل $successCount سور مختارة مع تفسيرها بدون إنترنت"
                else "تعذر الاتصال بالخادم حالياً، السور المدمجة متاحة بدون إنترنت"
            )
        }
    }

    fun deleteDownload(record: DownloadRecordEntity) {
        viewModelScope.launch {
            repository.deleteDownload(record)
            showToast("تم حذف الملف المحمّل")
        }
    }

    // Reading Log & Khatmat
    fun logManualSession(
        surahNumber: Int,
        fromPage: Int,
        toPage: Int,
        durationMinutes: Int,
        readingType: String
    ) {
        viewModelScope.launch {
            repository.logReadingSession(surahNumber, fromPage, toPage, durationMinutes, readingType)
            val activeKhatmah = khatmat.value.firstOrNull { it.isActive && !it.isCompleted }
            if (activeKhatmah != null && toPage > activeKhatmah.currentPage) {
                repository.updateKhatmahProgress(activeKhatmah, toPage)
            }
            showToast("تم تسجيل جلسة القراءة في السجل")
        }
    }

    fun deleteReadingSession(id: Long) {
        viewModelScope.launch {
            repository.deleteReadingSession(id)
        }
    }

    fun setSessionSortOrder(order: SessionSortOrder) {
        _sessionSortOrder.value = order
    }

    fun createKhatmah(title: String, trackType: String, targetDailyPages: Int, startPage: Int = 1) {
        viewModelScope.launch {
            repository.createKhatmah(
                title = title.ifBlank { "ختمة $trackType" },
                trackType = trackType,
                targetDailyPages = targetDailyPages,
                startPage = startPage
            )
            showToast("تمت إضافة الختمة وتفعيلها")
        }
    }

    fun updateKhatmahPage(khatmah: KhatmahEntity, newPage: Int) {
        viewModelScope.launch {
            repository.updateKhatmahProgress(khatmah, newPage)
            if (newPage >= 604) {
                showToast("مبارك! أتممت الختمة — تقبّل الله وجعلها في ميزان أبي رحمه الله")
            }
        }
    }

    fun activateKhatmah(id: Long) {
        viewModelScope.launch { repository.activateKhatmah(id) }
    }

    fun deleteKhatmah(id: Long) {
        viewModelScope.launch { repository.deleteKhatmah(id) }
    }

    // Search
    fun updateSearchQuery(q: String) {
        _searchState.update { it.copy(query = q) }
    }

    fun executeSearch(queryOverride: String? = null) {
        val q = (queryOverride ?: _searchState.value.query).trim()
        if (q.length < 2) {
            showToast("أدخل كلمتين أو حرفين على الأقل للبحث")
            return
        }
        viewModelScope.launch {
            _searchState.update { it.copy(query = q, isSearching = true, hasSearched = true) }
            val (results, usedOnline) = repository.searchQuran(q)
            _searchState.update {
                it.copy(
                    isSearching = false,
                    results = results,
                    usedOnlineSearch = usedOnline
                )
            }
        }
    }

    // Preferences
    fun setBgTheme(theme: MushafBgTheme) {
        viewModelScope.launch { preferencesManager.setBgTheme(theme) }
    }

    fun setMushafStyle(style: MushafStyle) {
        viewModelScope.launch { preferencesManager.setMushafStyle(style) }
    }

    fun setScrollDirection(mode: ScrollDirectionMode) {
        viewModelScope.launch { preferencesManager.setScrollDirection(mode) }
    }

    fun setFontSize(sizeSp: Float) {
        viewModelScope.launch { preferencesManager.setFontSize(sizeSp) }
    }

    fun setStartOfDayHour(hour: Int) {
        viewModelScope.launch { preferencesManager.setStartOfDayHour(hour) }
    }

    fun setKeepScreenOn(enabled: Boolean) {
        viewModelScope.launch { preferencesManager.setKeepScreenOn(enabled) }
    }

    fun incrementAmeen() {
        viewModelScope.launch {
            preferencesManager.incrementAmeenCount()
            showToast("آمين يا رب العالمين — غفر الله لوالدك وأسكنه فسيح جناته")
        }
    }

    fun resetOfflineCache() {
        viewModelScope.launch {
            repository.resetStarterDatabase()
            showToast("تمت إعادة ضبط البيانات الأساسية بنجاح")
        }
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    private fun showToast(msg: String) {
        _toastMessage.value = msg
    }

    private fun computeReadingStats(
        sessions: List<ReadingSessionEntity>,
        startOfDayHour: Int
    ): ReadingStatsUiState {
        val shiftMillis = startOfDayHour * 3_600_000L
        val calNow = Calendar.getInstance().apply {
            timeInMillis = System.currentTimeMillis() - shiftMillis
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val todayStartKey = calNow.timeInMillis
        val dayMs = 86_400_000L

        fun dayBucket(timestampMillis: Long): Long {
            val c = Calendar.getInstance().apply {
                timeInMillis = timestampMillis - shiftMillis
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            return c.timeInMillis
        }

        val grouped = sessions.groupBy { dayBucket(it.timestampMillis) }
        val todaySessions = grouped[todayStartKey].orEmpty()
        val yesterdaySessions = grouped[todayStartKey - dayMs].orEmpty()

        val dateFormat = SimpleDateFormat("EEE d MMM", Locale("ar"))
        val last7 = (0..6).map { offset ->
            val key = todayStartKey - offset * dayMs
            val daySessions = grouped[key].orEmpty()
            val label = when (offset) {
                0 -> "اليوم"
                1 -> "الأمس"
                else -> dateFormat.format(Date(key + shiftMillis))
            }
            DailyReadingSummary(
                dayKey = key,
                labelAr = label,
                dateFormatted = dateFormat.format(Date(key + shiftMillis)),
                totalMinutes = daySessions.sumOf { it.durationMinutes },
                totalPages = daySessions.sumOf { it.pagesCount },
                sessions = daySessions
            )
        }

        return ReadingStatsUiState(
            todayMinutes = todaySessions.sumOf { it.durationMinutes },
            todayPages = todaySessions.sumOf { it.pagesCount },
            yesterdayMinutes = yesterdaySessions.sumOf { it.durationMinutes },
            yesterdayPages = yesterdaySessions.sumOf { it.pagesCount },
            totalMinutes = sessions.sumOf { it.durationMinutes },
            totalPages = sessions.sumOf { it.pagesCount },
            last7Days = last7
        )
    }

    override fun onCleared() {
        super.onCleared()
        audioController.releasePlayer()
    }
}
