package com.example.tvmazeapp.domain.usecase

import com.example.tvmazeapp.domain.model.Resource
import com.example.tvmazeapp.domain.model.Show
import com.example.tvmazeapp.domain.repository.ShowRepository
import javax.inject.Inject

class GetShowDetailUseCase @Inject constructor(
    private val repository: ShowRepository
) {
    suspend operator fun invoke(id: Int): Resource<Show> {
        return try {
            val show = repository.getShowById(id)
                ?: return Resource.Error("Show not found")
            Resource.Success(show)
        } catch (t: Throwable) {
            Resource.Error(t.message ?: "Unknown error", t)
        }
    }
}
