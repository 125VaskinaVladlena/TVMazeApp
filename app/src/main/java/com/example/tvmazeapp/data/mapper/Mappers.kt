package com.example.tvmazeapp.data.mapper

import com.example.tvmazeapp.data.local.entity.SearchHistoryEntity
import com.example.tvmazeapp.data.local.entity.ShowEntity
import com.example.tvmazeapp.data.remote.dto.ShowDto
import com.example.tvmazeapp.domain.model.SearchHistoryEntry
import com.example.tvmazeapp.domain.model.Show

fun ShowDto.toEntity(queryKey: String, cachedAt: Long = System.currentTimeMillis()): ShowEntity =
    ShowEntity(
        id = id,
        name = name.orEmpty(),
        language = language,
        genresCsv = genres.orEmpty().joinToString(","),
        status = status,
        premiered = premiered,
        rating = rating?.average,
        summary = summary,
        imageMedium = image?.medium,
        imageOriginal = image?.original,
        officialSite = officialSite,
        queryKey = queryKey,
        cachedAt = cachedAt
    )

fun ShowEntity.toDomain(): Show = Show(
    id = id,
    name = name,
    language = language,
    genres = if (genresCsv.isBlank()) emptyList() else genresCsv.split(","),
    status = status,
    premiered = premiered,
    rating = rating,
    summary = summary,
    imageMedium = imageMedium,
    imageOriginal = imageOriginal,
    officialSite = officialSite,
    cachedAt = cachedAt
)

fun ShowDto.toDomain(): Show = Show(
    id = id,
    name = name.orEmpty(),
    language = language,
    genres = genres.orEmpty(),
    status = status,
    premiered = premiered,
    rating = rating?.average,
    summary = summary,
    imageMedium = image?.medium,
    imageOriginal = image?.original,
    officialSite = officialSite,
    cachedAt = System.currentTimeMillis()
)

fun SearchHistoryEntity.toDomain(): SearchHistoryEntry = SearchHistoryEntry(
    id = id,
    queryParams = queryParams,
    timestamp = timestamp,
    status = status,
    resultId = resultId,
    errorMessage = errorMessage
)

fun SearchHistoryEntry.toEntity(): SearchHistoryEntity = SearchHistoryEntity(
    id = id,
    queryParams = queryParams,
    timestamp = timestamp,
    status = status,
    resultId = resultId,
    errorMessage = errorMessage
)
