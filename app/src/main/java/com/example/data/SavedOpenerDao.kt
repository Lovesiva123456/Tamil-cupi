package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface SavedOpenerDao {
    @Query("SELECT * FROM saved_openers ORDER BY timestamp DESC")
    fun getAllSavedOpeners(): Flow<List<SavedOpener>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOpener(opener: SavedOpener): Long

    @Query("DELETE FROM saved_openers WHERE id = :id")
    suspend fun deleteOpenerById(id: Int)

    @Query("DELETE FROM saved_openers WHERE text = :text")
    suspend fun deleteOpenerByText(text: String)

    @Query("SELECT EXISTS(SELECT 1 FROM saved_openers WHERE text = :text)")
    fun isFavorited(text: String): Flow<Boolean>
}
