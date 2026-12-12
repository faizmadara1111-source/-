package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.AyahEntity
import com.example.data.model.BookmarkEntity
import com.example.data.model.DownloadRecordEntity
import com.example.data.model.KhatmahEntity
import com.example.data.model.ReadingSessionEntity
import com.example.data.model.TafsirEntryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface QuranDao {

    @Query("SELECT * FROM ayahs WHERE page = :page ORDER BY surahNumber ASC, ayahNumber ASC")
    fun getAyahsByPage(page: Int): Flow<List<AyahEntity>>

    @Query("SELECT * FROM ayahs WHERE surahNumber = :surahNumber ORDER BY ayahNumber ASC")
    fun getAyahsBySurah(surahNumber: Int): Flow<List<AyahEntity>>

    @Query("SELECT COUNT(*) FROM ayahs")
    suspend fun getAyahCount(): Int

    @Query("SELECT DISTINCT surahNumber FROM ayahs")
    fun getCachedSurahNumbers(): Flow<List<Int>>

    @Query("SELECT * FROM ayahs WHERE normalizedText LIKE '%' || :normalizedQuery || '%' ORDER BY globalNumber ASC LIMIT 120")
    suspend fun searchAyahs(normalizedQuery: String): List<AyahEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAyahs(ayahs: List<AyahEntity>)

    // Tafsir
    @Query("SELECT * FROM tafsir_entries WHERE surahNumber = :surahNumber AND tafsirId = :tafsirId ORDER BY ayahNumber ASC")
    fun getTafsirForSurah(surahNumber: Int, tafsirId: String): Flow<List<TafsirEntryEntity>>

    @Query("SELECT * FROM tafsir_entries WHERE surahNumber = :surahNumber AND ayahNumber = :ayahNumber AND tafsirId = :tafsirId LIMIT 1")
    suspend fun getTafsirForAyah(surahNumber: Int, ayahNumber: Int, tafsirId: String): TafsirEntryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTafsirEntries(entries: List<TafsirEntryEntity>)

    // Reading Sessions
    @Query("SELECT * FROM reading_sessions ORDER BY timestampMillis DESC")
    fun getAllSessions(): Flow<List<ReadingSessionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: ReadingSessionEntity)

    @Query("DELETE FROM reading_sessions WHERE id = :id")
    suspend fun deleteSession(id: Long)

    // Khatmat
    @Query("SELECT * FROM khatmat ORDER BY isCompleted ASC, isActive DESC, startTimestamp DESC")
    fun getAllKhatmat(): Flow<List<KhatmahEntity>>

    @Query("SELECT COUNT(*) FROM khatmat")
    suspend fun getKhatmatCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertKhatmah(khatmah: KhatmahEntity): Long

    @Update
    suspend fun updateKhatmah(khatmah: KhatmahEntity)

    @Query("UPDATE khatmat SET isActive = (id = :activeId) WHERE isCompleted = 0")
    suspend fun setActiveKhatmah(activeId: Long)

    @Query("DELETE FROM khatmat WHERE id = :id")
    suspend fun deleteKhatmah(id: Long)

    // Bookmarks
    @Query("SELECT * FROM bookmarks ORDER BY timestampMillis DESC")
    fun getAllBookmarks(): Flow<List<BookmarkEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookmark(bookmark: BookmarkEntity)

    @Query("DELETE FROM bookmarks WHERE page = :page")
    suspend fun deleteBookmarkByPage(page: Int)

    // Downloads
    @Query("SELECT * FROM download_records ORDER BY category ASC, surahNumber ASC")
    fun getAllDownloads(): Flow<List<DownloadRecordEntity>>

    @Query("SELECT * FROM download_records WHERE id = :id LIMIT 1")
    suspend fun getDownloadById(id: String): DownloadRecordEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDownloadRecord(record: DownloadRecordEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDownloadRecords(records: List<DownloadRecordEntity>)

    @Query("DELETE FROM download_records WHERE id = :id")
    suspend fun deleteDownloadRecord(id: String)

    @Query("DELETE FROM ayahs WHERE surahNumber > 0")
    suspend fun clearAllAyahs()

    @Query("DELETE FROM tafsir_entries")
    suspend fun clearAllTafsirs()
}
