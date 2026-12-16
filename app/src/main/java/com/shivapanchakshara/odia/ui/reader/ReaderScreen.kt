package com.shivapanchakshara.odia.ui.reader

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.shivapanchakshara.odia.data.StotramPrefs
import com.shivapanchakshara.odia.data.StotramVerse
import com.shivapanchakshara.odia.ui.OdiaStrings
import com.shivapanchakshara.odia.ui.ReaderRow
import com.shivapanchakshara.odia.ui.StotramUiState
import com.shivapanchakshara.odia.ui.asOdiaClock
import com.shivapanchakshara.odia.ui.inOdia
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

private val HIGHLIGHT_SPEC = tween<Color>(durationMillis = 320)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReaderScreen(
    state: StotramUiState,
    positionMs: StateFlow<Long>,
    onBack: () -> Unit,
    onBiggerText: () -> Unit,
    onSmallerText: () -> Unit,
    onToggleMeaning: () -> Unit,
    onCompleteParayan: () -> Unit,
    onTogglePlayback: () -> Unit,
    onSeek: (Long) -> Unit,
    onPlayVerse: (StotramVerse) -> Unit,
    onToggleAligning: () -> Unit,
    onMarkVerse: (StotramVerse) -> Unit,
    onClearMarks: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val listState = rememberLazyListState()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val showJumpToTop by remember { derivedStateOf { listState.firstVisibleItemIndex > 3 } }

    val totalVerses = state.content?.verses?.size ?: 0

    // every verse marked: leave align mode and rewind
    LaunchedEffect(state.aligning, state.marks.size, totalVerses) {
        if (state.aligning && totalVerses > 0 && state.marks.size >= totalVerses) {
            onToggleAligning()
            snackbarHostState.showSnackbar(OdiaStrings.AlignDone)
        }
    }

    LaunchedEffect(state.currentVerseId) {
        if (!state.isPlaying) return@LaunchedEffect
        val id = state.currentVerseId ?: return@LaunchedEffect
        val index = state.rows.indexOfFirst { it is ReaderRow.VerseRow && it.verse.id == id }
        if (index < 0) return@LaunchedEffect
        val info = listState.layoutInfo
        val visible = info.visibleItemsInfo.firstOrNull { it.index == index }
        val belowFold = visible == null || visible.offset + visible.size > info.viewportEndOffset - 96
        if (belowFold) listState.animateScrollToItem(index)
    }

    Scaffold(
        modifier = modifier,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = OdiaStrings.AppTitle,
                        style = MaterialTheme.typography.titleMedium,
                    )
                },
                navigationIcon = {
                    TextButton(onClick = onBack) {
                        Text(text = "←", fontSize = 22.sp)
                    }
                },
                actions = {
                    TextButton(
                        onClick = onSmallerText,
                        enabled = state.fontScale > StotramPrefs.MIN_FONT_SCALE,
                    ) {
                        Text(OdiaStrings.FontSmaller, style = MaterialTheme.typography.titleMedium)
                    }
                    TextButton(
                        onClick = onBiggerText,
                        enabled = state.fontScale < StotramPrefs.MAX_FONT_SCALE,
                    ) {
                        Text(OdiaStrings.FontBigger, style = MaterialTheme.typography.titleMedium)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground,
                ),
            )
        },
        bottomBar = {
            if (state.hasAudio) {
                PlayerBar(
                    positionMs = positionMs,
                    isPlaying = state.isPlaying,
                    durationMs = state.durationMs,
                    onToggle = onTogglePlayback,
                    onSeek = onSeek,
                )
            }
        },
        floatingActionButton = {
            AnimatedVisibility(visible = showJumpToTop && !state.isPlaying) {
                FloatingActionButton(
                    onClick = { scope.launch { listState.animateScrollToItem(0) } },
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                ) {
                    Text(text = "↑", fontSize = 22.sp)
                }
            }
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            ToolbarRow(
                showMeaning = state.showMeaning,
                hasAudio = state.hasAudio,
                aligning = state.aligning,
                verseCount = state.content?.verses?.size ?: 0,
                onToggleMeaning = onToggleMeaning,
                onToggleAligning = {
                    onToggleAligning()
                    if (!state.aligning) {
                        scope.launch { snackbarHostState.showSnackbar(OdiaStrings.AlignDone) }
                    }
                },
            )

            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                if (state.hasAudio && !state.aligning) {
                    item(key = "intro") {
                        IntroCard(
                            label = state.content?.audio?.introLabel.orEmpty()
                                .ifBlank { OdiaStrings.IntroDefault },
                            active = state.inIntro,
                        )
                    }
                }

                if (state.hasAudio && !state.isSynced && !state.aligning) {
                    item(key = "calibrate") { CalibrateCard(onStart = onToggleAligning) }
                }

                if (state.aligning) {
                    item(key = "align-hint") {
                        AlignHintCard(
                            done = state.marks.size,
                            total = totalVerses,
                        )
                    }
                }

                items(
                    count = state.rows.size,
                    key = { index ->
                        when (val row = state.rows[index]) {
                            is ReaderRow.Header -> "h-" + row.title
                            is ReaderRow.VerseRow -> "v-" + row.verse.id
                        }
                    },
                ) { index ->
                    when (val row = state.rows[index]) {
                        is ReaderRow.Header -> SectionHeader(row.title)
                        is ReaderRow.VerseRow -> VerseCard(
                            verse = row.verse,
                            fontScale = state.fontScale,
                            showMeaning = state.showMeaning,
                            isActive = row.verse.id == state.currentVerseId,
                            activeLine = if (row.verse.id == state.currentVerseId) {
                                state.currentLineIndex
                            } else {
                                -1
                            },
                            aligning = state.aligning,
                            markedAt = state.marks[row.verse.id],
                            onClick = {
                                if (state.aligning) {
                                    onMarkVerse(row.verse)
                                    scope.launch {
                                        snackbarHostState.showSnackbar(
                                            OdiaStrings.Marked + " · " + row.verse.label
                                        )
                                    }
                                } else if (state.marks.containsKey(row.verse.id)) {
                                    onPlayVerse(row.verse)
                                } else if (state.hasAudio) {
                                    scope.launch {
                                        snackbarHostState.showSnackbar(OdiaStrings.NoMark)
                                    }
                                }
                            },
                        )
                    }
                }

                item(key = "complete") {
                    CompleteCard(
                        onComplete = {
                            onCompleteParayan()
                            scope.launch { snackbarHostState.showSnackbar(OdiaStrings.Completed) }
                        },
                        synced = state.isSynced,
                        onClearMarks = onClearMarks,
                    )
                }
            }
        }
    }
}

@Composable
private fun ToolbarRow(
    showMeaning: Boolean,
    hasAudio: Boolean,
    aligning: Boolean,
    verseCount: Int,
    onToggleMeaning: () -> Unit,
    onToggleAligning: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        TextButton(onClick = onToggleMeaning) {
            Text(
                text = if (showMeaning) OdiaStrings.HideMeaning else OdiaStrings.ShowMeaning,
                style = MaterialTheme.typography.labelLarge,
            )
        }
        if (hasAudio) {
            TextButton(onClick = onToggleAligning) {
                Text(
                    text = if (aligning) OdiaStrings.AlignStop else OdiaStrings.AlignStart,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (aligning) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                )
            }
        } else if (verseCount > 0) {
            Text(
                text = verseCount.inOdia() + " ଶ୍ଳୋକ",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(end = 8.dp),
            )
        }
    }
}

@Composable
private fun AlignHintCard(done: Int, total: Int) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
        ),
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(
                text = OdiaStrings.alignProgress(done, total),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = OdiaStrings.AlignHint,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
            )
        }
    }
}

@Composable
private fun CalibrateCard(onStart: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
        ),
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(
                text = OdiaStrings.AlignTitle,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = OdiaStrings.AlignHint,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
            )
            Spacer(Modifier.height(12.dp))
            Button(onClick = onStart, shape = RoundedCornerShape(14.dp)) {
                Text(OdiaStrings.AlignBegin)
            }
        }
    }
}

@Composable
private fun PlayerBar(
    positionMs: StateFlow<Long>,
    isPlaying: Boolean,
    durationMs: Long,
    onToggle: () -> Unit,
    onSeek: (Long) -> Unit,
) {
    val position by positionMs.collectAsStateWithLifecycle()
    var dragging by remember { mutableStateOf<Float?>(null) }
    val duration = durationMs.coerceAtLeast(1L)
    val sliderValue = (dragging ?: position.toFloat()).coerceIn(0f, duration.toFloat())

    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        tonalElevation = 3.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 10.dp)
        ) {
            Slider(
                value = sliderValue,
                onValueChange = { dragging = it },
                onValueChangeFinished = {
                    dragging?.let { onSeek(it.toLong()) }
                    dragging = null
                },
                valueRange = 0f..duration.toFloat(),
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = (dragging?.toLong() ?: position).asOdiaClock(),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Button(
                    onClick = onToggle,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                ) {
                    Text(
                        text = if (isPlaying) OdiaStrings.Pause else OdiaStrings.Play,
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
                Text(
                    text = duration.asOdiaClock(),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun IntroCard(label: String, active: Boolean) {
    val colour by animateColorAsState(
        targetValue = if (active) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f)
        } else {
            Color.Transparent
        },
        animationSpec = HIGHLIGHT_SPEC,
        label = "intro",
    )
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = colour),
    ) {
        Text(
            text = "॥ " + label + " ॥",
            style = MaterialTheme.typography.labelLarge,
            color = if (active) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp),
        )
    }
}

@Composable
private fun SectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.primary,
        textAlign = TextAlign.Center,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 18.dp, bottom = 4.dp),
    )
}

@Composable
private fun VerseCard(
    verse: StotramVerse,
    fontScale: Float,
    showMeaning: Boolean,
    isActive: Boolean,
    activeLine: Int,
    aligning: Boolean,
    markedAt: Long?,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(20.dp)

    val containerColor by animateColorAsState(
        targetValue = if (isActive) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f)
        } else {
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
        },
        animationSpec = HIGHLIGHT_SPEC,
        label = "verseContainer",
    )
    val borderColor by animateColorAsState(
        targetValue = if (isActive) MaterialTheme.colorScheme.primary else Color.Transparent,
        animationSpec = HIGHLIGHT_SPEC,
        label = "verseBorder",
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(2.dp, borderColor, shape)
            .clickable(onClick = onClick),
        shape = shape,
        colors = CardDefaults.cardColors(containerColor = containerColor),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = verse.label,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold,
                )
                if (markedAt != null) {
                    Text(
                        text = "  ·  " + markedAt.asOdiaClock(),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            verse.lines.forEachIndexed { index, line ->
                val sung = isActive && index == activeLine
                val lineColor by animateColorAsState(
                    targetValue = if (sung) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    },
                    animationSpec = HIGHLIGHT_SPEC,
                    label = "line$index",
                )
                Text(
                    text = line,
                    fontSize = (20 * fontScale).sp,
                    lineHeight = (36 * fontScale).sp,
                    fontWeight = if (sung) FontWeight.Bold else FontWeight.Normal,
                    color = lineColor,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 1.dp),
                )
            }

            if (aligning) {
                Spacer(Modifier.height(10.dp))
                if (markedAt != null) {
                    Text(
                        text = OdiaStrings.Marked,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )
                } else {
                    Button(
                        onClick = onClick,
                        shape = RoundedCornerShape(14.dp),
                        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                    ) {
                        Text(OdiaStrings.MarkNow, style = MaterialTheme.typography.labelLarge)
                    }
                }
            }

            if (showMeaning) {
                Spacer(Modifier.height(14.dp))
                HorizontalDivider(
                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    text = OdiaStrings.Meaning,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = verse.meaning,
                    fontSize = (16 * fontScale).sp,
                    lineHeight = (28 * fontScale).sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
private fun CompleteCard(
    onComplete: () -> Unit,
    synced: Boolean,
    onClearMarks: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 12.dp, bottom = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Button(
            onClick = onComplete,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(18.dp),
        ) {
            Text(OdiaStrings.Complete, style = MaterialTheme.typography.titleMedium)
        }
        Spacer(Modifier.height(10.dp))
        Text(
            text = if (synced) OdiaStrings.SyncedNote else OdiaStrings.NotSyncedNote,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        if (synced) {
            TextButton(onClick = onClearMarks) {
                Text(OdiaStrings.ClearMarks, style = MaterialTheme.typography.labelMedium)
            }
        }
        Spacer(Modifier.size(4.dp))
        Text(
            text = OdiaStrings.SourceNote,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}
