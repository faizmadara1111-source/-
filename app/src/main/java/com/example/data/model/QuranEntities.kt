package com.example.data.model

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "ayahs",
    indices = [Index(value = ["surahNumber"]), Index(value = ["page"])]
)
data class AyahEntity(
    @PrimaryKey val globalNumber: Int,
    val surahNumber: Int,
    val ayahNumber: Int,
    val page: Int,
    val juz: Int,
    val hizb: Int,
    val textUthmani: String,
    val textSimple: String,
    val normalizedText: String
)

@Entity(
    tableName = "tafsir_entries",
    primaryKeys = ["surahNumber", "ayahNumber", "tafsirId"]
)
data class TafsirEntryEntity(
    val surahNumber: Int,
    val ayahNumber: Int,
    val tafsirId: String,
    val text: String
)

@Entity(tableName = "reading_sessions")
data class ReadingSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestampMillis: Long,
    val surahNumber: Int,
    val surahName: String,
    val fromPage: Int,
    val toPage: Int,
    val pagesCount: Int,
    val durationMinutes: Int,
    val readingType: String
)

@Entity(tableName = "khatmat")
data class KhatmahEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val trackType: String,
    val currentPage: Int,
    val targetDailyPages: Int,
    val startTimestamp: Long,
    val isActive: Boolean,
    val isCompleted: Boolean,
    val completedTimestamp: Long? = null
)

@Entity(tableName = "bookmarks")
data class BookmarkEntity(
    @PrimaryKey val page: Int,
    val surahNumber: Int,
    val surahName: String,
    val note: String,
    val timestampMillis: Long
)

@Entity(tableName = "download_records")
data class DownloadRecordEntity(
    @PrimaryKey val id: String,
    val category: String,
    val surahNumber: Int,
    val subKey: String,
    val title: String,
    val status: String,
    val progress: Int,
    val sizeBytes: Long,
    val localPath: String? = null
)
