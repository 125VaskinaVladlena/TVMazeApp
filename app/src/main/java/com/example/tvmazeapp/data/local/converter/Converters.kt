package com.example.tvmazeapp.data.local.converter

import androidx.room.TypeConverter
import com.example.tvmazeapp.domain.model.HistoryStatus

class Converters {

    @TypeConverter
    fun fromStatus(status: HistoryStatus): String = status.name

    @TypeConverter
    fun toStatus(value: String): HistoryStatus = HistoryStatus.valueOf(value)
}
