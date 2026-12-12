package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.model.AyahEntity
import com.example.data.model.BookmarkEntity
import com.example.data.model.DownloadRecordEntity
import com.example.data.model.KhatmahEntity
import com.example.data.model.ReadingSessionEntity
import com.example.data.model.TafsirEntryEntity

@Database(
    entities = [
        AyahEntity::class,
        TafsirEntryEntity::class,
        ReadingSessionEntity::class,
        KhatmahEntity::class,
        BookmarkEntity::class,
        DownloadRecordEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class QuranDatabase : RoomDatabase() {
    abstract fun quranDao(): QuranDao

    companion object {
        @Volatile
        private var INSTANCE: QuranDatabase? = null

        fun getInstance(context: Context): QuranDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    QuranDatabase::class.java,
                    "sadaqah_quran_db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
