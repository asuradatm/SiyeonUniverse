package com.siyeon.universe.alarm

import android.app.NotificationManager
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.os.Build
import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.siyeon.universe.ui.BigButton
import com.siyeon.universe.ui.GlowText
import com.siyeon.universe.ui.SiyeonColors
import com.siyeon.universe.ui.SiyeonTheme
import com.siyeon.universe.ui.TotoImage
import com.siyeon.universe.ui.Wallpaper
import com.siyeon.universe.ui.clock
import com.siyeon.universe.ui.rememberNow

/** The wake-up screen: shows over the lock screen, plays the alarm sound and bounces 토토. */
class AlarmRingActivity : ComponentActivity() {
    private var player: MediaPlayer? = null
    private var vibrator: Vibrator? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON,
            )
        }
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        val id = intent.getIntExtra(AlarmScheduler.EXTRA_ID, 0)
        getSystemService(NotificationManager::class.java).cancel(id)
        startSound()

        setContent {
            SiyeonTheme {
                val now by rememberNow()
                val transition = rememberInfiniteTransition(label = "wake")
                val hop by transition.animateFloat(
                    initialValue = 0f,
                    targetValue = -30f,
                    animationSpec = infiniteRepeatable(tween(300), RepeatMode.Reverse),
                    label = "hop",
                )
                Box(modifier = Modifier.fillMaxSize()) {
                    Wallpaper()
                    Column(
                        modifier = Modifier.fillMaxSize().padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Spacer(Modifier.height(60.dp))
                        Text(clock(now), fontSize = 80.sp, color = SiyeonColors.Purple, style = GlowText)
                        Text(
                            "시연아, 일어날 시간이야!",
                            fontSize = 28.sp,
                            color = SiyeonColors.Ink,
                            textAlign = TextAlign.Center,
                            style = GlowText,
                        )
                        Spacer(Modifier.weight(1f))
                        TotoImage(Modifier.height(240.dp).offset(y = hop.dp))
                        Spacer(Modifier.weight(1f))
                        BigButton(
                            "일어났어!",
                            SiyeonColors.Lavender,
                            textColor = Color.White,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            stopSound()
                            finish()
                        }
                        Spacer(Modifier.height(30.dp))
                    }
                }
            }
        }
    }

    private fun startSound() {
        val uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
            ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
            ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
        try {
            player = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ALARM)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build(),
                )
                setDataSource(this@AlarmRingActivity, uri)
                isLooping = true
                prepare()
                start()
            }
        } catch (e: Exception) {
            player = null
        }
        vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            getSystemService(VibratorManager::class.java)?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            getSystemService(Vibrator::class.java)
        }
        vibrator?.vibrate(VibrationEffect.createWaveform(longArrayOf(0, 600, 500), 0))
    }

    private fun stopSound() {
        player?.let {
            try { it.stop() } catch (_: Exception) {}
            it.release()
        }
        player = null
        vibrator?.cancel()
    }

    override fun onDestroy() {
        stopSound()
        super.onDestroy()
    }
}
