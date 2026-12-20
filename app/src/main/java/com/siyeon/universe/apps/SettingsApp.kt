package com.siyeon.universe.apps

import android.media.RingtoneManager
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.siyeon.universe.AppSettings
import com.siyeon.universe.SoundPickerRow
import com.siyeon.universe.ui.AppScreen
import com.siyeon.universe.ui.BigButton
import com.siyeon.universe.ui.SiyeonColors
import com.siyeon.universe.ui.TotoImage
import com.siyeon.universe.ui.Wallpaper

@Composable
private fun Section(title: String, content: @Composable () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(Color.White.copy(alpha = 0.85f))
            .padding(16.dp),
    ) {
        Text(title, fontSize = 19.sp, fontWeight = FontWeight.Bold, color = SiyeonColors.Ink)
        Spacer(Modifier.height(8.dp))
        content()
    }
}

@Composable
fun SettingsApp(onBack: () -> Unit, openWallpaper: () -> Unit) {
    val context = LocalContext.current
    var name by remember { mutableStateOf(AppSettings.childName) }
    var settingPin by remember { mutableStateOf(false) }

    if (settingPin) {
        PinScreen(
            title = "새 비밀번호 4자리",
            onCancel = { settingPin = false },
        ) { pin ->
            AppSettings.pin = pin
            AppSettings.save(context)
            settingPin = false
            Toast.makeText(context, "비밀번호를 정했어요: $pin", Toast.LENGTH_LONG).show()
            true
        }
        return
    }

    AppScreen("설정", SiyeonColors.LavenderLight, onBack) {
        Column(modifier = Modifier.fillMaxWidth().weight(1f).verticalScroll(rememberScrollState())) {
            Section("내 이름") {
                BigTextBox(name, { name = it.take(8) }, "이름")
                Spacer(Modifier.height(8.dp))
                BigButton("이름 저장", SiyeonColors.Lavender, Modifier.fillMaxWidth(), textColor = Color.White) {
                    AppSettings.childName = name.trim().ifEmpty { "시연" }
                    AppSettings.save(context)
                    Toast.makeText(context, "토토가 '${AppSettings.calling()}'라고 불러줄게요!", Toast.LENGTH_SHORT).show()
                }
            }
            Section("배경화면") {
                BigButton("배경화면 바꾸기 ›", Color.White, Modifier.fillMaxWidth(), onClick = openWallpaper)
            }
            Section("타이머 소리") {
                SoundPickerRow(AppSettings.timerSound, RingtoneManager.TYPE_RINGTONE, "기본 벨소리") {
                    AppSettings.timerSound = it
                    AppSettings.save(context)
                }
            }
            Section("잠금화면 비밀번호") {
                Text(
                    if (AppSettings.pin == null) "지금은 밀기만 하면 열려요" else "열 때 비밀번호 4자리를 물어봐요",
                    fontSize = 16.sp,
                    color = SiyeonColors.SoftPurple,
                )
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    BigButton(
                        if (AppSettings.pin == null) "비밀번호 켜기" else "바꾸기",
                        SiyeonColors.Lavender,
                        Modifier.weight(1f),
                        textColor = Color.White,
                    ) { settingPin = true }
                    if (AppSettings.pin != null) {
                        BigButton("끄기", Color.White, Modifier.weight(1f)) {
                            AppSettings.pin = null
                            AppSettings.save(context)
                        }
                    }
                }
            }
            Section("앱 정보") {
                Text("시연유니버스 크리스마스 에디션 1.3", fontSize = 16.sp, color = SiyeonColors.Ink)
                Text("사진·그림·녹음·일기는 이 폰 안에만 저장돼요.", fontSize = 14.sp, color = SiyeonColors.SoftPurple)
            }
            Spacer(Modifier.height(14.dp))
        }
    }
}

/**
 * Big number pad for 4 digits. onDone returns true when the code is accepted;
 * false shakes it off and lets the child try again.
 */
@Composable
fun PinScreen(title: String, onCancel: (() -> Unit)?, onDone: (String) -> Boolean) {
    var entered by remember { mutableStateOf("") }
    var wrong by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        Wallpaper()
        Column(
            modifier = Modifier.fillMaxSize().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.height(20.dp))
            TotoImage(Modifier.height(110.dp), pose = "sleep")
            Text(
                if (wrong) "다시 눌러 볼까요?" else title,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = if (wrong) Color(0xFFE0485A) else SiyeonColors.Ink,
            )
            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                repeat(4) { i ->
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(if (i < entered.length) SiyeonColors.Lavender else Color.White)
                            .border(2.dp, SiyeonColors.Lavender, CircleShape),
                    )
                }
            }
            Spacer(Modifier.weight(1f))
            val keys = listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", if (onCancel != null) "취소" else "", "0", "⌫")
            keys.chunked(3).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(18.dp), modifier = Modifier.padding(vertical = 7.dp)) {
                    row.forEach { k ->
                        Box(
                            modifier = Modifier
                                .size(76.dp)
                                .clip(CircleShape)
                                .background(if (k.isEmpty()) Color.Transparent else Color.White.copy(alpha = 0.92f))
                                .clickable(enabled = k.isNotEmpty()) {
                                    when (k) {
                                        "⌫" -> { entered = entered.dropLast(1) }
                                        "취소" -> { onCancel?.invoke() }
                                        else -> if (entered.length < 4) {
                                            wrong = false
                                            entered += k
                                            if (entered.length == 4) {
                                                if (!onDone(entered)) {
                                                    wrong = true
                                                    entered = ""
                                                }
                                            }
                                        }
                                    }
                                }
                                .semantics { contentDescription = if (k == "⌫") "하나 지우기" else k },
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                k,
                                fontSize = if (k.length > 1) 18.sp else 30.sp,
                                fontWeight = FontWeight.Bold,
                                color = SiyeonColors.Purple,
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}
