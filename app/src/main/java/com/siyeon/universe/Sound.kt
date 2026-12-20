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
