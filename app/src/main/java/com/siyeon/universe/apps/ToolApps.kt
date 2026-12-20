package com.siyeon.universe.apps

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.siyeon.universe.ui.AppScreen
import com.siyeon.universe.ui.BigButton
import com.siyeon.universe.ui.SiyeonColors
import com.siyeon.universe.ui.TotoImage

/* ---------------- 계산기 ---------------- */

private fun fmt(v: Double): String =
    if (v == Math.floor(v) && !v.isInfinite() && kotlin.math.abs(v) < 1e12) v.toLong().toString()
    else "%.6f".format(v).trimEnd('0').trimEnd('.')

private fun calcOp(a: Double, op: String, b: Double): Double? = when (op) {
    "+" -> a + b
    "−" -> a - b
    "×" -> a * b
    "÷" -> if (b == 0.0) null else a / b
    else -> b
}

@Composable
fun CalculatorApp(onBack: () -> Unit) {
    var display by remember { mutableStateOf("0") }
    var stored by remember { mutableStateOf<Double?>(null) }
    var op by remember { mutableStateOf<String?>(null) }
    var typingNew by remember { mutableStateOf(true) }
    var expression by remember { mutableStateOf("") }
    val history = remember { mutableStateListOf<String>() }

    fun press(key: String) {
        when (key) {
            "C" -> { display = "0"; stored = null; op = null; typingNew = true; expression = "" }
            "⌫" -> if (!typingNew) display = display.dropLast(1).ifEmpty { "0" }
            "+", "−", "×", "÷" -> {
                val cur = display.toDoubleOrNull() ?: 0.0
                val s = stored
                val o = op
                if (s != null && o != null && !typingNew) {
                    val r = calcOp(s, o, cur)
                    if (r == null) { display = "0으로 못 나눠요"; stored = null; op = null; typingNew = true; return }
                    stored = r; display = fmt(r)
                } else if (s == null || !typingNew) {
                    stored = cur
                }
                op = key
                expression = "${fmt(stored ?: cur)} $key"
                typingNew = true
            }
            "=" -> {
                val s = stored
                val o = op
                val cur = display.toDoubleOrNull()
                if (s != null && o != null && cur != null) {
                    val r = calcOp(s, o, cur)
                    val line = "${fmt(s)} $o ${fmt(cur)} = " + (r?.let { fmt(it) } ?: "?")
                    history.add(0, line)
                    if (history.size > 10) history.removeAt(history.size - 1)
                    display = r?.let { fmt(it) } ?: "0으로 못 나눠요"
                    expression = ""
                    stored = null; op = null; typingNew = true
                }
            }
            "." -> {
                if (typingNew) { display = "0."; typingNew = false } else if (!display.contains('.')) display += "."
            }
            else -> {
                if (typingNew || display == "0" || display.toDoubleOrNull() == null) { display = key; typingNew = false }
                else if (display.length < 12) display += key
            }
        }
    }

    val rows = listOf(
        listOf("C", "÷", "×", "⌫"),
        listOf("7", "8", "9", "−"),
        listOf("4", "5", "6", "+"),
        listOf("1", "2", "3", "="),
        listOf("0", ".", "", ""),
    )

    AppScreen("계산기", SiyeonColors.Mint, onBack) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .height(110.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(Color.White.copy(alpha = 0.8f))
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.End,
        ) {
            Column(modifier = Modifier.weight(1f, fill = false)) {
                history.take(2).reversed().forEach {
                    Text(it, fontSize = 13.sp, color = SiyeonColors.SoftPurple)
                }
            }
            Text(expression, fontSize = 16.sp, color = SiyeonColors.SoftPurple)
            Text(display, fontSize = 38.sp, fontWeight = FontWeight.Bold, color = SiyeonColors.Ink, maxLines = 1)
        }
        Spacer(Modifier.height(12.dp))
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            rows.forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    row.forEach { key ->
                        val isOp = key in listOf("÷", "×", "−", "+", "=")
                        val bg = when {
                            key.isEmpty() -> Color.Transparent
                            key == "=" -> Color(0xFFFF9F6B)
                            isOp -> Color(0xFFFFC9A8)
                            key == "C" || key == "⌫" -> SiyeonColors.LavenderLight
                            else -> Color.White
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1.25f)
                                .clip(RoundedCornerShape(22.dp))
                                .background(bg)
                                .then(if (key.isEmpty()) Modifier else Modifier.clickable { press(key) }),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(key, fontSize = 26.sp, color = SiyeonColors.Ink, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

/* ---------------- 플래시 ---------------- */

private fun Context.findActivity(): Activity? {
    var c: Context = this
    while (c is ContextWrapper) {
        if (c is Activity) return c
        c = c.baseContext
    }
    return null
}

@Composable
fun FlashApp(onBack: () -> Unit) {
    val activity = LocalContext.current.findActivity()
    var on by remember { mutableStateOf(true) }
    var level by remember { mutableFloatStateOf(0.8f) }

    // Turns the screen itself into the flashlight; brightness goes back to normal on leaving.
    LaunchedEffect(on, level) {
        activity?.window?.let { w ->
            val attrs = w.attributes
            attrs.screenBrightness = if (on) level.coerceAtLeast(0.05f) else -1f
            w.attributes = attrs
        }
    }
    DisposableEffect(Unit) {
        onDispose {
            activity?.window?.let { w ->
                val attrs = w.attributes
                attrs.screenBrightness = -1f
                w.attributes = attrs
            }
        }
    }

    val shown = if (on) level else 0f
    val bg = if (on) Color.White else Color(0xFF2B2440)
    AppScreen("플래시", bg, onBack) {
        Box(modifier = Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
            // 토토 is easy to see when the light is bright and fades away in the dark.
            TotoImage(Modifier.height(220.dp).alpha(0.15f + 0.85f * shown))
        }
        Text("밝기", fontSize = 18.sp, color = if (on) SiyeonColors.Ink else Color.White)
        Slider(
            value = level,
            onValueChange = { level = it },
            enabled = on,
            colors = SliderDefaults.colors(thumbColor = SiyeonColors.Lavender, activeTrackColor = SiyeonColors.Lavender),
            modifier = Modifier.padding(horizontal = 12.dp),
        )
        BigButton(
            if (on) "끄기" else "켜기",
            SiyeonColors.Lavender,
            textColor = Color.White,
            modifier = Modifier.fillMaxWidth(),
        ) { on = !on }
        Spacer(Modifier.height(24.dp))
    }
}

/* ---------------- 준비 중 ---------------- */

@Composable
fun ComingSoonApp(title: String, onBack: () -> Unit) {
    AppScreen(title, SiyeonColors.LavenderLight, onBack) {
        Spacer(Modifier.height(40.dp))
        TotoImage(Modifier.height(200.dp), pose = "wave")
        Spacer(Modifier.height(20.dp))
        Text(
            "토토가 열심히 만들고 있어요!\n다음 버전에서 만나요.",
            fontSize = 22.sp,
            color = SiyeonColors.Ink,
            textAlign = TextAlign.Center,
            lineHeight = 32.sp,
        )
    }
}
