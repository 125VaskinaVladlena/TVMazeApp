package com.example.tvmazeapp.presentation.ui

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.example.tvmazeapp.presentation.navigation.AppNavGraph
import com.example.tvmazeapp.presentation.navigation.Routes
import com.example.tvmazeapp.presentation.ui.theme.TVMazeAppTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.net.URLDecoder

/**
 * Single Activity hosting the Compose nav graph.
 *
 * Handles:
 *  - ACTION_VIEW for myapp:// scheme and https deep-links
 *  - ACTION_SEND (text/plain) — share-target receiver (Part 3)
 *  - Runtime POST_NOTIFICATIONS permission (Android 13+)
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    /** Args parsed from a NEW intent that arrives while the activity is alive. */
    private val newIntentFlow = MutableStateFlow<LaunchArgs?>(null)

    private val notificationPermission = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { /* no-op: notifier checks permission lazily */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        maybeRequestNotificationPermission()

        val initialArgs = parseLaunchIntent(intent)

        setContent {
            TVMazeAppTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()

                    AppNavGraph(
                        navController = navController,
                        startInitialQuery = initialArgs.initialQuery,
                        startShowId = initialArgs.showId
                    )

                    // React to subsequent intents (deep links / share while app is alive)
                    val pending by newIntentFlow.asStateFlow().collectAsState()
                    LaunchedEffect(pending) {
                        val args = pending ?: return@LaunchedEffect
                        when {
                            args.showId != null -> {
                                navController.navigate(Routes.detail(args.showId))
                            }
                            !args.initialQuery.isNullOrBlank() -> {
                                navController.navigate(Routes.searchWithQuery(args.initialQuery)) {
                                    popUpTo(navController.graph.startDestinationId) {
                                        inclusive = false
                                    }
                                }
                            }
                        }
                        newIntentFlow.value = null
                    }
                }
            }
        }
    }

    public override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        newIntentFlow.value = parseLaunchIntent(intent)
    }

    private fun parseLaunchIntent(intent: Intent?): LaunchArgs {
        intent ?: return LaunchArgs()
        return when (intent.action) {
            Intent.ACTION_VIEW -> parseViewUri(intent.data)
            Intent.ACTION_SEND -> {
                if (intent.type == "text/plain") {
                    val raw = intent.getStringExtra(Intent.EXTRA_TEXT)?.trim()
                    LaunchArgs(initialQuery = sanitiseSharedText(raw))
                } else LaunchArgs()
            }
            else -> LaunchArgs()
        }
    }

    private fun parseViewUri(uri: Uri?): LaunchArgs {
        uri ?: return LaunchArgs()
        when (uri.scheme) {
            "myapp" -> when (uri.host) {
                "show" -> {
                    val id = uri.lastPathSegment?.toIntOrNull()
                    if (id != null && id > 0) return LaunchArgs(showId = id)
                }
                "search" -> {
                    val q = uri.getQueryParameter("q")?.trim()
                    return LaunchArgs(initialQuery = sanitiseSharedText(q))
                }
            }
            "https" -> {
                if (uri.host == "tvmazeapp.example.com") {
                    val path = uri.pathSegments.firstOrNull()
                    return when (path) {
                        "show" -> LaunchArgs(
                            showId = uri.lastPathSegment?.toIntOrNull()?.takeIf { it > 0 }
                        )
                        "search" -> LaunchArgs(
                            initialQuery = sanitiseSharedText(uri.getQueryParameter("q")?.trim())
                        )
                        else -> LaunchArgs()
                    }
                }
            }
        }
        return LaunchArgs()
    }

    /**
     * Validates and trims text coming from external sources.
     *  - rejects blank / oversized / control-char input
     *  - if the text is itself a URL, attempts to extract a `q=` parameter
     *    or use the last path segment.
     */
    private fun sanitiseSharedText(input: String?): String? {
        if (input.isNullOrBlank()) return null
        val trimmed = input.trim().take(200)
        if (trimmed.any { it.isISOControl() }) return null

        return if (trimmed.startsWith("http://") || trimmed.startsWith("https://") ||
            trimmed.startsWith("myapp://")) {
            extractQueryFromUrl(trimmed) ?: trimmed
        } else trimmed
    }

    private fun extractQueryFromUrl(url: String): String? = runCatching {
        val u = Uri.parse(url)
        u.getQueryParameter("q")?.takeIf { it.isNotBlank() }?.let {
            return@runCatching URLDecoder.decode(it, "UTF-8")
        }
        u.lastPathSegment?.takeIf { it.isNotBlank() }?.let {
            URLDecoder.decode(it, "UTF-8")
        }
    }.getOrNull()

    private fun maybeRequestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    private data class LaunchArgs(
        val initialQuery: String? = null,
        val showId: Int? = null
    )
}
