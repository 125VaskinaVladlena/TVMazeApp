package com.example.tvmazeapp.data.worker

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.tvmazeapp.domain.model.HistoryStatus
import com.example.tvmazeapp.domain.repository.SearchHistoryRepository
import com.example.tvmazeapp.domain.repository.ShowRepository
import com.example.tvmazeapp.notification.AppNotifier
import com.example.tvmazeapp.util.QueryParams
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import java.io.IOException

/**
 * Performs the deferred search in the background.
 *
 *  • Reads the history entry by id from the input data
 *  • Marks it IN_PROGRESS
 *  • Calls the existing repository
 *  • On success → SUCCESS + notification with "Open" action
 *  • On network failure → Result.retry() (WorkManager applies backoff automatically)
 *  • After 3 failures → FAILED + notification with "Retry" action
 */
@HiltWorker
class DataFetchWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted workerParams: WorkerParameters,
    private val showRepository: ShowRepository,
    private val historyRepository: SearchHistoryRepository,
    private val notifier: AppNotifier
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        val historyId = inputData.getLong(KEY_HISTORY_ID, -1L)
        if (historyId == -1L) return Result.failure()

        val entry = historyRepository.getById(historyId) ?: return Result.failure()
        val query = QueryParams.decode(entry.queryParams) ?: return Result.failure()

        // Mark as in-progress so the history screen reflects the state
        historyRepository.updateStatus(historyId, HistoryStatus.IN_PROGRESS)

        return try {
            val results = showRepository.searchShowsRemote(query)
            val firstId = results.firstOrNull()?.id
            historyRepository.updateStatus(
                id = historyId,
                status = HistoryStatus.SUCCESS,
                resultId = firstId,
                errorMessage = null
            )
            notifier.notifySuccess(query = query, showId = firstId, historyId = historyId)
            Result.success()
        } catch (io: IOException) {
            // Likely network — let WorkManager retry up to MAX_ATTEMPTS
            if (runAttemptCount + 1 >= MAX_ATTEMPTS) {
                historyRepository.updateStatus(
                    id = historyId,
                    status = HistoryStatus.FAILED,
                    errorMessage = io.message
                )
                notifier.notifyFailure(query = query, historyId = historyId, message = io.message)
                Result.failure()
            } else {
                Result.retry()
            }
        } catch (t: Throwable) {
            // Non-network errors → fail immediately, no retry
            historyRepository.updateStatus(
                id = historyId,
                status = HistoryStatus.FAILED,
                errorMessage = t.message
            )
            notifier.notifyFailure(query = query, historyId = historyId, message = t.message)
            Result.failure()
        }
    }

    companion object {
        const val KEY_HISTORY_ID = "history_id"
        const val MAX_ATTEMPTS = 3
        const val WORK_NAME_PREFIX = "DataFetchWorker_"
    }
}
