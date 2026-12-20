package com.siyeon.universe.apps

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Handler
import android.os.Looper
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.siyeon.universe.ui.AppScreen
import com.siyeon.universe.ui.BigButton
import com.siyeon.universe.ui.SiyeonColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sin

/** Makes soft piano-like notes in code, so the app needs no sound files. */
object ToneSynth {
    private const val RATE = 44100
    private val cache = HashMap<Int, ShortArray>()
    private val handler = Handler(Looper.getMainLooper())

    private fun samples(midi: Int): ShortArray = synchronized(cache) {
        cache.getOrPut(midi) {
            val f = 440.0 * 2.0.pow((midi - 69) / 12.0)
            val n = (RATE * 1.2).toInt()
            ShortArray(n) { i ->
                val t = i / RATE.toDouble()
                val attack = min(1.0, i / 220.0)
                val env = attack * exp(-3.2 * t)
                val v = sin(2 * PI * f * t) * 0.62 +
                    sin(4 * PI * f * t) * 0.24 * exp(-2.0 * t) +
                    sin(6 * PI * f * t) * 0.10 * exp(-4.0 * t)
                (v * env * 0.55 * Short.MAX_VALUE).toInt().toShort()
            }
        }
    }

    fun warmUp(notes: List<Int>) = notes.forEach { samples(it) }

    fun play(midi: Int) {
        val data = samples(midi)
        try {
            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build(),
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(RATE)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build(),
                )
                .setBufferSizeInBytes(data.size * 2)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()
            track.write(data, 0, data.size)
            track.play()
            handler.postDelayed({ track.release() }, 1500)
        } catch (e: Exception) {
            // Too many notes at once: skip this one.
        }
    }
}

private val noteNames = mapOf(0 to "도", 2 to "레", 4 to "미", 5 to "파", 7 to "솔", 9 to "라", 11 to "시")
private val noteColors = mapOf(
    0 to Color(0xFFF0403C), 2 to Color(0xFFFF9F45), 4 to Color(0xFFE8B800), 5 to Color(0xFF3DB37A),
    7 to Color(0xFF3FA2E8), 9 to Color(0xFF3F6FE0), 11 to Color(0xFF9B5FE0),
)

private val lowWhite = listOf(55, 57, 59, 60, 62, 64, 65)
private val highWhite = listOf(67, 69, 71, 72, 74, 76, 77, 79)

private class Played(val atMs: Long, val midi: Int)

@Composable
fun PianoApp(onBack: () -> Unit) {
    val scope = rememberCoroutineScope()
    val recorded = remember { mutableStateListOf<Played>() }
    var recording by remember { mutableStateOf(false) }
    var recordStart by remember { mutableLongStateOf(0L) }
    var playback by remember { mutableStateOf<Job?>(null) }
    val lit = remember { mutableStateListOf<Int>() }

    LaunchedEffect(Unit) {
        withContext(Dispatchers.Default) { ToneSynth.warmUp(lowWhite + highWhite) }
    }

    fun press(midi: Int) {
        ToneSynth.play(midi)
        if (recording) recorded.add(Played(System.currentTimeMillis() - recordStart, midi))
    }

    AppScreen("피아노", SiyeonColors.LavenderLight, onBack) {
        Text(
            when {
                recording -> "녹음 중이에요! 건반을 쳐 보세요"
                playback != null -> "토토가 연주하고 있어요"
                else -> "건반을 눌러 보세요"
            },
            fontSize = 19.sp,
            color = SiyeonColors.Ink,
        )
        Spacer(Modifier.height(10.dp))
        Keyboard(highWhite, lit, Modifier.weight(1f)) { press(it) }
        Spacer(Modifier.height(10.dp))
        Keyboard(lowWhite, lit, Modifier.weight(1f)) { press(it) }
        Spacer(Modifier.height(12.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            BigButton(
                if (recording) "■ 멈춤" else "● 녹음",
                if (recording) Color(0xFFFF7F9A) else Color.White,
                Modifier.weight(1f),
            ) {
                if (recording) {
                    recording = false
                } else {
                    playback?.cancel(); playback = null
                    recorded.clear()
                    recordStart = System.currentTimeMillis()
                    recording = true
                }
            }
            BigButton("▶ 들어보기", SiyeonColors.Lavender, Modifier.weight(1f), textColor = Color.White) {
                if (recorded.isEmpty() || recording) return@BigButton
                playback?.cancel()
                playback = scope.launch {
                    var last = 0L
                    recorded.toList().forEach { p ->
                        delay(p.atMs - last)
                        last = p.atMs
                        ToneSynth.play(p.midi)
                        lit.add(p.midi)
                        launch { delay(250); lit.remove(p.midi) }
                    }
                    delay(400)
                    playback = null
                }
            }
        }
        Spacer(Modifier.height(14.dp))
    }
}

@Composable
private fun Keyboard(whites: List<Int>, lit: List<Int>, modifier: Modifier, onPress: (Int) -> Unit) {
    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val keyWidth = maxWidth / whites.size
        Row(modifier = Modifier.fillMaxSize()) {
            whites.forEach { midi -> WhiteKey(midi, midi in lit, Modifier.weight(1f), onPress) }
        }
        whites.forEachIndexed { i, midi ->
            val pc = midi % 12
            val hasBlack = (pc == 0 || pc == 2 || pc == 5 || pc == 7 || pc == 9) && i < whites.size - 1
            if (hasBlack) {
                BlackKey(
                    midi + 1,
                    midi + 1 in lit,
                    Modifier
                        .offset(x = keyWidth * (i + 1) - keyWidth * 0.3f)
                        .width(keyWidth * 0.6f)
                        .fillMaxHeight(0.58f),
                    onPress,
                )
            }
        }
    }
}

@Composable
private fun WhiteKey(midi: Int, glowing: Boolean, modifier: Modifier, onPress: (Int) -> Unit) {
    var down by remember { mutableStateOf(false) }
    val pc = midi % 12
    val name = noteNames[pc] ?: ""
    val tone = noteColors[pc] ?: SiyeonColors.Lavender
    Box(
        modifier = modifier
            .fillMaxHeight()
            .padding(horizontal = 1.5.dp)
            .clip(RoundedCornerShape(bottomStart = 12.dp, bottomEnd = 12.dp))
            .background(if (down || glowing) tone.copy(alpha = 0.25f) else Color.White)
            .border(1.5.dp, Color(0xFFD9CCF7), RoundedCornerShape(bottomStart = 12.dp, bottomEnd = 12.dp))
            .semantics { contentDescription = name }
            .pointerInput(midi) {
                detectTapGestures(onPress = {
                    down = true
                    onPress(midi)
                    tryAwaitRelease()
                    down = false
                })
            },
        contentAlignment = Alignment.BottomCenter,
    ) {
        Box(
            modifier = Modifier
                .padding(bottom = 10.dp)
                .size(32.dp)
                .clip(CircleShape)
                .border(2.5.dp, tone, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Text(name, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = tone)
        }
    }
}

@Composable
private fun BlackKey(midi: Int, glowing: Boolean, modifier: Modifier, onPress: (Int) -> Unit) {
    var down by remember { mutableStateOf(false) }
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(bottomStart = 8.dp, bottomEnd = 8.dp))
            .background(if (down || glowing) Color(0xFF7A68B0) else Color(0xFF3B2F2F))
            .pointerInput(midi) {
                detectTapGestures(onPress = {
                    down = true
                    onPress(midi)
                    tryAwaitRelease()
                    down = false
                })
            },
    )
}
