package com.example.tvmazeapp.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.tvmazeapp.data.local.entity.SearchHistoryEntity
import com.example.tvmazeapp.domain.model.HistoryStatus
import kotlinx.coroutines.flow.Flow

@Dao
interface SearchHistoryDao {

    @Query("SELECT * FROM search_history ORDER BY timestamp DESC")
    fun observeAll(): Flow<List<SearchHistoryEntity>>

    @Query("SELECT * FROM search_history WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): SearchHistoryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entry: SearchHistoryEntity): Long

    @Query("UPDATE search_history SET status = :status, result_id = :resultId, error_message = :errorMessage WHERE id = :id")
    suspend fun updateStatus(id: Long, status: HistoryStatus, resultId: Int?, errorMessage: String?)

    @Query("DELETE FROM search_history WHERE id = :id")
    suspend fun delete(id: Long)
}
