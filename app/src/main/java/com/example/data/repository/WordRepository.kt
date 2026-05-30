package com.example.data.repository

import com.example.data.local.WordDao
import com.example.data.model.AppSettings
import com.example.data.model.Word
import kotlinx.coroutines.flow.Flow

class WordRepository(private val wordDao: WordDao) {
    val allWords: Flow<List<Word>> = wordDao.getAllWords()
    val appSettingsFlow: Flow<AppSettings?> = wordDao.getAppSettingsFlow()

    fun getWordsByLevel(level: String): Flow<List<Word>> {
        return wordDao.getWordsByLevel(level)
    }

    suspend fun insertWord(word: Word): Long {
        return wordDao.insertWord(word)
    }

    suspend fun updateWord(word: Word) {
        wordDao.updateWord(word)
    }

    suspend fun deleteWord(word: Word) {
        wordDao.deleteWord(word)
    }

    suspend fun deleteWordById(id: Long) {
        wordDao.deleteWordById(id)
    }

    suspend fun updateWordSolvedStatus(id: Long, isSolved: Boolean) {
        wordDao.updateWordSolvedStatus(id, isSolved)
    }

    suspend fun updateAppSettings(settings: AppSettings) {
        wordDao.insertAppSettings(settings)
    }

    suspend fun getAppSettingsSync(): AppSettings? {
        return wordDao.getAppSettingsSync()
    }
}
