package com.example.tvmazeapp.data.worker

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class NotificationActionReceiver : BroadcastReceiver() {

    @Inject lateinit var scheduler: WorkScheduler

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != ACTION_RETRY) return
        val historyId = intent.getLongExtra(EXTRA_HISTORY_ID, -1L)
        if (historyId == -1L) return
        scheduler.enqueueDataFetch(historyId)
    }

    companion object {
        const val ACTION_RETRY = "com.example.tvmazeapp.action.RETRY"
        const val EXTRA_HISTORY_ID = "extra_history_id"
    }
}
