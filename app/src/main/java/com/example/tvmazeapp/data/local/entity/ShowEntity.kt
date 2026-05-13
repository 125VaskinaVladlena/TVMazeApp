package com.example.tvmazeapp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Cached show — primary table that backs the offline experience.
 */
@Entity(tableName = "shows")
data class ShowEntity(
    @PrimaryKey val id: Int,
    val name: String,
    val language: String?,
    @ColumnInfo(name = "genres_csv") val genresCsv: String,
    val status: String?,
    val premiered: String?,
    val rating: Double?,
    val summary: String?,
    @ColumnInfo(name = "image_medium") val imageMedium: String?,
    @ColumnInfo(name = "image_original") val imageOriginal: String?,
    @ColumnInfo(name = "official_site") val officialSite: String?,
    /** Lower-cased query under which this show was last cached — supports cache lookups. */
    @ColumnInfo(name = "query_key") val queryKey: String,
    @ColumnInfo(name = "cached_at") val cachedAt: Long
)
