package com.siyeon.universe

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.siyeon.universe.ui.SiyeonColors

/** Plays a phone ringtone over and over until stopped. */
class LoopSound(private val context: Context) {
    private var player: MediaPlayer? = null

    fun start(uriString: String?, defaultType: Int, usage: Int = AudioAttributes.USAGE_ALARM) {
        stop()
        val uri = uriString?.let { Uri.parse(it) }
            ?: RingtoneManager.getDefaultUri(defaultType)
            ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            ?: return
        player = try {
            MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(usage)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build(),
                )
                setDataSource(context, uri)
                isLooping = true
                prepare()
                start()
            }
        } catch (e: Exception) {
            null
        }
    }

    fun stop() {
        player?.let {
            try { it.stop() } catch (_: Exception) {}
            it.release()
        }
        player = null
    }
}

/** The name the phone shows for a ringtone, or a friendly default. */
fun soundTitle(context: Context, uriString: String?, fallback: String): String {
    if (uriString == null) return fallback
    return try {
        RingtoneManager.getRingtone(context, Uri.parse(uriString))?.getTitle(context) ?: fallback
    } catch (e: Exception) {
        fallback
    }
}

/**
 * A row that shows the chosen sound and opens the phone's own ringtone list
 * (the same sounds as the phone's alarm and ringtone settings).
 */
@Composable
fun SoundPickerRow(
    current: String?,
    type: Int,
    defaultLabel: String,
    onPicked: (String?) -> Unit,
) {
    val context = LocalContext.current
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val data = result.data
            val uri: Uri? = if (Build.VERSION.SDK_INT >= 33) {
                data?.getParcelableExtra(RingtoneManager.EXTRA_RINGTONE_PICKED_URI, Uri::class.java)
            } else {
                @Suppress("DEPRECATION")
                data?.getParcelableExtra(RingtoneManager.EXTRA_RINGTONE_PICKED_URI)
            }
            onPicked(uri?.toString())
        }
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Color.White.copy(alpha = 0.9f))
            .clickable {
                val intent = Intent(RingtoneManager.ACTION_RINGTONE_PICKER).apply {
                    putExtra(RingtoneManager.EXTRA_RINGTONE_TYPE, type)
                    putExtra(RingtoneManager.EXTRA_RINGTONE_TITLE, "소리 고르기")
                    putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_SILENT, false)
                    putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_DEFAULT, true)
                    putExtra(
                        RingtoneManager.EXTRA_RINGTONE_EXISTING_URI,
                        current?.let { Uri.parse(it) } ?: RingtoneManager.getDefaultUri(type),
                    )
                }
                launcher.launch(intent)
            }
            .padding(horizontal = 18.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text("소리", fontSize = 15.sp, color = SiyeonColors.SoftPurple)
            Text(soundTitle(context, current, defaultLabel), fontSize = 19.sp, color = SiyeonColors.Ink, maxLines = 1)
        }
        Text("바꾸기 ›", fontSize = 17.sp, color = SiyeonColors.Lavender)
    }
}

/* ---------------- short sound effects, made in code ---------------- */

object Sfx {
    private const val RATE = 44100
    private val cache = HashMap<String, ShortArray>()
    private val handler = android.os.Handler(android.os.Looper.getMainLooper())
    var enabled = true

    private fun render(ms: Int, f: (Double) -> Double): ShortArray {
        val n = RATE * ms / 1000
        return ShortArray(n) { i ->
            val t = i / RATE.toDouble()
            val fadeIn = kotlin.math.min(1.0, i / 120.0)
            (f(t) * fadeIn * 0.6 * Short.MAX_VALUE).coerceIn(-32000.0, 32000.0).toInt().toShort()
        }
    }

    private fun sine(freq: Double, t: Double) = kotlin.math.sin(2 * Math.PI * freq * t)
    private fun note(freq: Double, t: Double, start: Double, decay: Double): Double {
        if (t < start) return 0.0
        val u = t - start
        return (sine(freq, u) * 0.7 + sine(freq * 2, u) * 0.2) * kotlin.math.exp(-decay * u)
    }

    private fun make(name: String): ShortArray = when (name) {
        "pop" -> render(140) { t -> sine(500 + 5000 * t, t) * kotlin.math.exp(-18 * t) }
        "flip" -> render(60) { t -> sine(1500.0, t) * kotlin.math.exp(-60 * t) }
        "step" -> render(80) { t -> sine(900.0, t) * kotlin.math.exp(-45 * t) * 0.6 }
        "bump" -> render(220) { t -> sine(170 - 260 * t, t) * kotlin.math.exp(-9 * t) }
        "place" -> render(150) { t -> (sine(330.0, t) + 0.5 * sine(660.0, t)) * kotlin.math.exp(-22 * t) * 0.7 }
        "bell" -> render(1100) { t ->
            val ring = { s: Double ->
                if (t < s) 0.0 else {
                    val u = t - s
                    (sine(2093.0, u) * 0.5 + sine(2637.0, u) * 0.3 + sine(3520.0, u) * 0.2) * kotlin.math.exp(-4.0 * u)
                }
            }
            ring(0.0) + ring(0.14) * 0.8
        }
        "chime" -> render(700) { t -> note(1047.0, t, 0.0, 6.0) + note(1319.0, t, 0.08, 6.0) + note(1568.0, t, 0.16, 5.0) }
        "match" -> render(450) { t -> note(784.0, t, 0.0, 8.0) + note(1047.0, t, 0.1, 6.0) }
        "wrong" -> render(320) { t -> sine(260 - 200 * t, t) * kotlin.math.exp(-6 * t) }
        "win" -> render(1300) { t ->
            note(523.0, t, 0.0, 5.0) + note(659.0, t, 0.14, 5.0) + note(784.0, t, 0.28, 5.0) + note(1047.0, t, 0.42, 2.5)
        }
        "shutter" -> render(160) { t ->
            val noise = (java.util.Random((t * 44100).toLong()).nextDouble() * 2 - 1)
            noise * (kotlin.math.exp(-60 * t) + if (t > 0.07) kotlin.math.exp(-60 * (t - 0.07)) else 0.0) * 0.8
        }
        // "딸깍": a sharp click and a lighter latch click
        "unlock" -> render(160) { t ->
            val click = { s: Double, f: Double, a: Double ->
                if (t < s) 0.0 else {
                    val u = t - s
                    val noise = java.util.Random((u * 44100).toLong() + 7).nextDouble() * 2 - 1
                    (sine(f, u) * 0.6 + noise * 0.4) * a * kotlin.math.exp(-120 * u)
                }
            }
            click(0.0, 2200.0, 1.0) + click(0.06, 3200.0, 0.7)
        }
        else -> ShortArray(1)
    }

    fun warmUp() {
        listOf("pop", "bell", "chime", "win", "unlock", "place", "step", "bump", "match", "flip").forEach { n ->
            synchronized(cache) { cache.getOrPut(n) { make(n) } }
        }
    }

    fun play(name: String) {
        if (!enabled) return
        val data = synchronized(cache) { cache.getOrPut(name) { make(name) } }
        try {
            val track = android.media.AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build(),
                )
                .setAudioFormat(
                    android.media.AudioFormat.Builder()
                        .setEncoding(android.media.AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(RATE)
                        .setChannelMask(android.media.AudioFormat.CHANNEL_OUT_MONO)
                        .build(),
                )
                .setBufferSizeInBytes(data.size * 2)
                .setTransferMode(android.media.AudioTrack.MODE_STATIC)
                .build()
            track.write(data, 0, data.size)
            track.play()
            handler.postDelayed({ track.release() }, data.size * 1000L / RATE + 300)
        } catch (e: Exception) {
            // too many sounds at once: skip this one
        }
    }
}

/** Says short lines out loud with the phone's voice (TTS), e.g. "아야!" or "야옹". */
class Speaker(context: Context) {
    private var ready = false
    private val tts = android.speech.tts.TextToSpeech(context.applicationContext) { status ->
        ready = status == android.speech.tts.TextToSpeech.SUCCESS
    }

    fun say(text: String, pitch: Float = 1.0f, rate: Float = 1.0f, korean: Boolean = true) {
        if (!ready) return
        tts.setLanguage(if (korean) java.util.Locale.KOREAN else java.util.Locale.US)
        tts.setPitch(pitch)
        tts.setSpeechRate(rate)
        tts.speak(text, android.speech.tts.TextToSpeech.QUEUE_FLUSH, null, text)
    }

    fun shutdown() {
        tts.stop()
        tts.shutdown()
    }
}

@Composable
fun rememberSpeaker(): Speaker {
    val context = LocalContext.current
    val speaker = androidx.compose.runtime.remember { Speaker(context) }
    androidx.compose.runtime.DisposableEffect(Unit) { onDispose { speaker.shutdown() } }
    return speaker
}
