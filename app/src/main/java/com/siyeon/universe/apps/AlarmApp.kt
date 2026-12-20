package com.siyeon.universe.apps

import android.Manifest
import android.content.pm.PackageManager
import android.media.RingtoneManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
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
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.siyeon.universe.SoundPickerRow
import com.siyeon.universe.alarm.Alarm
import com.siyeon.universe.alarm.AlarmScheduler
import com.siyeon.universe.alarm.AlarmStore
import com.siyeon.universe.soundTitle
import com.siyeon.universe.ui.AppScreen
import com.siyeon.universe.ui.BigButton
import com.siyeon.universe.ui.SiyeonColors
import com.siyeon.universe.ui.TotoImage

private fun label(hour: Int, minute: Int): Pair<String, String> {
    val ampm = if (hour < 12) "오전" else "오후"
    val h = if (hour % 12 == 0) 12 else hour % 12
    return ampm to "%d:%02d".format(h, minute)
}

private const val NONE = -1
private const val NEW = 0

@Composable
fun AlarmApp(onBack: () -> Unit) {
    val context = LocalContext.current
    var alarms by remember { mutableStateOf(AlarmStore.load(context)) }
    // NONE = list, NEW = making a new alarm, any other number = changing that alarm
    var editingId by remember { mutableIntStateOf(NONE) }
    var hour by remember { mutableIntStateOf(7) }
    var minute by remember { mutableIntStateOf(30) }
    var sound by remember { mutableStateOf<String?>(null) }

    val askNotify = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
    LaunchedEffect(Unit) {
        AlarmScheduler.ensureChannel(context)
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            askNotify.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    fun update(list: List<Alarm>) {
        AlarmStore.save(context, list)
        alarms = AlarmStore.load(context)
    }

    AppScreen("알람", SiyeonColors.Blue, onBack) {
        if (editingId != NONE) {
            Spacer(Modifier.height(10.dp))
            Text("몇 시에 깨워줄까요?", fontSize = 22.sp, color = SiyeonColors.Ink)
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Stepper(
                    value = if (hour < 12) "오전" else "오후",
                    onUp = { hour = (hour + 12) % 24 },
                    onDown = { hour = (hour + 12) % 24 },
                    what = "오전 오후",
                )
                Stepper(
                    value = (if (hour % 12 == 0) 12 else hour % 12).toString(),
                    onUp = { hour = if (hour % 12 == 11) hour - 11 else hour + 1 },
                    onDown = { hour = if (hour % 12 == 0) hour + 11 else hour - 1 },
                    what = "시",
                )
                Text(":", fontSize = 40.sp, color = SiyeonColors.Purple)
                Stepper(
                    value = "%02d".format(minute),
                    onUp = { minute = (minute + 5) % 60 },
                    onDown = { minute = (minute + 55) % 60 },
                    what = "분",
                )
            }
            Spacer(Modifier.height(18.dp))
            SoundPickerRow(current = sound, type = RingtoneManager.TYPE_ALARM, defaultLabel = "기본 알람 소리") {
                sound = it
            }
            Spacer(Modifier.height(18.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                BigButton("취소", Color.White) { editingId = NONE }
                BigButton("저장", SiyeonColors.Lavender, textColor = Color.White) {
                    val alarm = if (editingId == NEW) {
                        Alarm((alarms.maxOfOrNull { it.id } ?: 0) + 1, hour, minute, true, sound)
                    } else {
                        Alarm(editingId, hour, minute, true, sound)
                    }
                    update(alarms.filter { it.id != alarm.id } + alarm)
                    AlarmScheduler.schedule(context, alarm)
                    editingId = NONE
                }
            }
        } else {
            if (alarms.isEmpty()) {
                Spacer(Modifier.height(30.dp))
                TotoImage(Modifier.height(150.dp), pose = "sleep")
                Spacer(Modifier.height(12.dp))
                Text("아직 알람이 없어요.\n아래 버튼으로 만들어 봐요!", fontSize = 20.sp, color = SiyeonColors.Ink)
            }
            LazyColumn(modifier = Modifier.fillMaxWidth().weight(1f)) {
                items(alarms, key = { it.id }) { a ->
                    val (ampm, time) = label(a.hour, a.minute)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp)
                            .clip(RoundedCornerShape(22.dp))
                            .background(Color.White.copy(alpha = if (a.enabled) 0.9f else 0.55f))
                            .clickable {
                                hour = a.hour
                                minute = a.minute
                                sound = a.sound
                                editingId = a.id
                            }
                            .padding(horizontal = 18.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(ampm, fontSize = 15.sp, color = SiyeonColors.SoftPurple)
                            Text(time, fontSize = 36.sp, fontWeight = FontWeight.Bold, color = SiyeonColors.Purple)
                            Text(
                                "♪ " + soundTitle(context, a.sound, "기본 알람 소리"),
                                fontSize = 14.sp,
                                color = SiyeonColors.SoftPurple,
                                maxLines = 1,
                            )
                        }
                        Text(
                            "지우기",
                            fontSize = 15.sp,
                            color = SiyeonColors.SoftPurple,
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    AlarmScheduler.cancel(context, a.id)
                                    update(alarms.filter { it.id != a.id })
                                }
                                .padding(10.dp),
                        )
                        Switch(
                            checked = a.enabled,
                            onCheckedChange = { on ->
                                val changed = a.copy(enabled = on)
                                update(alarms.map { if (it.id == a.id) changed else it })
                                AlarmScheduler.schedule(context, changed)
                            },
                            colors = SwitchDefaults.colors(checkedTrackColor = SiyeonColors.Lavender),
                        )
                    }
                }
            }
            BigButton("+ 알람 만들기", SiyeonColors.Lavender, textColor = Color.White, modifier = Modifier.fillMaxWidth()) {
                hour = 7
                minute = 30
                sound = null
                editingId = NEW
            }
            Spacer(Modifier.height(20.dp))
        }
    }
}

@Composable
private fun Stepper(value: String, onUp: () -> Unit, onDown: () -> Unit, what: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        RoundArrow("▲", "$what 올리기", onUp)
        Text(value, fontSize = 40.sp, fontWeight = FontWeight.Bold, color = SiyeonColors.Purple)
        RoundArrow("▼", "$what 내리기", onDown)
    }
}

@Composable
private fun RoundArrow(symbol: String, description: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(52.dp)
            .clip(CircleShape)
            .background(Color.White)
            .clickable(onClick = onClick)
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        Text(symbol, fontSize = 20.sp, color = SiyeonColors.Lavender)
    }
}
