package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.model.AppSettings
import com.example.data.model.Word

@Database(entities = [Word::class, AppSettings::class], version = 3, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun wordDao(): WordDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val appContext = context.applicationContext
                val instance = Room.databaseBuilder(
                    appContext,
                    AppDatabase::class.java,
                    "voca_database",
                )
                    .addCallback(DatabaseCallback(appContext))
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class DatabaseCallback(
        private val context: Context,
    ) : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)

            db.execSQL(
                "INSERT INTO settings (id, isDarkMode, isNotificationsEnabled) VALUES (1, 0, 1)",
            )

            val seed = WordsSeedLoader.load(context)
            for ((level, words) in seed.entriesByLevel()) {
                insertWords(db, words, level)
            }
        }

        private fun insertWords(
            db: SupportSQLiteDatabase,
            words: List<WordEntry>,
            level: String,
        ) {
            for (word in words) {
                val eng = word.english.replace("'", "''")
                val tur = word.turkish.replace("'", "''")
                db.execSQL(
                    "INSERT INTO words (english, turkish, level, isSolved, isUserAdded) " +
                        "VALUES ('$eng', '$tur', '$level', 0, 0)",
                )
            }
        }
    }
}
