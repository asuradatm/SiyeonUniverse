package com.siyeon.universe.apps

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.AudioTrack
import android.media.MediaRecorder
import android.speech.tts.TextToSpeech
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.siyeon.universe.ui.AppScreen
import com.siyeon.universe.ui.BigButton
import com.siyeon.universe.ui.SiyeonColors
import com.siyeon.universe.ui.TotoImage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

/* ======================= 따라쟁이 토토 ======================= */

private const val MIC_RATE = 22050

private class MicHolder {
    var recorder: AudioRecord? = null
    var job: Job? = null
    val chunks = ArrayList<ShortArray>()
}

/** name, pitch (higher = squeakier), tempo (1 = same speed as the child spoke) */
private val voices = listOf(
    Triple("토토 목소리", 1.55, 1.1),
    Triple("아기 목소리", 1.75, 0.88),
    Triple("치이카와 목소리", 2.25, 1.05),
    Triple("내 목소리", 1.0, 1.0),
)

/**
 * Makes a recording longer or shorter without changing its pitch (WSOLA):
 * pieces of the sound are laid over each other where they line up best.
 */
private fun timeStretch(x: FloatArray, stretch: Double): FloatArray {
    val frame = 1024
    val hs = 256
    val ha = hs / stretch
    val tol = 192
    val outLen = (x.size * stretch).toInt() + frame
    val out = FloatArray(outLen)
    val norm = FloatArray(outLen)
    val win = FloatArray(frame) { i -> (0.5 - 0.5 * kotlin.math.cos(2 * Math.PI * i / frame)).toFloat() }
    var prev = 0
    var k = 0
    while (true) {
        val outPos = k * hs
        val nominal = (k * ha).toInt()
        if (nominal + frame + tol >= x.size || outPos + frame >= outLen) break
        var actual = nominal
        if (k > 0) {
            val natural = prev + hs
            var best = -Double.MAX_VALUE
            var d = -tol
            while (d <= tol) {
                val cand = nominal + d
                if (cand >= 0 && cand + frame < x.size && natural + frame < x.size) {
                    var s = 0.0
                    var i = 0
                    while (i < frame) {
                        s += x[cand + i] * x[natural + i]
                        i += 4
                    }
                    if (s > best) { best = s; actual = cand }
                }
                d += 3
            }
        }
        for (i in 0 until frame) {
            out[outPos + i] += x[actual + i] * win[i]
            norm[outPos + i] += win[i]
        }
        prev = actual
        k++
    }
    for (i in out.indices) if (norm[i] > 1e-3f) out[i] /= norm[i]
    return out
}

/** Higher or lower voice at the chosen speed: stretch, then play faster or slower. */
private fun changeVoice(data: ShortArray, pitch: Double, tempo: Double): ShortArray {
    if (pitch == 1.0 && tempo == 1.0) return data
    val f = FloatArray(data.size) { data[it] / 32768f }
    val stretched = timeStretch(f, pitch / tempo)
    return ShortArray(stretched.size) { (stretched[it] * 32767f).coerceIn(-32767f, 32767f).toInt().toShort() }
}

private fun playPcm(data: ShortArray, rate: Int) {
    try {
        val track = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build(),
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(rate)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build(),
            )
            .setBufferSizeInBytes(data.size * 2)
            .setTransferMode(AudioTrack.MODE_STATIC)
            .build()
        track.write(data, 0, data.size)
        track.play()
        android.os.Handler(android.os.Looper.getMainLooper())
            .postDelayed({ track.release() }, data.size * 1000L / rate + 500)
    } catch (e: Exception) {
        // nothing to play
    }
}

@Composable
fun MimicApp(onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val mic = remember { MicHolder() }
    // "idle", "listening", "talking"
    var mode by remember { mutableStateOf("idle") }
    var voice by remember { mutableIntStateOf(0) }

    val askMic = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { ok ->
        if (ok) {
            Toast.makeText(context, "이제 버튼을 꾹 누르고 말해 봐요!", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(context, "마이크를 허용해야 토토가 따라 할 수 있어요", Toast.LENGTH_SHORT).show()
        }
    }

    @SuppressLint("MissingPermission")
    fun begin() {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            askMic.launch(Manifest.permission.RECORD_AUDIO)
            return
        }
        if (mode == "talking") return
        val min = AudioRecord.getMinBufferSize(MIC_RATE, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT)
        val made: AudioRecord? = try {
            AudioRecord(MediaRecorder.AudioSource.MIC, MIC_RATE, AudioFormat.CHANNEL_IN_MONO,
                AudioFormat.ENCODING_PCM_16BIT, maxOf(min, 4096) * 2)
        } catch (e: Exception) {
            null
        }
        val rec = made ?: return
        synchronized(mic.chunks) { mic.chunks.clear() }
        rec.startRecording()
        mic.recorder = rec
        mode = "listening"
        mic.job = scope.launch(Dispatchers.IO) {
            val buf = ShortArray(1024)
            var total = 0
            while (isActive && total < MIC_RATE * 10) {
                val n = rec.read(buf, 0, buf.size)
                if (n > 0) {
                    synchronized(mic.chunks) { mic.chunks.add(buf.copyOf(n)) }
                    total += n
                }
            }
        }
    }

    fun finish() {
        val rec = mic.recorder ?: return
        mic.recorder = null
        scope.launch {
            mic.job?.cancel()
            delay(60)
            try { rec.stop() } catch (_: Exception) {}
            rec.release()
            val data: ShortArray = synchronized(mic.chunks) {
                val size = mic.chunks.sumOf { it.size }
                val out = ShortArray(size)
                var pos = 0
                mic.chunks.forEach { c -> c.copyInto(out, pos); pos += c.size }
                out
            }
            if (data.size < MIC_RATE / 4) {
                mode = "idle"
            } else {
                val (_, pitch, tempo) = voices[voice]
                mode = "thinking"
                val changed = withContext(Dispatchers.Default) { changeVoice(data, pitch, tempo) }
                val rate = (MIC_RATE * pitch).toInt()
                mode = "talking"
                playPcm(changed, rate)
                delay(changed.size * 1000L / rate + 200)
                mode = "idle"
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            mic.job?.cancel()
            mic.recorder?.let { r ->
                try { r.stop() } catch (_: Exception) {}
                r.release()
            }
            mic.recorder = null
        }
    }

    val transition = rememberInfiniteTransition(label = "talk")
    val hop by transition.animateFloat(0f, -22f, infiniteRepeatable(tween(180), RepeatMode.Reverse), label = "hop")

    AppScreen("따라쟁이 토토", SiyeonColors.LavenderLight, onBack) {
        Text(
            when (mode) {
                "listening" -> "토토가 듣고 있어요..."
                "thinking" -> "토토가 목소리를 바꾸고 있어요..."
                "talking" -> "토토가 따라 해요!"
                else -> "버튼을 꾹 누르고 말해 봐요"
            },
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = SiyeonColors.Ink,
        )
        Box(modifier = Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
            TotoImage(
                Modifier.height(240.dp).offset(y = if (mode == "talking") hop.dp else 0.dp),
                pose = if (mode == "talking") "wave" else "sit",
            )
            if (mode == "listening") {
                Text("👂", fontSize = 44.sp, modifier = Modifier.align(Alignment.TopEnd).padding(20.dp))
            }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            voices.forEachIndexed { i, (name, _, _) ->
                Text(
                    name,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    color = if (i == voice) Color.White else SiyeonColors.Ink,
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (i == voice) SiyeonColors.Lavender else Color.White)
                        .clickable { voice = i }
                        .padding(vertical = 10.dp),
                )
            }
        }
        Spacer(Modifier.height(14.dp))
        Box(
            modifier = Modifier
                .size(130.dp)
                .clip(CircleShape)
                .background(if (mode == "listening") Color(0xFFFF7F9A) else SiyeonColors.Lavender)
                .border(6.dp, Color.White, CircleShape)
                .pointerInput(Unit) {
                    detectTapGestures(onPress = {
                        begin()
                        tryAwaitRelease()
                        finish()
                    })
                }
                .semantics { contentDescription = "꾹 누르고 말하기" },
            contentAlignment = Alignment.Center,
        ) {
            Text(if (mode == "listening") "말하는 중" else "꾹 누르고\n말해요", fontSize = 18.sp,
                fontWeight = FontWeight.Bold, color = Color.White, textAlign = TextAlign.Center)
        }
        Spacer(Modifier.height(18.dp))
    }
}

/* ======================= ABC 한글 ======================= */

@Composable
private fun Chip(text: String, selected: Boolean, modifier: Modifier, big: Boolean = false, onClick: () -> Unit) {
    Text(
        text,
        fontSize = if (big) 19.sp else 15.sp,
        fontWeight = FontWeight.Bold,
        textAlign = TextAlign.Center,
        maxLines = 1,
        color = if (selected) Color.White else SiyeonColors.Ink,
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(if (selected) SiyeonColors.Lavender else Color.White)
            .clickable(onClick = onClick)
            .padding(vertical = if (big) 11.dp else 8.dp),
    )
}

@Composable
fun AbcApp(onBack: () -> Unit) {
    val context = LocalContext.current
    val tts = remember { arrayOfNulls<TextToSpeech>(1) }
    var english by remember { mutableStateOf(false) }
    var reading by remember { mutableStateOf(false) } // false = 그림카드, true = 글자 읽기
    var level by remember { mutableIntStateOf(0) }
    var category by remember { mutableStateOf("동물") }
    var shuffleSeed by remember { mutableIntStateOf(0) }

    DisposableEffect(Unit) {
        val t = TextToSpeech(context) { }
        tts[0] = t
        onDispose {
            t.stop()
            t.shutdown()
        }
    }

    fun speak(text: String, korean: Boolean) {
        val t = tts[0] ?: return
        val result = t.setLanguage(if (korean) Locale.KOREAN else Locale.US)
        if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
            Toast.makeText(context, "폰에 읽어주기 목소리가 없어요 (설정 > 텍스트 음성 변환)", Toast.LENGTH_SHORT).show()
            return
        }
        t.setSpeechRate(if (korean) 0.85f else 0.75f)
        t.speak(text, TextToSpeech.QUEUE_FLUSH, null, "word")
    }

    val words: List<Word> = remember(english, level, category, shuffleSeed) { todaysWords(english, level, category) }
    var index by remember(english, level, category, shuffleSeed) { mutableIntStateOf(0) }
    var revealed by remember(level, category, shuffleSeed, index, english, reading) { mutableStateOf(false) }
    val word = words[index.coerceIn(0, words.size - 1)]

    fun sayWord() {
        revealed = true
        if (english) speak(word.en, false) else speak(word.ko, true)
    }

    AppScreen("ABC 한글", SiyeonColors.Mint, onBack) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Chip("한글 모드", !english, Modifier.weight(1f), big = true) { english = false }
            Chip("영어 모드", english, Modifier.weight(1f), big = true) { english = true }
        }
        Spacer(Modifier.height(6.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Chip("🖼️ 그림카드", !reading, Modifier.weight(1f)) { reading = false }
            Chip("🔤 글자 읽기", reading, Modifier.weight(1f)) { reading = true }
        }
        Spacer(Modifier.height(6.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            wordLevels.forEachIndexed { i, name ->
                Chip(name, level == i, Modifier.weight(1f)) { level = i }
            }
        }
        Spacer(Modifier.height(6.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            (wordCategories + "랜덤").forEach { c ->
                Chip(if (c == "랜덤") "🎲 랜덤" else c, category == c, Modifier.weight(if (c == "과일·채소") 1.35f else 1f)) {
                    val reshuffle = c == "랜덤" && category == "랜덤"
                    if (reshuffle) shuffleSeed++
                    category = c
                }
            }
        }
        Spacer(Modifier.height(4.dp))
        Text("오늘의 단어 ${words.size}개 · 내일은 새 단어가 나와요", fontSize = 13.sp, color = SiyeonColors.SoftPurple)
        Spacer(Modifier.height(6.dp))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(28.dp))
                .background(Color.White)
                .clickable { sayWord() }
                .semantics { contentDescription = "눌러서 듣기" }
                .padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            if (!english && !reading) {
                // 한글 그림카드: picture only; tapping says the word and shows it to check
                Text(word.emoji, fontSize = 120.sp)
                Text(if (revealed) word.ko else " ", fontSize = 40.sp, fontWeight = FontWeight.Bold, color = SiyeonColors.Ink)
            } else if (!english) {
                // 한글 글자 읽기: the word only; tapping reads it
                Text(word.ko, fontSize = 60.sp, fontWeight = FontWeight.Bold, color = SiyeonColors.Ink, textAlign = TextAlign.Center)
                Spacer(Modifier.height(8.dp))
                Text(if (revealed) word.emoji else " ", fontSize = 44.sp)
            } else if (!reading) {
                // 영어 그림카드: picture and spelling; tapping reads it and shows how it sounds in 한글
                Text(word.emoji, fontSize = 110.sp)
                Text(word.en, fontSize = 42.sp, fontWeight = FontWeight.Bold, color = SiyeonColors.Purple, textAlign = TextAlign.Center)
                Text(if (revealed) "[${word.enKo}]" else " ", fontSize = 26.sp, color = SiyeonColors.SoftPurple)
            } else {
                // 영어 글자 읽기: spelling only; tapping shows 한글 발음 and reads it
                Text(word.en, fontSize = 52.sp, fontWeight = FontWeight.Bold, color = SiyeonColors.Purple, textAlign = TextAlign.Center)
                Spacer(Modifier.height(8.dp))
                Text(if (revealed) "[${word.enKo}]" else " ", fontSize = 30.sp, color = SiyeonColors.SoftPurple)
                Text(if (revealed) word.emoji else " ", fontSize = 40.sp)
            }
            Spacer(Modifier.height(6.dp))
            Text(
                if (revealed) "🔊 다시 누르면 또 읽어 줘요" else "먼저 말해 보고, 눌러서 확인해요!",
                fontSize = 15.sp,
                color = SiyeonColors.SoftPurple,
            )
        }
        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BigButton("◀ 앞", Color.White, Modifier.weight(1f)) { if (index > 0) index-- }
            Text("${index + 1} / ${words.size}", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = SiyeonColors.Ink)
            BigButton("다음 ▶", SiyeonColors.Lavender, Modifier.weight(1f), textColor = Color.White) {
                index = if (index < words.size - 1) index + 1 else 0
            }
        }
        Spacer(Modifier.height(14.dp))
    }
}
