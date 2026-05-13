package com.example.tvmazeapp.domain.model

data class Show(
    val id: Int,
    val name: String,
    val language: String?,
    val genres: List<String>,
    val status: String?,
    val premiered: String?,
    val rating: Double?,
    val summary: String?,
    val imageMedium: String?,
    val imageOriginal: String?,
    val officialSite: String?,
    val cachedAt: Long = System.currentTimeMillis()
)
