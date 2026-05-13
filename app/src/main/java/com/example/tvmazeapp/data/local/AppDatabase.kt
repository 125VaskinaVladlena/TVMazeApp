package com.example.tvmazeapp.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.tvmazeapp.data.local.converter.Converters
import com.example.tvmazeapp.data.local.dao.SearchHistoryDao
import com.example.tvmazeapp.data.local.dao.ShowDao
import com.example.tvmazeapp.data.local.entity.SearchHistoryEntity
import com.example.tvmazeapp.data.local.entity.ShowEntity

@Database(
    entities = [ShowEntity::class, SearchHistoryEntity::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun showDao(): ShowDao
    abstract fun searchHistoryDao(): SearchHistoryDao

    companion object {
        const val DATABASE_NAME = "tvmaze.db"
    }
}
