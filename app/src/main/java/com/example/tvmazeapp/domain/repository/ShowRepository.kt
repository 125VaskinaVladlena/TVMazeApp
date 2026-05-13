package com.example.tvmazeapp.domain.repository

import com.example.tvmazeapp.domain.model.Show
import kotlinx.coroutines.flow.Flow

/**
 * Domain-level contract for show data sources.
 * Implementation lives in the data layer and is bound through Hilt.
 */
interface ShowRepository {

    /**
     * Performs a remote search and writes the result to local cache.
     * Throws on network/HTTP failure so callers can decide what to do
     * (e.g. fall back to cache or queue a Worker).
     */
    suspend fun searchShowsRemote(query: String): List<Show>

    /**
     * Reads the cached results for the given query (case-insensitive).
     * Always succeeds — returns an empty list if nothing is cached.
     */
    fun observeCachedShows(query: String): Flow<List<Show>>

    /**
     * Combined call: try the network first, fall back to cache on failure.
     * Used by the regular online flow.
     */
    suspend fun searchShowsWithFallback(query: String): List<Show>

    suspend fun getShowById(id: Int): Show?
}
