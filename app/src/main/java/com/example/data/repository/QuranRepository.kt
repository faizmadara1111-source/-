package com.example.data.repository

import android.content.Context
import com.example.data.local.PreferencesManager
import com.example.data.local.QuranDao
import com.example.data.local.StarterQuranData
import com.example.data.local.UserPreferences
import com.example.data.model.AyahEntity
import com.example.data.model.BookmarkEntity
import com.example.data.model.DownloadRecordEntity
import com.example.data.model.KhatmahEntity
import com.example.data.model.QuranCatalog
import com.example.data.model.ReadingSessionEntity
import com.example.data.model.TafsirEntryEntity
import com.example.data.remote.QuranApiService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.io.File

class QuranRepository(
    private val context: Context,
    private val dao: QuranDao,
    val preferencesManager: PreferencesManager,
    val apiService: QuranApiService
) {
    val preferences: Flow<UserPreferences> = preferencesManager.preferencesFlow
    val allSessions: Flow<List<ReadingSessionEntity>> = dao.getAllSessions()
    val allKhatmat: Flow<List<KhatmahEntity>> = dao.getAllKhatmat()
    val allBookmarks: Flow<List<BookmarkEntity>> = dao.getAllBookmarks()
    val allDownloads: Flow<List<DownloadRecordEntity>> = dao.getAllDownloads()
    val cachedSurahNumbers: Flow<List<Int>> = dao.getCachedSurahNumbers()

    suspend fun ensureInitialized() = withContext(Dispatchers.IO) {
        if (dao.getAyahCount() == 0) {
            dao.insertAyahs(StarterQuranData.starterAyahs)
            dao.insertTafsirEntries(StarterQuranData.starterTafsirs)
            dao.insertDownloadRecords(StarterQuranData.initialDownloads())
        }
        if (dao.getKhatmatCount() == 0) {
            StarterQuranData.starterKhatmat.forEach { dao.insertKhatmah(it) }
            StarterQuranData.starterSessions().forEach { dao.insertSession(it) }
        }
    }

    fun observePageAyahs(page: Int): Flow<List<AyahEntity>> = dao.getAyahsByPage(page)

    fun observeTafsirForSurah(surahNumber: Int, tafsirId: String): Flow<List<TafsirEntryEntity>> =
        dao.getTafsirForSurah(surahNumber, tafsirId)

    suspend fun ensurePageLoaded(page: Int): Result<Unit> = withContext(Dispatchers.IO) {
        val result = apiService.fetchPageAyahs(page)
        result.onSuccess { ayahs ->
            if (ayahs.isNotEmpty()) {
                dao.insertAyahs(ayahs)
            }
        }.map { }
    }

    suspend fun downloadSurahText(surahNumber: Int): Result<Unit> = withContext(Dispatchers.IO) {
        val surah = QuranCatalog.surahByNumber(surahNumber)
        val recordId = "TEXT_$surahNumber"
        dao.insertDownloadRecord(
            DownloadRecordEntity(
                id = recordId,
                category = "TEXT",
                surahNumber = surahNumber,
                subKey = "uthmani",
                title = "سورة ${surah.nameAr}",
                status = "DOWNLOADING",
                progress = 20,
                sizeBytes = 0L
            )
        )
        val result = apiService.fetchSurahAyahs(surahNumber)
        result.onSuccess { ayahs ->
            dao.insertAyahs(ayahs)
            val approxBytes = ayahs.sumOf { it.textUthmani.toByteArray().size.toLong() }
            dao.insertDownloadRecord(
                DownloadRecordEntity(
                    id = recordId,
                    category = "TEXT",
                    surahNumber = surahNumber,
                    subKey = "uthmani",
                    title = "سورة ${surah.nameAr}",
                    status = "DOWNLOADED",
                    progress = 100,
                    sizeBytes = approxBytes
                )
            )
        }.onFailure {
            dao.insertDownloadRecord(
                DownloadRecordEntity(
                    id = recordId,
                    category = "TEXT",
                    surahNumber = surahNumber,
                    subKey = "uthmani",
                    title = "سورة ${surah.nameAr}",
                    status = "ERROR",
                    progress = 0,
                    sizeBytes = 0L
                )
            )
        }.map { }
    }

    suspend fun ensureTafsirLoaded(surahNumber: Int, tafsirId: String): Result<Unit> = withContext(Dispatchers.IO) {
        val surah = QuranCatalog.surahByNumber(surahNumber)
        val tafsirSource = QuranCatalog.tafsirSources.find { it.id == tafsirId } ?: QuranCatalog.tafsirSources.first()
        val recordId = "TAFSIR_${tafsirId}_$surahNumber"
        dao.insertDownloadRecord(
            DownloadRecordEntity(
                id = recordId,
                category = "TAFSIR",
                surahNumber = surahNumber,
                subKey = tafsirId,
                title = "${tafsirSource.titleAr} — ${surah.nameAr}",
                status = "DOWNLOADING",
                progress = 35,
                sizeBytes = 0L
            )
        )
        val result = apiService.fetchTafsir(surahNumber, tafsirId)
        result.onSuccess { entries ->
            if (entries.isNotEmpty()) {
                dao.insertTafsirEntries(entries)
                val size = entries.sumOf { it.text.toByteArray().size.toLong() }
                dao.insertDownloadRecord(
                    DownloadRecordEntity(
                        id = recordId,
                        category = "TAFSIR",
                        surahNumber = surahNumber,
                        subKey = tafsirId,
                        title = "${tafsirSource.titleAr} — ${surah.nameAr}",
                        status = "DOWNLOADED",
                        progress = 100,
                        sizeBytes = size
                    )
                )
            }
        }.onFailure {
            dao.insertDownloadRecord(
                DownloadRecordEntity(
                    id = recordId,
                    category = "TAFSIR",
                    surahNumber = surahNumber,
                    subKey = tafsirId,
                    title = "${tafsirSource.titleAr} — ${surah.nameAr}",
                    status = "NONE",
                    progress = 0,
                    sizeBytes = 0L
                )
            )
        }.map { }
    }

    suspend fun downloadSurahAudio(surahNumber: Int, reciterId: String): Result<File> = withContext(Dispatchers.IO) {
        val surah = QuranCatalog.surahByNumber(surahNumber)
        val reciter = QuranCatalog.reciters.find { it.id == reciterId } ?: QuranCatalog.reciters.first()
        val recordId = "AUDIO_${reciter.id}_$surahNumber"
        dao.insertDownloadRecord(
            DownloadRecordEntity(
                id = recordId,
                category = "AUDIO",
                surahNumber = surahNumber,
                subKey = reciter.id,
                title = "تلاوة ${surah.nameAr} (${reciter.nameAr})",
                status = "DOWNLOADING",
                progress = 1,
                sizeBytes = 0L
            )
        )
        val result = apiService.downloadAudioFile(reciter.id, surahNumber) { pct ->
            // Fire-and-forget lightweight update inside IO
        }
        result.onSuccess { file ->
            dao.insertDownloadRecord(
                DownloadRecordEntity(
                    id = recordId,
                    category = "AUDIO",
                    surahNumber = surahNumber,
                    subKey = reciter.id,
                    title = "تلاوة ${surah.nameAr} (${reciter.nameAr})",
                    status = "DOWNLOADED",
                    progress = 100,
                    sizeBytes = file.length(),
                    localPath = file.absolutePath
                )
            )
        }.onFailure {
            dao.insertDownloadRecord(
                DownloadRecordEntity(
                    id = recordId,
                    category = "AUDIO",
                    surahNumber = surahNumber,
                    subKey = reciter.id,
                    title = "تلاوة ${surah.nameAr} (${reciter.nameAr})",
                    status = "ERROR",
                    progress = 0,
                    sizeBytes = 0L
                )
            )
        }
        result
    }

    suspend fun deleteDownload(record: DownloadRecordEntity) = withContext(Dispatchers.IO) {
        if (!record.localPath.isNullOrBlank()) {
            runCatching { File(record.localPath).delete() }
        }
        if (record.category == "TEXT") {
            dao.insertDownloadRecord(
                record.copy(status = "NONE", progress = 0, sizeBytes = 0L, localPath = null)
            )
        } else {
            dao.deleteDownloadRecord(record.id)
        }
    }

    suspend fun searchQuran(query: String): Pair<List<AyahEntity>, Boolean> = withContext(Dispatchers.IO) {
        val normalized = QuranCatalog.normalizeArabic(query)
        if (normalized.length < 2) return@withContext emptyList<AyahEntity>() to false
        val localMatches = dao.searchAyahs(normalized)
        val onlineMatches = apiService.searchOnline(query).getOrDefault(emptyList())
        val merged = (localMatches + onlineMatches)
            .distinctBy { "${it.surahNumber}:${it.ayahNumber}" }
            .sortedBy { it.globalNumber }
        merged to onlineMatches.isNotEmpty()
    }

    suspend fun toggleBookmark(page: Int) = withContext(Dispatchers.IO) {
        val surah = QuranCatalog.surahForPage(page)
        dao.insertBookmark(
            BookmarkEntity(
                page = page,
                surahNumber = surah.number,
                surahName = surah.nameAr,
                note = "علامة مرجعية عند صفحة ${QuranCatalog.toArabicDigits(page)}",
                timestampMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun removeBookmark(page: Int) = withContext(Dispatchers.IO) {
        dao.deleteBookmarkByPage(page)
    }

    suspend fun logReadingSession(
        surahNumber: Int,
        fromPage: Int,
        toPage: Int,
        durationMinutes: Int,
        readingType: String
    ) = withContext(Dispatchers.IO) {
        val surah = QuranCatalog.surahByNumber(surahNumber)
        val pages = (kotlin.math.abs(toPage - fromPage) + 1).coerceAtLeast(1)
        dao.insertSession(
            ReadingSessionEntity(
                timestampMillis = System.currentTimeMillis(),
                surahNumber = surahNumber,
                surahName = surah.nameAr,
                fromPage = fromPage,
                toPage = toPage,
                pagesCount = pages,
                durationMinutes = durationMinutes.coerceAtLeast(1),
                readingType = readingType
            )
        )
    }

    suspend fun deleteReadingSession(id: Long) = withContext(Dispatchers.IO) {
        dao.deleteSession(id)
    }

    suspend fun createKhatmah(title: String, trackType: String, targetDailyPages: Int, startPage: Int = 1) =
        withContext(Dispatchers.IO) {
            val id = dao.insertKhatmah(
                KhatmahEntity(
                    title = title,
                    trackType = trackType,
                    currentPage = startPage.coerceIn(1, 604),
                    targetDailyPages = targetDailyPages.coerceIn(1, 100),
                    startTimestamp = System.currentTimeMillis(),
                    isActive = true,
                    isCompleted = false
                )
            )
            dao.setActiveKhatmah(id)
        }

    suspend fun updateKhatmahProgress(khatmah: KhatmahEntity, newPage: Int) = withContext(Dispatchers.IO) {
        val clamped = newPage.coerceIn(1, 604)
        val completed = clamped >= 604
        dao.updateKhatmah(
            khatmah.copy(
                currentPage = clamped,
                isCompleted = completed,
                isActive = if (completed) false else khatmah.isActive,
                completedTimestamp = if (completed) System.currentTimeMillis() else khatmah.completedTimestamp
            )
        )
    }

    suspend fun activateKhatmah(id: Long) = withContext(Dispatchers.IO) {
        dao.setActiveKhatmah(id)
    }

    suspend fun deleteKhatmah(id: Long) = withContext(Dispatchers.IO) {
        dao.deleteKhatmah(id)
    }

    suspend fun resetStarterDatabase() = withContext(Dispatchers.IO) {
        dao.clearAllTafsirs()
        dao.clearAllAyahs()
        dao.insertAyahs(StarterQuranData.starterAyahs)
        dao.insertTafsirEntries(StarterQuranData.starterTafsirs)
        dao.insertDownloadRecords(StarterQuranData.initialDownloads())
    }
}
