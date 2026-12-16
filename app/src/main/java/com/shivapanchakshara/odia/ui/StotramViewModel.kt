package com.shivapanchakshara.odia.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.shivapanchakshara.odia.data.PlaybackState
import com.shivapanchakshara.odia.data.StotramAudio
import com.shivapanchakshara.odia.data.StotramContent
import com.shivapanchakshara.odia.data.StotramPlayer
import com.shivapanchakshara.odia.data.StotramPrefs
import com.shivapanchakshara.odia.data.StotramRepository
import com.shivapanchakshara.odia.data.StotramVerse
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** One row of the reading list: a section heading or a verse. */
sealed interface ReaderRow {
    data class Header(val title: String) : ReaderRow
    data class VerseRow(val verse: StotramVerse) : ReaderRow
}

data class StotramUiState(
    val loading: Boolean = true,
    val error: String? = null,
    val content: StotramContent? = null,
    val rows: List<ReaderRow> = emptyList(),
    val fontScale: Float = StotramPrefs.DEFAULT_FONT_SCALE,
    val showMeaning: Boolean = true,
    val jaapCount: Int = 0,
    val isPlaying: Boolean = false,
    val durationMs: Long = 0L,
    val audioAvailable: Boolean = false,
    val currentVerseId: Int? = null,
    val currentLineIndex: Int = 0,
    /** True while the recording is still in its opening invocation. */
    val inIntro: Boolean = false,
    /** verse id -> start position, set by the reader while listening. */
    val marks: Map<Int, Long> = emptyMap(),
    val aligning: Boolean = false,
) {
    val hasAudio: Boolean get() = content?.audio != null && audioAvailable
    /** True when the dataset carries timings, or the reader has marked verses. */
    val isSynced: Boolean get() = marks.isNotEmpty() || (content?.verses?.any { it.startMs > 0L } == true)
}

@OptIn(ExperimentalCoroutinesApi::class)
class StotramViewModel(
    private val repository: StotramRepository,
    private val prefs: StotramPrefs,
    private val playerFactory: (StotramAudio) -> StotramPlayer,
) : ViewModel() {

    private data class PrefsSnapshot(
        val fontScale: Float,
        val showMeaning: Boolean,
        val jaapCount: Int,
        val marks: Map<Int, Long>,
    )

    private val loading = MutableStateFlow(true)
    private val error = MutableStateFlow<String?>(null)
    private val content = MutableStateFlow<StotramContent?>(null)
    private val player = MutableStateFlow<StotramPlayer?>(null)
    private val aligning = MutableStateFlow(false)

    private val playback: StateFlow<PlaybackState> = player
        .flatMapLatest { it?.state ?: flowOf(PlaybackState()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), PlaybackState())

    /** High-frequency value, collected only by the player bar. */
    val positionMs: StateFlow<Long> = playback
        .map { it.positionMs }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0L)

    private val prefsSnapshot = combine(
        prefs.fontScale,
        prefs.showMeaning,
        prefs.jaapCount,
        prefs.marks,
    ) { fontScale, showMeaning, jaapCount, marks ->
        PrefsSnapshot(fontScale, showMeaning, jaapCount, marks)
    }

    private data class Loaded(
        val content: StotramContent?,
        val loading: Boolean,
        val error: String?,
    )

    private data class Runtime(
        val prefs: PrefsSnapshot,
        val play: PlaybackState,
        val aligning: Boolean,
    )

    private val loaded = combine(content, loading, error) { c, l, e -> Loaded(c, l, e) }

    private val runtime = combine(prefsSnapshot, playback, aligning) { p, play, a ->
        Runtime(p, play, a)
    }

    val state: StateFlow<StotramUiState> = combine(loaded, runtime) { load, run ->
        val verses = load.content?.verses.orEmpty()
        val marks = run.prefs.marks
        StotramUiState(
            loading = load.loading,
            error = load.error,
            content = load.content,
            rows = load.content?.let { buildRows(it.verses) }.orEmpty(),
            fontScale = run.prefs.fontScale,
            showMeaning = run.prefs.showMeaning,
            jaapCount = run.prefs.jaapCount,
            isPlaying = run.play.isPlaying,
            durationMs = run.play.durationMs,
            audioAvailable = run.play.available,
            currentVerseId = if (run.play.ready) {
                verseAt(verses, marks, run.play.positionMs + SYNC_LEAD_MS)
            } else {
                null
            },
            inIntro = run.play.ready && isInIntro(load.content, run.play.positionMs + SYNC_LEAD_MS),
            currentLineIndex = if (run.play.ready) {
                lineAt(verses, marks, run.play.positionMs + SYNC_LEAD_MS)
            } else {
                0
            },
            marks = marks,
            aligning = run.aligning,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = StotramUiState(),
    )

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            loading.value = true
            error.value = null
            runCatching { repository.content() }
                .onSuccess { loaded ->
                    content.value = loaded
                    val audio = loaded.audio
                    if (audio != null && player.value == null) {
                        player.value = playerFactory(audio)
                    }
                }
                .onFailure { error.value = it.message ?: it::class.java.simpleName }
            loading.value = false
        }
    }

    // ---- playback ------------------------------------------------------

    fun togglePlayback() {
        player.value?.toggle()
    }

    fun play() {
        player.value?.play()
    }

    fun seekTo(positionMs: Long) {
        player.value?.seekTo(positionMs)
    }

    /** Jumps to a verse's mark, if it has one. */
    fun playVerse(verse: StotramVerse) {
        val start = state.value.marks[verse.id] ?: return
        player.value?.playFrom(start)
    }

    // ---- sync marking --------------------------------------------------

    fun toggleAligning() {
        val next = !aligning.value
        aligning.value = next
        if (next) {
            player.value?.play()
        } else {
            player.value?.seekTo(0)
        }
    }

    /** Records "this verse starts right now". Only used while aligning. */
    fun markVerse(verse: StotramVerse) {
        val position = player.value?.positionNow() ?: positionMs.value
        viewModelScope.launch { prefs.setMark(verse.id, position) }
    }

    fun clearMarks() = viewModelScope.launch { prefs.clearMarks() }

    // ---- preferences ---------------------------------------------------

    fun biggerText() = viewModelScope.launch {
        prefs.setFontScale(state.value.fontScale + StotramPrefs.FONT_STEP)
    }

    fun smallerText() = viewModelScope.launch {
        prefs.setFontScale(state.value.fontScale - StotramPrefs.FONT_STEP)
    }

    fun toggleMeaning() = viewModelScope.launch {
        prefs.setShowMeaning(!state.value.showMeaning)
    }

    fun completeParayan() = viewModelScope.launch {
        prefs.incrementJaap()
    }

    fun resetCounter() = viewModelScope.launch {
        prefs.resetJaap()
    }

    override fun onCleared() {
        player.value?.release()
        super.onCleared()
    }

    // ---- helpers -------------------------------------------------------

    /**
     * When a verse starts, and where its second line starts.
     *
     * The dataset carries measured timings; a mark the reader sets by hand wins over
     * them, and keeps the verse's own line offset so the second line stays in place.
     */
    /** The chant opens with an invocation; the reader shows it rather than nothing. */
    private fun isInIntro(content: StotramContent?, positionMs: Long): Boolean {
        val audio = content?.audio ?: return false
        val firstVerse = content.verses.firstOrNull()?.startMs ?: return false
        if (audio.introStartMs <= 0L || firstVerse <= 0L) return false
        return positionMs >= audio.introStartMs && positionMs < firstVerse
    }

    private fun timingOf(verse: StotramVerse, marks: Map<Int, Long>): Pair<Long, Long>? {
        val autoStart = verse.startMs
        val autoLine2 = verse.lineStartsMs.getOrNull(1) ?: autoStart
        val mark = marks[verse.id]
        return when {
            mark != null -> mark to (mark + (autoLine2 - autoStart).coerceAtLeast(0L))
            autoStart > 0L -> autoStart to autoLine2
            else -> null
        }
    }

    private fun verseAt(
        verses: List<StotramVerse>,
        marks: Map<Int, Long>,
        positionMs: Long,
    ): Int? {
        var best: StotramVerse? = null
        var bestStart = -1L
        for (verse in verses) {
            val (start, _) = timingOf(verse, marks) ?: continue
            if (positionMs >= start && start >= bestStart) {
                best = verse
                bestStart = start
            }
        }
        return best?.id
    }

    private fun lineAt(
        verses: List<StotramVerse>,
        marks: Map<Int, Long>,
        positionMs: Long,
    ): Int {
        val current = verses.firstOrNull { it.id == verseAt(verses, marks, positionMs) }
            ?: return 0
        val (_, line2) = timingOf(current, marks) ?: return 0
        return if (positionMs >= line2) 1 else 0
    }

    private fun buildRows(verses: List<StotramVerse>): List<ReaderRow> {
        val rows = ArrayList<ReaderRow>(verses.size + 2)
        var currentGroup: String? = null
        for (verse in verses) {
            if (verse.meter != currentGroup) {
                rows += ReaderRow.Header(
                    if (verse.meter == "Phalashruti") {
                        OdiaStrings.SectionPhalashruti
                    } else {
                        OdiaStrings.SectionStotram
                    }
                )
                currentGroup = verse.meter
            }
            rows += ReaderRow.VerseRow(verse)
        }
        return rows
    }

    companion object {
        /**
         * How far ahead of a mark the highlight runs, covering decoder and speaker
         * latency. Marks are set by ear, so a little lead reads as "in time".
         */
        private const val SYNC_LEAD_MS = 140L

        fun factory(
            repository: StotramRepository,
            prefs: StotramPrefs,
            playerFactory: (StotramAudio) -> StotramPlayer,
        ): ViewModelProvider.Factory = viewModelFactory {
            initializer { StotramViewModel(repository, prefs, playerFactory) }
        }
    }
}
