package com.siyeon.universe.ui

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.siyeon.universe.AppSettings
import com.siyeon.universe.R
import com.siyeon.universe.apps.loadPicture
import kotlinx.coroutines.delay
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

/* ---------- real clock and battery ---------- */

@Composable
fun rememberNow(): State<LocalDateTime> = produceState(initialValue = LocalDateTime.now()) {
    while (true) {
        value = LocalDateTime.now()
        delay(1000)
    }
}

data class BatteryInfo(val percent: Int, val charging: Boolean)

@Composable
fun rememberBattery(): State<BatteryInfo> {
    val context = LocalContext.current
    val state = remember { mutableStateOf(BatteryInfo(100, false)) }
    DisposableEffect(context) {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(c: Context, intent: Intent) {
                val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
                val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100)
                val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
                val pct = if (level >= 0 && scale > 0) level * 100 / scale else 100
                val charging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
                    status == BatteryManager.BATTERY_STATUS_FULL
                state.value = BatteryInfo(pct, charging)
            }
        }
        ContextCompat.registerReceiver(
            context,
            receiver,
            IntentFilter(Intent.ACTION_BATTERY_CHANGED),
            ContextCompat.RECEIVER_NOT_EXPORTED,
        )
        onDispose { context.unregisterReceiver(receiver) }
    }
    return state
}

fun amPm(t: LocalDateTime): String = if (t.hour < 12) "오전" else "오후"
fun clock(t: LocalDateTime): String {
    val h = if (t.hour % 12 == 0) 12 else t.hour % 12
    return "%d:%02d".format(h, t.minute)
}
fun koreanDate(t: LocalDateTime): String =
    t.format(DateTimeFormatter.ofPattern("M월 d일 EEEE", Locale.KOREAN))

/* ---------- pieces of the phone ---------- */

/** The inner phone's background: the Christmas picture, or a picture chosen in 배경화면. */
@Composable
fun Wallpaper(modifier: Modifier = Modifier) {
    val path = AppSettings.wallpaperPath
    val custom = remember(path) { path?.let { loadPicture(it, 1600) } }
    if (custom != null) {
        Image(
            bitmap = custom,
            contentDescription = null,
            contentScale = if (AppSettings.wallpaperFill) ContentScale.Crop else ContentScale.Fit,
            modifier = modifier.fillMaxSize().background(SiyeonColors.Sky),
        )
    } else {
        Image(
            painter = painterResource(R.drawable.wallpaper),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            alignment = Alignment.BottomCenter,
            modifier = modifier.fillMaxSize(),
        )
    }
}

@Composable
fun BatteryIcon(info: BatteryInfo) {
    val fill = if (info.percent <= 20) SiyeonColors.BatteryLow else SiyeonColors.BatteryGreen
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(width = 26.dp, height = 13.dp)
                .border(2.dp, SiyeonColors.Ink, RoundedCornerShape(4.dp))
                .padding(2.dp),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(info.percent.coerceIn(8, 100) / 100f)
                    .clip(RoundedCornerShape(2.dp))
                    .background(fill),
            )
        }
        Box(
            modifier = Modifier
                .size(width = 3.dp, height = 5.dp)
                .background(SiyeonColors.Ink, RoundedCornerShape(topEnd = 2.dp, bottomEnd = 2.dp)),
        )
    }
}

/** Top row of the inner phone: shows the real phone's time and battery. */
@Composable
fun StatusBar(leftText: String? = null) {
    val now by rememberNow()
    val battery by rememberBattery()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(40.dp)
            .padding(start = 22.dp, end = 22.dp, top = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(leftText ?: clock(now), color = SiyeonColors.Ink, fontSize = 15.sp, style = GlowText)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            modifier = Modifier.semantics {
                contentDescription = "배터리 ${battery.percent}%" + if (battery.charging) ", 충전 중" else ""
            },
        ) {
            if (battery.charging) Text("⚡", fontSize = 12.sp, color = SiyeonColors.Ink)
            Text("${battery.percent}%", color = SiyeonColors.Ink, fontSize = 15.sp, style = GlowText)
            BatteryIcon(battery)
        }
    }
}

/**
 * The black phone body drawn inside the real phone: camera and speaker on top,
 * a rounded screen, and a round home button at the bottom.
 */
@Composable
fun PhoneFrame(onHomeButton: () -> Unit, screen: @Composable BoxScope.() -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SiyeonColors.Bezel)
            .windowInsetsPadding(WindowInsets.displayCutout),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(modifier = Modifier.height(34.dp).fillMaxWidth(), contentAlignment = Alignment.Center) {
            Box(Modifier.size(width = 60.dp, height = 6.dp).background(SiyeonColors.BezelLine, RoundedCornerShape(3.dp)))
            Box(
                Modifier
                    .offset(x = 46.dp)
                    .size(11.dp)
                    .background(SiyeonColors.BezelLine, CircleShape),
            )
        }
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 12.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(SiyeonColors.Sky),
            content = screen,
        )
        Box(modifier = Modifier.height(86.dp).fillMaxWidth(), contentAlignment = Alignment.Center) {
            Box(
                modifier = Modifier
                    .size(58.dp)
                    .clip(CircleShape)
                    .border(3.dp, SiyeonColors.HomeButton, CircleShape)
                    .clickable(onClick = onHomeButton)
                    .semantics { contentDescription = "홈 버튼" },
            )
        }
    }
}

/** A screen for one of the inner apps: title bar with a back arrow, then content. */
@Composable
fun AppScreen(
    title: String,
    color: Color,
    onBack: () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize().background(color)) {
        StatusBar()
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onBack)
                    .semantics { contentDescription = "뒤로 가기" },
                contentAlignment = Alignment.Center,
            ) {
                Text("‹", fontSize = 36.sp, color = SiyeonColors.Purple)
            }
            Spacer(Modifier.width(4.dp))
            Text(title, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = SiyeonColors.Ink)
        }
        Column(
            modifier = Modifier.fillMaxSize().padding(horizontal = 18.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            content = content,
        )
    }
}

/** Big round button that is easy for small fingers. */
@Composable
fun BigButton(
    text: String,
    color: Color,
    modifier: Modifier = Modifier,
    textColor: Color = SiyeonColors.Ink,
    onClick: () -> Unit,
) {
    Box(
        modifier = modifier
            .height(60.dp)
            .clip(RoundedCornerShape(30.dp))
            .background(color)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, fontSize = 19.sp, fontWeight = FontWeight.Bold, color = textColor, maxLines = 1)
    }
}

@Composable
fun TotoImage(modifier: Modifier = Modifier, hat: Boolean = false, pose: String = "sit") {
    val res = when (pose) {
        "wave" -> R.drawable.toto_wave
        "sleep" -> R.drawable.toto_sleep
        else -> if (hat) R.drawable.toto_hat else R.drawable.toto
    }
    Image(
        painter = painterResource(res),
        contentDescription = "고양이 토토",
        modifier = modifier,
    )
}

/**
 * The inner phone is laid out for a screen about 380 wide and 860 tall.
 * On smaller phones (for example Galaxy A5) everything is scaled down evenly so nothing is cut off.
 * Very large system font sizes are capped a little for the same reason.
 */
@Composable
fun FitToScreen(content: @Composable () -> Unit) {
    androidx.compose.foundation.layout.BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val base = androidx.compose.ui.platform.LocalDensity.current
        val factor = minOf(1f, maxHeight.value / 860f, maxWidth.value / 380f).coerceAtLeast(0.6f)
        val fitted = androidx.compose.ui.unit.Density(
            density = base.density * factor,
            fontScale = base.fontScale.coerceAtMost(1.1f),
        )
        androidx.compose.runtime.CompositionLocalProvider(
            androidx.compose.ui.platform.LocalDensity provides fitted,
            content = content,
        )
    }
}
