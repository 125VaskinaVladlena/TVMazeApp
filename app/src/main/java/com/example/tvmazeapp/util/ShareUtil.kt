package com.example.tvmazeapp.util

import android.content.Context
import android.content.Intent
import com.example.tvmazeapp.domain.model.Show

/**
 * Outbound part of Part 3 — sending the current show to other apps via
 * the system share sheet (Intent.ACTION_SEND).
 */
object ShareUtil {

    fun shareShow(context: Context, show: Show) {
        val deepLink = "myapp://show/${show.id}"
        val text = buildString {
            append("📺 ").append(show.name)
            show.premiered?.let { append(" (").append(it.take(4)).append(")") }
            append("\n\n")
            if (show.genres.isNotEmpty()) append("Genres: ").append(show.genres.joinToString(", ")).append("\n")
            show.rating?.let { append("Rating: ").append(it).append("\n") }
            append("\nOpen in TVMazeApp: ").append(deepLink)
            show.officialSite?.let { append("\nOfficial site: ").append(it) }
        }

        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, show.name)
            putExtra(Intent.EXTRA_TEXT, text)
        }
        val chooser = Intent.createChooser(sendIntent, "Share \"${show.name}\"")
            .apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
        context.startActivity(chooser)
    }
}
