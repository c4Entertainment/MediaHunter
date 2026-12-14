package com.c4entertainment.mediahunter.presentation.torrents

import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext
import com.prajwalch.torrentsearch.TorrentSearch
import com.prajwalch.torrentsearch.ui.providerpicker.ChooseSearchProvidersSheet
import kotlinx.coroutines.launch

/**
 * Opens a TorrentSearch intent. The first time, before any search provider is chosen, it asks
 * which providers to use in a sheet over the current page, then opens the search.
 */
val LocalOpenTorrentSearch = staticCompositionLocalOf<(Intent) -> Unit> {
    error("LocalOpenTorrentSearch is provided by TorrentSearchGate")
}

/** Provides [LocalOpenTorrentSearch] to [content] and draws the provider sheet when it is needed. */
@Composable
fun TorrentSearchGate(content: @Composable () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    // The search waiting for the user to choose providers.
    var pendingIntent by remember { mutableStateOf<Intent?>(null) }

    val open: (Intent) -> Unit = remember(context, scope) {
        { intent ->
            scope.launch {
                if (TorrentSearch.hasChosenProviders()) {
                    context.startActivity(intent)
                } else {
                    pendingIntent = intent
                }
            }
        }
    }

    CompositionLocalProvider(LocalOpenTorrentSearch provides open) {
        content()
    }

    pendingIntent?.let { intent ->
        ChooseSearchProvidersSheet(
            onDismiss = { pendingIntent = null },
            onChosen = {
                pendingIntent = null
                context.startActivity(intent)
            },
        )
    }
}
