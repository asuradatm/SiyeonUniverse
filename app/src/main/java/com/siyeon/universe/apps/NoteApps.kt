package com.siyeon.universe.apps

import android.content.Context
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.siyeon.universe.ui.AppScreen
import com.siyeon.universe.ui.BigButton
import com.siyeon.universe.ui.SiyeonColors
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Small helper: one JSON text per key, kept on the phone only. */
object NoteStore {
    private fun prefs(c: Context) = c.getSharedPreferences("notes", Context.MODE_PRIVATE)
    fun get(c: Context, key: String): String? = prefs(c).getString(key, null)
    fun put(c: Context, key: String, value: String?) = prefs(c).edit().putString(key, value).apply()
}

@Composable
fun BigTextBox(value: String, onChange: (String) -> Unit, hint: String, modifier: Modifier = Modifier) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        placeholder = { Text(hint, fontSize = 19.sp) },
        textStyle = TextStyle(fontSize = 21.sp, color = SiyeonColors.Ink, lineHeight = 32.sp),
        shape = RoundedCornerShape(20.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White,
            focusedBorderColor = SiyeonColors.Lavender,
            unfocusedBorderColor = Color(0xFFD9CCF7),
        ),
        modifier = modifier.fillMaxWidth(),
    )
}

/* ---------------- 메모 ---------------- */

private data class Memo(val id: Long, val text: String)

private fun loadMemos(c: Context): List<Memo> {
    val arr = JSONArray(NoteStore.get(c, "memos") ?: "[]")
    return (0 until arr.length()).map { arr.getJSONObject(it) }.map { Memo(it.getLong("id"), it.getString("text")) }
}

private fun saveMemos(c: Context, list: List<Memo>) {
    val arr = JSONArray()
    list.forEach { arr.put(JSONObject().put("id", it.id).put("text", it.text)) }
    NoteStore.put(c, "memos", arr.toString())
}

@Composable
fun MemoApp(onBack: () -> Unit) {
    val context = LocalContext.current
    var memos by remember { mutableStateOf(loadMemos(context)) }
    var editing by remember { mutableStateOf<Memo?>(null) }
    var text by remember { mutableStateOf("") }

    val e = editing
    if (e != null) {
        AppScreen("메모", SiyeonColors.Yellow, onBack = { editing = null }) {
            BigTextBox(text, { text = it }, "무엇을 적어 둘까요?", Modifier.weight(1f))
            Spacer(Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                BigButton("지우기", Color.White, Modifier.weight(1f)) {
                    memos = memos.filter { it.id != e.id }
                    saveMemos(context, memos)
                    editing = null
                }
                BigButton("저장", SiyeonColors.Lavender, Modifier.weight(1f), textColor = Color.White) {
                    if (text.isNotBlank()) {
                        memos = listOf(Memo(e.id, text)) + memos.filter { it.id != e.id }
                        saveMemos(context, memos)
                    }
                    editing = null
                }
            }
            Spacer(Modifier.height(14.dp))
        }
        return
    }

    AppScreen("메모", SiyeonColors.Yellow, onBack) {
        if (memos.isEmpty()) {
            Spacer(Modifier.height(30.dp))
            Text("아직 메모가 없어요.", fontSize = 20.sp, color = SiyeonColors.Ink)
        }
        LazyColumn(modifier = Modifier.fillMaxWidth().weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(memos, key = { it.id }) { m ->
                Text(
                    m.text,
                    fontSize = 19.sp,
                    color = SiyeonColors.Ink,
                    maxLines = 3,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color.White)
                        .clickable { text = m.text; editing = m }
                        .padding(16.dp),
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        BigButton("+ 새 메모", SiyeonColors.Lavender, Modifier.fillMaxWidth(), textColor = Color.White) {
            text = ""
            editing = Memo(System.currentTimeMillis(), "")
        }
        Spacer(Modifier.height(14.dp))
    }
}

/* ---------------- 일기장 ---------------- */

private val weathers = listOf("☀️" to "맑음", "⛅" to "구름", "🌧️" to "비", "❄️" to "눈")
private val moods = listOf("😊" to "좋아요", "😆" to "신나요", "😢" to "슬퍼요", "😠" to "화나요", "😴" to "졸려요")

@Composable
private fun ChoiceRow(choices: List<Pair<String, String>>, selected: String?, onPick: (String) -> Unit) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
        choices.forEach { (icon, name) ->
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { onPick(icon) }
                    .semantics { contentDescription = name }
                    .padding(4.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(50.dp)
                        .clip(CircleShape)
                        .background(if (icon == selected) SiyeonColors.LavenderLight else Color.White)
                        .border(if (icon == selected) 3.dp else 0.dp, SiyeonColors.Lavender, CircleShape),
                    contentAlignment = Alignment.Center,
                ) { Text(icon, fontSize = 26.sp) }
                Text(name, fontSize = 13.sp, color = SiyeonColors.Ink)
            }
        }
    }
}

@Composable
fun DiaryApp(onBack: () -> Unit) {
    val context = LocalContext.current
    var day by remember { mutableStateOf(LocalDate.now()) }
    val saved = remember(day) { NoteStore.get(context, "diary_$day")?.let { JSONObject(it) } }
    var weather by remember(day) { mutableStateOf(saved?.optString("weather")?.ifEmpty { null }) }
    var mood by remember(day) { mutableStateOf(saved?.optString("mood")?.ifEmpty { null }) }
    var text by remember(day) { mutableStateOf(saved?.optString("text") ?: "") }

    fun save() {
        if (weather == null && mood == null && text.isBlank()) {
            NoteStore.put(context, "diary_$day", null)
        } else {
            NoteStore.put(
                context,
                "diary_$day",
                JSONObject().put("weather", weather ?: "").put("mood", mood ?: "").put("text", text).toString(),
            )
        }
    }

    AppScreen("일기장", SiyeonColors.Pink, onBack) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                "‹",
                fontSize = 34.sp,
                color = SiyeonColors.Purple,
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable { save(); day = day.minusDays(1) }
                    .semantics { contentDescription = "어제" }
                    .padding(horizontal = 16.dp),
            )
            Text(
                day.format(DateTimeFormatter.ofPattern("M월 d일 EEEE", Locale.KOREAN)),
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold,
                color = SiyeonColors.Ink,
                modifier = Modifier.weight(1f),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            )
            Text(
                "›",
                fontSize = 34.sp,
                color = if (day < LocalDate.now()) SiyeonColors.Purple else Color.Transparent,
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable(enabled = day < LocalDate.now()) { save(); day = day.plusDays(1) }
                    .semantics { contentDescription = "다음 날" }
                    .padding(horizontal = 16.dp),
            )
        }
        Text("오늘 날씨는?", fontSize = 17.sp, color = SiyeonColors.SoftPurple)
        ChoiceRow(weathers, weather) { weather = it }
        Spacer(Modifier.height(4.dp))
        Text("오늘 기분은?", fontSize = 17.sp, color = SiyeonColors.SoftPurple)
        ChoiceRow(moods, mood) { mood = it }
        Spacer(Modifier.height(8.dp))
        BigTextBox(text, { text = it }, "오늘 있었던 일을 적어 봐요", Modifier.weight(1f))
        Spacer(Modifier.height(10.dp))
        BigButton("저장", SiyeonColors.Lavender, Modifier.fillMaxWidth(), textColor = Color.White) {
            save()
            android.widget.Toast.makeText(context, "일기를 저장했어요!", android.widget.Toast.LENGTH_SHORT).show()
        }
        Spacer(Modifier.height(14.dp))
    }
}
