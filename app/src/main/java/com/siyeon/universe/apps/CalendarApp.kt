package com.siyeon.universe.apps

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.siyeon.universe.ui.AppScreen
import com.siyeon.universe.ui.BigButton
import com.siyeon.universe.ui.SiyeonColors
import org.json.JSONObject
import java.time.LocalDate
import java.time.YearMonth

private val stickers = listOf("⭐", "❤️", "🎀", "🍓", "🎄", "🎁", "🐱", "🌈")

private data class DayInfo(val note: String, val sticker: String?)

private fun loadDay(c: Context, d: LocalDate): DayInfo {
    val o = NoteStore.get(c, "cal_$d")?.let { JSONObject(it) } ?: return DayInfo("", null)
    return DayInfo(o.optString("note"), o.optString("sticker").ifEmpty { null })
}

private fun saveDay(c: Context, d: LocalDate, info: DayInfo) {
    if (info.note.isBlank() && info.sticker == null) {
        NoteStore.put(c, "cal_$d", null)
    } else {
        NoteStore.put(c, "cal_$d", JSONObject().put("note", info.note).put("sticker", info.sticker ?: "").toString())
    }
}

private fun loadBirthdays(c: Context): JSONObject = JSONObject(NoteStore.get(c, "birthdays") ?: "{}")
private fun mmdd(d: LocalDate) = "%02d-%02d".format(d.monthValue, d.dayOfMonth)

@Composable
fun CalendarApp(onBack: () -> Unit) {
    val context = LocalContext.current
    val today = LocalDate.now()
    var month by remember { mutableStateOf(YearMonth.now()) }
    var selected by remember { mutableStateOf(today) }
    var version by remember { mutableIntStateOf(0) } // bumps after saving so the grid redraws

    val info = remember(selected, version) { loadDay(context, selected) }
    val birthdays = remember(version) { loadBirthdays(context) }
    var note by remember(selected, version) { mutableStateOf(info.note) }
    var sticker by remember(selected, version) { mutableStateOf(info.sticker) }
    var birthdayName by remember(selected, version) { mutableStateOf(birthdays.optString(mmdd(selected))) }

    AppScreen("달력", SiyeonColors.Peach, onBack) {
        Column(modifier = Modifier.fillMaxWidth().weight(1f).verticalScroll(rememberScrollState())) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "‹", fontSize = 34.sp, color = SiyeonColors.Purple,
                    modifier = Modifier.clip(CircleShape).clickable { month = month.minusMonths(1) }
                        .semantics { contentDescription = "지난달" }.padding(horizontal = 16.dp),
                )
                Text(
                    "${month.year}년 ${month.monthValue}월",
                    fontSize = 22.sp, fontWeight = FontWeight.Bold, color = SiyeonColors.Ink,
                    textAlign = TextAlign.Center, modifier = Modifier.weight(1f),
                )
                Text(
                    "›", fontSize = 34.sp, color = SiyeonColors.Purple,
                    modifier = Modifier.clip(CircleShape).clickable { month = month.plusMonths(1) }
                        .semantics { contentDescription = "다음 달" }.padding(horizontal = 16.dp),
                )
            }
            Row(modifier = Modifier.fillMaxWidth()) {
                listOf("일", "월", "화", "수", "목", "금", "토").forEachIndexed { i, d ->
                    Text(
                        d, fontSize = 15.sp, textAlign = TextAlign.Center,
                        color = when (i) { 0 -> Color(0xFFE0485A); 6 -> Color(0xFF3F6FE0); else -> SiyeonColors.Ink },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
            Spacer(Modifier.height(4.dp))
            val first = month.atDay(1)
            val lead = first.dayOfWeek.value % 7 // Sunday = 0
            val cells = (0 until lead).map<Int, LocalDate?> { null } + (1..month.lengthOfMonth()).map { month.atDay(it) }
            cells.chunked(7).forEach { week ->
                Row(modifier = Modifier.fillMaxWidth()) {
                    week.forEach { d ->
                        Box(modifier = Modifier.weight(1f).aspectRatio(0.9f).padding(2.dp)) {
                            if (d != null) {
                                val di = remember(d, version) { loadDay(context, d) }
                                val bday = birthdays.optString(mmdd(d)).isNotEmpty()
                                val isSel = d == selected
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(
                                            when {
                                                isSel -> SiyeonColors.Lavender
                                                d == today -> Color(0xFFFFF1B8)
                                                else -> Color.White.copy(alpha = 0.85f)
                                            },
                                        )
                                        .clickable { selected = d }
                                        .padding(vertical = 3.dp),
                                ) {
                                    Text(
                                        "${d.dayOfMonth}", fontSize = 16.sp, fontWeight = FontWeight.Bold,
                                        color = if (isSel) Color.White else SiyeonColors.Ink,
                                    )
                                    Text(
                                        when {
                                            bday -> "🎂"
                                            di.sticker != null -> di.sticker
                                            di.note.isNotBlank() -> "•"
                                            else -> " "
                                        },
                                        fontSize = 15.sp,
                                        color = if (isSel) Color.White else SiyeonColors.Purple,
                                    )
                                }
                            }
                        }
                    }
                    repeat(7 - week.size) { Spacer(Modifier.weight(1f)) }
                }
            }
            Spacer(Modifier.height(12.dp))
            Text(
                "${selected.monthValue}월 ${selected.dayOfMonth}일",
                fontSize = 19.sp, fontWeight = FontWeight.Bold, color = SiyeonColors.Ink,
            )
            Spacer(Modifier.height(6.dp))
            Text("스티커 붙이기", fontSize = 16.sp, color = SiyeonColors.SoftPurple)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                stickers.forEach { s ->
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(if (s == sticker) SiyeonColors.LavenderLight else Color.White)
                            .border(if (s == sticker) 3.dp else 0.dp, SiyeonColors.Lavender, CircleShape)
                            .clickable { sticker = if (sticker == s) null else s },
                        contentAlignment = Alignment.Center,
                    ) { Text(s, fontSize = 20.sp) }
                }
            }
            Spacer(Modifier.height(8.dp))
            BigTextBox(note, { note = it }, "이날의 일정 (예: 수영장 가는 날)")
            Spacer(Modifier.height(8.dp))
            BigTextBox(birthdayName, { birthdayName = it }, "생일·기념일 (예: 엄마 생일)")
            Spacer(Modifier.height(10.dp))
            BigButton("저장", SiyeonColors.Lavender, Modifier.fillMaxWidth(), textColor = Color.White) {
                saveDay(context, selected, DayInfo(note, sticker))
                val b = loadBirthdays(context)
                if (birthdayName.isBlank()) b.remove(mmdd(selected)) else b.put(mmdd(selected), birthdayName)
                NoteStore.put(context, "birthdays", b.toString())
                version++
                Toast.makeText(context, "달력에 적어 뒀어요!", Toast.LENGTH_SHORT).show()
            }
            Spacer(Modifier.height(14.dp))
        }
    }
}
