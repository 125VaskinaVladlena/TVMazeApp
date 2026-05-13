package com.example.tvmazeapp.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.tvmazeapp.data.local.entity.ShowEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ShowDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(shows: List<ShowEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(show: ShowEntity)

    /** Live cache feed for the search screen. */
    @Query("SELECT * FROM shows WHERE query_key = :queryKey ORDER BY cached_at DESC")
    fun observeByQuery(queryKey: String): Flow<List<ShowEntity>>

    @Query("SELECT * FROM shows WHERE query_key = :queryKey ORDER BY cached_at DESC")
    suspend fun getByQuery(queryKey: String): List<ShowEntity>

    @Query("SELECT * FROM shows WHERE id = :id LIMIT 1")
    suspend fun getById(id: Int): ShowEntity?

    @Query("DELETE FROM shows WHERE query_key = :queryKey")
    suspend fun deleteByQuery(queryKey: String)
}
