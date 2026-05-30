package com.example.data.local

import androidx.room.*
import com.example.data.model.AppSettings
import com.example.data.model.Word
import kotlinx.coroutines.flow.Flow

@Dao
interface WordDao {
    // Word Database Operations
    @Query("SELECT * FROM words ORDER BY id DESC")
    fun getAllWords(): Flow<List<Word>>

    @Query("SELECT * FROM words WHERE level = :level ORDER BY id DESC")
    fun getWordsByLevel(level: String): Flow<List<Word>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWord(word: Word): Long

    @Update
    suspend fun updateWord(word: Word)

    @Delete
    suspend fun deleteWord(word: Word)

    @Query("DELETE FROM words WHERE id = :id")
    suspend fun deleteWordById(id: Long)

    @Query("UPDATE words SET isSolved = :isSolved WHERE id = :id")
    suspend fun updateWordSolvedStatus(id: Long, isSolved: Boolean)

    // Settings Database Operations
    @Query("SELECT * FROM settings WHERE id = 1 LIMIT 1")
    fun getAppSettingsFlow(): Flow<AppSettings?>

    @Query("SELECT * FROM settings WHERE id = 1 LIMIT 1")
    suspend fun getAppSettingsSync(): AppSettings?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAppSettings(settings: AppSettings)
}
