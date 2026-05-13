package com.example.tvmazeapp.data.worker

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Wraps WorkManager.enqueueUniqueWork with the constraints required by the lab:
 *  - run when the network becomes available again (CONNECTED)
 *  - exponential backoff for IOException retries
 */
@Singleton
class WorkScheduler @Inject constructor(
    @ApplicationContext private val context: Context
) {
    fun enqueueDataFetch(historyId: Long) {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val data = Data.Builder()
            .putLong(DataFetchWorker.KEY_HISTORY_ID, historyId)
            .build()

        val request = OneTimeWorkRequestBuilder<DataFetchWorker>()
            .setConstraints(constraints)
            .setInputData(data)
            .setBackoffCriteria(
                BackoffPolicy.EXPONENTIAL,
                10, // 10 seconds initial backoff
                TimeUnit.SECONDS
            )
            .build()

        WorkManager.getInstance(context).enqueueUniqueWork(
            DataFetchWorker.WORK_NAME_PREFIX + historyId,
            ExistingWorkPolicy.REPLACE,
            request
        )
    }
}
