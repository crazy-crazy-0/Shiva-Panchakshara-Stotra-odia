package com.shivapanchakshara.odia.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.shivapanchakshara.odia.ui.home.HomeScreen
import com.shivapanchakshara.odia.ui.reader.ReaderScreen

private enum class Screen { Home, Reader }

@Composable
fun AppRoot(viewModel: StotramViewModel) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var screen by rememberSaveable { mutableStateOf(Screen.Home) }

    when (screen) {
        Screen.Home -> HomeScreen(
            state = state,
            onStartReading = { screen = Screen.Reader },
            onStartWithMeaning = {
                if (!state.showMeaning) viewModel.toggleMeaning()
                screen = Screen.Reader
            },
            onListen = {
                viewModel.play()
                screen = Screen.Reader
            },
            onResetCounter = viewModel::resetCounter,
            onRetry = viewModel::load,
        )

        Screen.Reader -> ReaderScreen(
            state = state,
            positionMs = viewModel.positionMs,
            onBack = { screen = Screen.Home },
            onBiggerText = viewModel::biggerText,
            onSmallerText = viewModel::smallerText,
            onToggleMeaning = viewModel::toggleMeaning,
            onCompleteParayan = viewModel::completeParayan,
            onTogglePlayback = viewModel::togglePlayback,
            onSeek = viewModel::seekTo,
            onPlayVerse = viewModel::playVerse,
            onToggleAligning = viewModel::toggleAligning,
            onMarkVerse = viewModel::markVerse,
            onClearMarks = viewModel::clearMarks,
        )
    }
}
