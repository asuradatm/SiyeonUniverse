package com.siyeon.universe.apps

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.siyeon.universe.ui.AppScreen
import com.siyeon.universe.ui.BigButton
import com.siyeon.universe.ui.SiyeonColors
import kotlinx.coroutines.delay
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate
import kotlin.random.Random

/* ======================= 식물 키우기 ======================= */

private val stageNames = listOf("씨앗", "새싹", "어린 잎", "꽃봉오리", "꽃")
private val stagePoints = listOf(0, 3, 7, 12, 18)
private val potColors = listOf(
    Color(0xFFE38B5B), Color(0xFFFFB3C6), Color(0xFFB79BEA), Color(0xFF8CCBEB), Color(0xFFFFD66B),
)
private val Outline = Color(0xFF3B2F2F)

private class PlantState(c: Context) {
    private val p = c.getSharedPreferences("plant", Context.MODE_PRIVATE)
    var points = p.getInt("points", 0)
    var name = p.getString("name", "") ?: ""
    var pot = p.getInt("pot", 0)
    var waterDate = p.getString("waterDate", "") ?: ""
    var waterCount = p.getInt("waterCount", 0)
    var fertDate = p.getString("fertDate", "") ?: ""
    var weedsDate = p.getString("weedsDate", "") ?: ""
    var weeds = p.getInt("weeds", 0)

    fun save() {
        p.edit().putInt("points", points).putString("name", name).putInt("pot", pot)
            .putString("waterDate", waterDate).putInt("waterCount", waterCount)
            .putString("fertDate", fertDate).putString("weedsDate", weedsDate).putInt("weeds", weeds)
            .apply()
    }
}

private fun stageOf(points: Int): Int = stagePoints.indexOfLast { points >= it }.coerceAtLeast(0)

private fun DrawScope.leaf(at: Offset, angle: Float, len: Float) {
    rotate(angle, at) {
        drawOval(Color(0xFF6CC28A), Offset(at.x, at.y - len * 0.22f), Size(len, len * 0.44f))
        drawOval(Outline, Offset(at.x, at.y - len * 0.22f), Size(len, len * 0.44f), style = Stroke(4f))
    }
}

private fun DrawScope.drawPlant(stage: Int, pot: Color) {
    val w = size.width
    val h = size.height
    val cx = w / 2
    val potTop = h * 0.64f
    val potBottom = h * 0.97f
    val topHalf = w * 0.22f
    val bottomHalf = w * 0.16f
    // plant
    val stemTops = listOf(0f, 0.14f, 0.27f, 0.4f, 0.46f)
    val stemTop = potTop - h * stemTops[stage]
    if (stage == 0) {
        drawOval(Color(0xFF8A5E40), Offset(cx - 12f, potTop - 10f), Size(24f, 14f))
    } else {
        drawLine(Outline, Offset(cx, potTop), Offset(cx, stemTop), 14f)
        drawLine(Color(0xFF58A877), Offset(cx, potTop), Offset(cx, stemTop), 8f)
        val l = w * 0.16f
        leaf(Offset(cx, stemTop + h * 0.04f), -30f, l)
        leaf(Offset(cx, stemTop + h * 0.04f), 210f, l)
        if (stage >= 2) {
            leaf(Offset(cx, potTop - h * 0.08f), -15f, l * 1.1f)
            leaf(Offset(cx, potTop - h * 0.08f), 195f, l * 1.1f)
        }
        if (stage == 3) {
            drawOval(Color(0xFFFF8FB0), Offset(cx - 16f, stemTop - 34f), Size(32f, 40f))
            drawOval(Outline, Offset(cx - 16f, stemTop - 34f), Size(32f, 40f), style = Stroke(4f))
        }
        if (stage == 4) {
            val r = w * 0.065f
            val center = Offset(cx, stemTop - r * 1.2f)
            for (i in 0 until 6) {
                val a = Math.toRadians(i * 60.0)
                val pc = Offset(center.x + (r * 1.25f * Math.cos(a)).toFloat(), center.y + (r * 1.25f * Math.sin(a)).toFloat())
                drawCircle(Color(0xFFFF8FB0), r, pc)
                drawCircle(Outline, r, pc, style = Stroke(4f))
            }
            drawCircle(Color(0xFFFFD66B), r * 0.9f, center)
            drawCircle(Outline, r * 0.9f, center, style = Stroke(4f))
        }
    }
    // pot
    val body = Path().apply {
        moveTo(cx - topHalf, potTop)
        lineTo(cx + topHalf, potTop)
        lineTo(cx + bottomHalf, potBottom)
        lineTo(cx - bottomHalf, potBottom)
        close()
    }
    drawPath(body, pot)
    drawPath(body, Outline, style = Stroke(5f))
    val rimH = h * 0.07f
    drawRoundRect(pot, Offset(cx - topHalf - 10f, potTop - rimH / 2), Size((topHalf + 10f) * 2, rimH),
        androidx.compose.ui.geometry.CornerRadius(12f))
    drawRoundRect(Outline, Offset(cx - topHalf - 10f, potTop - rimH / 2), Size((topHalf + 10f) * 2, rimH),
        androidx.compose.ui.geometry.CornerRadius(12f), style = Stroke(5f))
}

@Composable
fun PlantApp(onBack: () -> Unit) {
    val context = LocalContext.current
    val s = remember { PlantState(context) }
    val today = LocalDate.now().toString()
    if (s.weedsDate != today) {
        s.weedsDate = today
        s.weeds = Random.nextInt(0, 3)
        s.save()
    }
    if (s.waterDate != today) {
        s.waterDate = today
        s.waterCount = 0
        s.save()
    }
    var points by remember { mutableIntStateOf(s.points) }
    var weeds by remember { mutableIntStateOf(s.weeds) }
    var pot by remember { mutableIntStateOf(s.pot) }
    var name by remember { mutableStateOf(s.name) }
    var effect by remember { mutableStateOf<String?>(null) }
    val stage = stageOf(points)

    LaunchedEffect(effect) {
        if (effect != null) {
            delay(1200)
            effect = null
        }
    }

    fun say(msg: String) = Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()

    AppScreen("식물 키우기", SiyeonColors.Mint, onBack) {
        Column(modifier = Modifier.fillMaxWidth().weight(1f).verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                (if (name.isBlank()) "내 화분" else name) + " · " + stageNames[stage],
                fontSize = 22.sp, fontWeight = FontWeight.Bold, color = SiyeonColors.Ink,
            )
            val next = stagePoints.getOrNull(stage + 1)
            Text(
                if (next == null) "활짝 피었어요!" else "다음 단계까지 ${next - points}번 더 돌봐 줘요",
                fontSize = 16.sp, color = SiyeonColors.SoftPurple,
            )
            Box(modifier = Modifier.fillMaxWidth().height(280.dp), contentAlignment = Alignment.Center) {
                Canvas(modifier = Modifier.fillMaxSize().semantics { contentDescription = "화분: " + stageNames[stage] }) {
                    drawPlant(stage, potColors[pot])
                }
                val fx = effect
                if (fx != null) Text(fx, fontSize = 48.sp, modifier = Modifier.align(Alignment.TopCenter))
                if (weeds > 0) {
                    Row(modifier = Modifier.align(Alignment.BottomStart).padding(start = 10.dp, bottom = 10.dp)) {
                        repeat(weeds) {
                            Text(
                                "🌿",
                                fontSize = 36.sp,
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable {
                                        weeds--
                                        s.weeds = weeds; s.save()
                                        say("잡초를 뽑았어요!")
                                    }
                                    .semantics { contentDescription = "잡초 뽑기" }
                                    .padding(4.dp),
                            )
                        }
                    }
                }
            }
            if (weeds > 0) Text("잡초 ${weeds}개! 눌러서 뽑아 주세요", fontSize = 16.sp, color = Color(0xFFE0485A))
            Spacer(Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                BigButton("💧 물 주기", Color(0xFFD4E9FF), Modifier.weight(1f)) {
                    when {
                        stage == 4 -> say("꽃이 활짝 피었어요! 새 씨앗을 심어 볼까요?")
                        weeds > 0 -> say("잡초를 먼저 뽑아 줘요!")
                        s.waterCount >= 3 -> say("오늘은 물을 충분히 마셨어요. 내일 또 줘요!")
                        else -> {
                            s.waterCount++
                            points++
                            effect = "💧"
                            s.points = points
                            s.save()
                        }
                    }
                }
                BigButton("✨ 영양제", Color(0xFFFFF1B8), Modifier.weight(1f)) {
                    when {
                        stage == 4 -> say("꽃이 활짝 피었어요!")
                        s.fertDate == today -> say("영양제는 하루에 한 번만 줘요")
                        else -> {
                            s.fertDate = today
                            points += 2
                            effect = "✨"
                            s.points = points
                            s.save()
                        }
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            Text("화분 색 고르기", fontSize = 16.sp, color = SiyeonColors.SoftPurple)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                potColors.forEachIndexed { i, c ->
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(c)
                            .border(if (i == pot) 4.dp else 2.dp, if (i == pot) SiyeonColors.Ink else Color.White, CircleShape)
                            .clickable { pot = i; s.pot = i; s.save() },
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            BigTextBox(name, { name = it.take(10) }, "화분 이름 붙이기 (예: 꽃순이)")
            Spacer(Modifier.height(8.dp))
            BigButton("이름 저장", Color.White, Modifier.fillMaxWidth()) {
                s.name = name.trim(); s.save()
                say("이름을 붙였어요!")
            }
            if (stage == 4) {
                Spacer(Modifier.height(8.dp))
                BigButton("🌱 새 씨앗 심기", SiyeonColors.Lavender, Modifier.fillMaxWidth(), textColor = Color.White) {
                    points = 0
                    s.points = 0; s.save()
                }
            }
            Spacer(Modifier.height(14.dp))
        }
    }
}

/* ======================= 농장 ======================= */

private data class Crop(val id: String, val name: String, val emoji: String, val growMs: Long)

private val crops = listOf(
    Crop("carrot", "당근", "🥕", 60_000L),
    Crop("strawberry", "딸기", "🍓", 120_000L),
    Crop("tomato", "토마토", "🍅", 180_000L),
    Crop("corn", "옥수수", "🌽", 240_000L),
)

private data class Plot(val crop: String?, val at: Long, val watered: Boolean)

private fun loadPlots(c: Context): List<Plot> {
    val raw = NoteStore.get(c, "farm_plots") ?: return List(9) { Plot(null, 0, false) }
    val arr = JSONArray(raw)
    return (0 until 9).map { i ->
        val o = arr.optJSONObject(i) ?: JSONObject()
        Plot(o.optString("crop").ifEmpty { null }, o.optLong("at"), o.optBoolean("watered"))
    }
}

private fun savePlots(c: Context, plots: List<Plot>) {
    val arr = JSONArray()
    plots.forEach { arr.put(JSONObject().put("crop", it.crop ?: "").put("at", it.at).put("watered", it.watered)) }
    NoteStore.put(c, "farm_plots", arr.toString())
}

private fun progressOf(p: Plot, now: Long): Float {
    val crop = crops.firstOrNull { it.id == p.crop } ?: return 0f
    val speed = if (p.watered) 2f else 1f
    return ((now - p.at) * speed / crop.growMs).coerceIn(0f, 1f)
}

@Composable
fun FarmApp(onBack: () -> Unit) {
    val context = LocalContext.current
    val plots = remember { mutableStateListOf<Plot>().apply { addAll(loadPlots(context)) } }
    val basket = remember { JSONObject(NoteStore.get(context, "farm_basket") ?: "{}") }
    var basketVersion by remember { mutableIntStateOf(0) }
    var seed by remember { mutableStateOf(crops[0]) }
    val now by produceState(System.currentTimeMillis()) {
        while (true) {
            value = System.currentTimeMillis()
            delay(1000)
        }
    }

    fun say(msg: String) = Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()

    AppScreen("농장", SiyeonColors.Peach, onBack) {
        Text("심을 씨앗을 골라요", fontSize = 16.sp, color = SiyeonColors.SoftPurple)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            crops.forEach { c ->
                val sel = c == seed
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (sel) SiyeonColors.Lavender else Color.White)
                        .clickable { seed = c }
                        .padding(vertical = 6.dp),
                ) {
                    Text(c.emoji, fontSize = 26.sp)
                    Text(c.name, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = if (sel) Color.White else SiyeonColors.Ink)
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        Column(modifier = Modifier.fillMaxWidth().weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            (0 until 3).forEach { r ->
                Row(modifier = Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    (0 until 3).forEach { col ->
                        val i = r * 3 + col
                        val p = plots[i]
                        val crop = crops.firstOrNull { it.id == p.crop }
                        val prog = progressOf(p, now)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxSize()
                                .clip(RoundedCornerShape(20.dp))
                                .background(if (p.watered) Color(0xFF8A5A38) else Color(0xFFB07A50))
                                .clickable {
                                    when {
                                        crop == null -> {
                                            plots[i] = Plot(seed.id, System.currentTimeMillis(), false)
                                            savePlots(context, plots)
                                        }
                                        prog >= 1f -> {
                                            basket.put(crop.id, basket.optInt(crop.id) + 1)
                                            NoteStore.put(context, "farm_basket", basket.toString())
                                            basketVersion++
                                            plots[i] = Plot(null, 0, false)
                                            savePlots(context, plots)
                                            say("${crop.name} 수확!")
                                        }
                                        !p.watered -> {
                                            plots[i] = p.copy(watered = true)
                                            savePlots(context, plots)
                                            say("💧 물을 줬어요! 두 배로 빨리 자라요")
                                        }
                                        else -> say("${crop.name}가 자라고 있어요")
                                    }
                                }
                                .semantics {
                                    contentDescription = when {
                                        crop == null -> "빈 밭"
                                        prog >= 1f -> "${crop.name} 수확하기"
                                        else -> "${crop.name} 자라는 중"
                                    }
                                },
                            contentAlignment = Alignment.Center,
                        ) {
                            when {
                                crop == null -> Text("+", fontSize = 34.sp, color = Color.White.copy(alpha = 0.6f))
                                prog >= 1f -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(crop.emoji, fontSize = 40.sp)
                                    Text(
                                        "수확!", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White,
                                        modifier = Modifier.clip(RoundedCornerShape(8.dp)).background(Color(0xFFE0485A))
                                            .padding(horizontal = 6.dp),
                                    )
                                }
                                else -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(if (prog < 0.4f) "🌱" else "🌿", fontSize = 34.sp)
                                    Box(
                                        modifier = Modifier.padding(top = 4.dp).size(width = 60.dp, height = 8.dp)
                                            .clip(RoundedCornerShape(4.dp)).background(Color.White.copy(alpha = 0.5f)),
                                    ) {
                                        Box(
                                            modifier = Modifier.fillMaxSize().fillMaxWidth(prog.coerceAtLeast(0.05f))
                                                .background(Color(0xFF7CD4A0)),
                                        )
                                    }
                                    if (p.watered) Text("💧", fontSize = 13.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        val v = basketVersion
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(Color.White.copy(alpha = 0.9f))
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("바구니 🧺", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = SiyeonColors.Ink)
            crops.forEach { c ->
                Text("${c.emoji} ${basket.optInt(c.id) + v * 0}", fontSize = 18.sp, color = SiyeonColors.Ink)
            }
        }
        Spacer(Modifier.height(14.dp))
    }
}
