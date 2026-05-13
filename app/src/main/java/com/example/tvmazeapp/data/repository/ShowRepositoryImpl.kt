package com.example.tvmazeapp.data.repository

import com.example.tvmazeapp.data.local.dao.ShowDao
import com.example.tvmazeapp.data.mapper.toDomain
import com.example.tvmazeapp.data.mapper.toEntity
import com.example.tvmazeapp.data.remote.api.TVMazeApi
import com.example.tvmazeapp.domain.model.Show
import com.example.tvmazeapp.domain.repository.ShowRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ShowRepositoryImpl @Inject constructor(
    private val api: TVMazeApi,
    private val showDao: ShowDao
) : ShowRepository {

    override suspend fun searchShowsRemote(query: String): List<Show> {
        val key = query.normaliseKey()
        val dtoList = api.searchShows(query).map { it.show }

        // Refresh cache for this query
        showDao.deleteByQuery(key)
        val now = System.currentTimeMillis()
        showDao.insertAll(dtoList.map { it.toEntity(queryKey = key, cachedAt = now) })

        return dtoList.map { it.toDomain() }
    }

    override fun observeCachedShows(query: String): Flow<List<Show>> =
        showDao.observeByQuery(query.normaliseKey())
            .map { list -> list.map { it.toDomain() } }

    override suspend fun searchShowsWithFallback(query: String): List<Show> {
        val key = query.normaliseKey()
        return try {
            searchShowsRemote(query)
        } catch (t: Throwable) {
            // Network failed: serve whatever's in the cache
            val cached = showDao.getByQuery(key)
            if (cached.isNotEmpty()) {
                cached.map { it.toDomain() }
            } else {
                throw t // nothing to show — bubble up
            }
        }
    }

    override suspend fun getShowById(id: Int): Show? {
        // Try cache first, fall back to network
        showDao.getById(id)?.let { return it.toDomain() }
        return runCatching { api.getShow(id).toDomain() }.getOrNull()
    }

    private fun String.normaliseKey(): String = trim().lowercase()
}
