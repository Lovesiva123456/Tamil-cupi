package com.example.data

import kotlinx.coroutines.flow.Flow

class OpenerRepository(private val savedOpenerDao: SavedOpenerDao) {
    val allSavedOpeners: Flow<List<SavedOpener>> = savedOpenerDao.getAllSavedOpeners()

    suspend fun insert(opener: SavedOpener): Long {
        return savedOpenerDao.insertOpener(opener)
    }

    suspend fun deleteById(id: Int) {
        savedOpenerDao.deleteOpenerById(id)
    }

    suspend fun deleteByText(text: String) {
        savedOpenerDao.deleteOpenerByText(text)
    }

    fun isFavorited(text: String): Flow<Boolean> {
        return savedOpenerDao.isFavorited(text)
    }
}
