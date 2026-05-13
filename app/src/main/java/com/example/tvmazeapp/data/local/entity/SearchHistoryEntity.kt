package com.example.tvmazeapp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.tvmazeapp.domain.model.HistoryStatus

/**
 * Single search_history table (Part 2, requirement 1).
 */
@Entity(tableName = "search_history")
data class SearchHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "query_params") val queryParams: String,
    val timestamp: Long,
    val status: HistoryStatus,
    @ColumnInfo(name = "result_id") val resultId: Int? = null,
    @ColumnInfo(name = "error_message") val errorMessage: String? = null
)
