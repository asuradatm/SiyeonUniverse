package com.siyeon.universe.apps

import android.media.RingtoneManager
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.siyeon.universe.AppSettings
import com.siyeon.universe.LoopSound
import com.siyeon.universe.SoundPickerRow
import com.siyeon.universe.ui.AppScreen
import com.siyeon.universe.ui.BigButton
import com.siyeon.universe.ui.SiyeonColors
import com.siyeon.universe.ui.TotoImage
import kotlinx.coroutines.delay

private fun formatStopwatch(ms: Long): String {
    val m = ms / 60000
    val s = (ms / 1000) % 60
    val cs = (ms / 10) % 100
    return "%02d:%02d.%02d".format(m, s, cs)
}

@Composable
private fun HoppingToto(moving: Boolean, height: Int = 110) {
    val transition = rememberInfiniteTransition(label = "toto")
    val hop by transition.animateFloat(
        initialValue = 0f,
        targetValue = -18f,
        animationSpec = infiniteRepeatable(tween(260), RepeatMode.Reverse),
        label = "hop",
    )
    TotoImage(Modifier.height(height.dp).offset(y = if (moving) hop.dp else 0.dp))
}

/* ---------------- 스톱워치 ---------------- */

@Composable
fun StopwatchApp(onBack: () -> Unit) {
    var running by remember { mutableStateOf(false) }
    var elapsed by remember { mutableLongStateOf(0L) }
    var startedAt by remember { mutableLongStateOf(0L) }
    val laps = remember { mutableStateListOf<Long>() }

    LaunchedEffect(running) {
        while (running) {
            elapsed = System.currentTimeMillis() - startedAt
            delay(16)
        }
    }

    AppScreen("스톱워치", SiyeonColors.Yellow, onBack) {
        Spacer(Modifier.height(10.dp))
        HoppingToto(moving = running)
        Text(
            formatStopwatch(elapsed),
            fontSize = 54.sp,
            fontWeight = FontWeight.Bold,
            color = SiyeonColors.Purple,
        )
        Spacer(Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            BigButton(if (running) "멈춤" else "시작", SiyeonColors.Lavender, textColor = Color.White) {
                if (running) {
                    running = false
                } else {
                    startedAt = System.currentTimeMillis() - elapsed
                    running = true
                }
            }
            BigButton("기록", Color.White) { if (running) laps.add(0, elapsed) }
            BigButton("다시", Color.White) {
                running = false
                elapsed = 0L
                laps.clear()
            }
        }
        Spacer(Modifier.height(16.dp))
        LazyColumn(modifier = Modifier.fillMaxWidth()) {
            itemsIndexed(laps) { i, lap ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color.White.copy(alpha = 0.7f))
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text("기록 ${laps.size - i}", fontSize = 17.sp, color = SiyeonColors.Ink)
                    Text(formatStopwatch(lap), fontSize = 17.sp, color = SiyeonColors.Ink)
                }
            }
        }
    }
}

/* ---------------- 타이머 ---------------- */

@Composable
fun TimerApp(onBack: () -> Unit) {
    val context = LocalContext.current
    var totalSec by remember { mutableIntStateOf(60) }
    var leftMs by remember { mutableLongStateOf(60_000L) }
    var running by remember { mutableStateOf(false) }
    var finished by remember { mutableStateOf(false) }
    val loop = remember { LoopSound(context) }
    DisposableEffect(Unit) { onDispose { loop.stop() } }

    LaunchedEffect(running) {
        var last = System.currentTimeMillis()
        while (running && leftMs > 0) {
            delay(50)
            val now = System.currentTimeMillis()
            leftMs = (leftMs - (now - last)).coerceAtLeast(0)
            last = now
        }
        if (running && leftMs == 0L) {
            running = false
            finished = true
            loop.start(AppSettings.timerSound, RingtoneManager.TYPE_RINGTONE)
        }
    }

    fun setTotal(sec: Int) {
        totalSec = sec.coerceIn(10, 99 * 60)
        leftMs = totalSec * 1000L
        finished = false
    }

    AppScreen("타이머", SiyeonColors.Pink, onBack) {
        Spacer(Modifier.height(6.dp))
        val progress = if (totalSec > 0) leftMs / (totalSec * 1000f) else 0f
        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(230.dp)) {
            Canvas(modifier = Modifier.size(230.dp)) {
                val stroke = 22.dp.toPx()
                val inset = stroke / 2
                drawArc(
                    color = Color.White.copy(alpha = 0.7f),
                    startAngle = 0f, sweepAngle = 360f, useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = Size(size.width - stroke, size.height - stroke),
                    style = Stroke(stroke),
                )
                drawArc(
                    color = SiyeonColors.Lavender,
                    startAngle = -90f, sweepAngle = 360f * progress, useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = Size(size.width - stroke, size.height - stroke),
                    style = Stroke(stroke, cap = StrokeCap.Round),
                )
            }
            if (finished) {
                HoppingToto(moving = true, height = 120)
            } else {
                val sec = ((leftMs + 999) / 1000).toInt()
                Text(
                    "%d:%02d".format(sec / 60, sec % 60),
                    fontSize = 52.sp,
                    fontWeight = FontWeight.Bold,
                    color = SiyeonColors.Purple,
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            if (finished) "다 됐어요!" else if (running) "토토가 기다리고 있어요" else "시간을 정해 주세요",
            fontSize = 20.sp,
            color = SiyeonColors.Ink,
        )
        Spacer(Modifier.height(12.dp))
        if (finished) {
            BigButton("그만!", SiyeonColors.Lavender, textColor = Color.White, modifier = Modifier.fillMaxWidth()) {
                loop.stop()
                finished = false
                setTotal(totalSec)
            }
        } else {
        if (!running) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                BigButton("-1분", Color.White) { setTotal(totalSec - 60) }
                BigButton("+1분", Color.White) { setTotal(totalSec + 60) }
                BigButton("+10초", Color.White) { setTotal(totalSec + 10) }
            }
            Spacer(Modifier.height(10.dp))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            BigButton(if (running) "멈춤" else "시작", SiyeonColors.Lavender, textColor = Color.White) {
                if (!running && leftMs == 0L) setTotal(totalSec)
                finished = false
                running = !running
            }
            BigButton("다시", Color.White) {
                running = false
                setTotal(totalSec)
            }
        }
        if (!running) {
            Spacer(Modifier.height(16.dp))
            SoundPickerRow(
                current = AppSettings.timerSound,
                type = RingtoneManager.TYPE_RINGTONE,
                defaultLabel = "기본 벨소리",
            ) {
                AppSettings.timerSound = it
                AppSettings.save(context)
            }
        }
        }
    }
}
