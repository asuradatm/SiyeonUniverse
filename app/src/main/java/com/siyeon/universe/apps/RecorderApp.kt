package com.siyeon.universe.apps

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.siyeon.universe.ui.AppScreen
import com.siyeon.universe.ui.SiyeonColors
import kotlinx.coroutines.delay
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private fun recordingsDir(c: Context) = File(c.filesDir, "recordings").apply { mkdirs() }
private fun listRecordings(c: Context) =
    recordingsDir(c).listFiles { f -> f.extension == "m4a" }?.sortedByDescending { it.lastModified() } ?: emptyList()

@Composable
fun RecorderApp(onBack: () -> Unit) {
    val context = LocalContext.current
    var files by remember { mutableStateOf(listRecordings(context)) }
    var recorder by remember { mutableStateOf<MediaRecorder?>(null) }
    var player by remember { mutableStateOf<MediaPlayer?>(null) }
    var playingPath by remember { mutableStateOf<String?>(null) }
    var startedAt by remember { mutableLongStateOf(0L) }
    var seconds by remember { mutableLongStateOf(0L) }
    val recording = recorder != null

    fun stopPlaying() {
        player?.release()
        player = null
        playingPath = null
    }

    fun stopRecording() {
        recorder?.let {
            try { it.stop() } catch (_: Exception) {}
            it.release()
        }
        recorder = null
        files = listRecordings(context)
    }

    fun startRecording() {
        stopPlaying()
        val file = File(recordingsDir(context), "rec_${System.currentTimeMillis()}.m4a")
        try {
            val r = if (Build.VERSION.SDK_INT >= 31) MediaRecorder(context) else @Suppress("DEPRECATION") MediaRecorder()
            r.setAudioSource(MediaRecorder.AudioSource.MIC)
            r.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            r.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            r.setAudioSamplingRate(44100)
            r.setAudioEncodingBitRate(96000)
            r.setOutputFile(file.absolutePath)
            r.prepare()
            r.start()
            recorder = r
            startedAt = System.currentTimeMillis()
        } catch (e: Exception) {
            file.delete()
            Toast.makeText(context, "녹음을 시작하지 못했어요", Toast.LENGTH_SHORT).show()
        }
    }

    val askMic = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { ok ->
        if (ok) startRecording() else Toast.makeText(context, "마이크를 허용해야 녹음할 수 있어요", Toast.LENGTH_SHORT).show()
    }

    LaunchedEffect(recording) {
        while (recording) {
            seconds = (System.currentTimeMillis() - startedAt) / 1000
            delay(250)
        }
    }
    DisposableEffect(Unit) { onDispose { stopRecording(); stopPlaying() } }

    AppScreen("녹음", SiyeonColors.Blue, onBack) {
        Spacer(Modifier.height(16.dp))
        Box(
            modifier = Modifier
                .size(170.dp)
                .clip(CircleShape)
                .background(if (recording) Color(0xFFFF7F9A) else Color.White)
                .border(6.dp, if (recording) Color(0xFFFFC2D0) else SiyeonColors.LavenderLight, CircleShape)
                .clickable {
                    if (recording) {
                        stopRecording()
                    } else if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
                        PackageManager.PERMISSION_GRANTED
                    ) {
                        startRecording()
                    } else {
                        askMic.launch(Manifest.permission.RECORD_AUDIO)
                    }
                }
                .semantics { contentDescription = if (recording) "녹음 멈추기" else "녹음 시작" },
            contentAlignment = Alignment.Center,
        ) {
            Text("🎙️", fontSize = 70.sp)
        }
        Spacer(Modifier.height(12.dp))
        Text(
            if (recording) "녹음 중 %d:%02d".format(seconds / 60, seconds % 60) else "마이크를 누르면 녹음해요",
            fontSize = 21.sp,
            fontWeight = FontWeight.Bold,
            color = if (recording) Color(0xFFE0485A) else SiyeonColors.Ink,
        )
        Spacer(Modifier.height(16.dp))
        LazyColumn(modifier = Modifier.fillMaxWidth().weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            itemsIndexed(files, key = { _, f -> f.path }) { i, f ->
                val isPlaying = playingPath == f.path
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color.White.copy(alpha = 0.9f))
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(SiyeonColors.Lavender)
                            .clickable {
                                if (isPlaying) {
                                    stopPlaying()
                                } else {
                                    stopPlaying()
                                    try {
                                        player = MediaPlayer().apply {
                                            setDataSource(f.absolutePath)
                                            setOnCompletionListener { stopPlaying() }
                                            prepare()
                                            start()
                                        }
                                        playingPath = f.path
                                    } catch (e: Exception) {
                                        stopPlaying()
                                    }
                                }
                            }
                            .semantics { contentDescription = if (isPlaying) "멈추기" else "듣기" },
                        contentAlignment = Alignment.Center,
                    ) { Text(if (isPlaying) "■" else "▶", fontSize = 20.sp, color = Color.White) }
                    Column(modifier = Modifier.weight(1f).padding(start = 12.dp)) {
                        Text("녹음 ${files.size - i}", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = SiyeonColors.Ink)
                        Text(
                            SimpleDateFormat("M월 d일 a h:mm", Locale.KOREAN).format(Date(f.lastModified())),
                            fontSize = 14.sp,
                            color = SiyeonColors.SoftPurple,
                        )
                    }
                    Text(
                        "지우기",
                        fontSize = 15.sp,
                        color = SiyeonColors.SoftPurple,
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                if (isPlaying) stopPlaying()
                                f.delete()
                                files = listRecordings(context)
                            }
                            .padding(10.dp),
                    )
                }
            }
        }
        Spacer(Modifier.height(10.dp))
    }
}
