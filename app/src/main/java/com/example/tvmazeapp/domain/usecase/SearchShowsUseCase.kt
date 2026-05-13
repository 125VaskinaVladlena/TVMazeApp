package com.example.tvmazeapp.domain.usecase

import com.example.tvmazeapp.domain.model.Resource
import com.example.tvmazeapp.domain.model.Show
import com.example.tvmazeapp.domain.repository.ShowRepository
import javax.inject.Inject

/**
 * Performs a search.
 *
 * Strategy:
 *  1. Validate the query.
 *  2. Try network → cache results.
 *  3. If network fails, fall back to whatever the cache has.
 *  4. If the cache is empty too, surface the error.
 */
class SearchShowsUseCase @Inject constructor(
    private val repository: ShowRepository
) {
    suspend operator fun invoke(query: String): Resource<List<Show>> {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return Resource.Error("Query must not be empty")

        return try {
            val results = repository.searchShowsWithFallback(trimmed)
            Resource.Success(results)
        } catch (t: Throwable) {
            Resource.Error(t.message ?: "Unknown error", t)
        }
    }
}
