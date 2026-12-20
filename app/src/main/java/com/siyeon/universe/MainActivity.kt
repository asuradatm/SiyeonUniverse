package com.siyeon.universe

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.siyeon.universe.alarm.AlarmScheduler
import com.siyeon.universe.apps.AbcApp
import com.siyeon.universe.apps.AlarmApp
import com.siyeon.universe.apps.FarmApp
import com.siyeon.universe.apps.MimicApp
import com.siyeon.universe.apps.PlantApp
import com.siyeon.universe.apps.AlbumApp
import com.siyeon.universe.apps.CalendarApp
import com.siyeon.universe.apps.CameraApp
import com.siyeon.universe.apps.DiaryApp
import com.siyeon.universe.apps.DrawApp
import com.siyeon.universe.apps.MemoApp
import com.siyeon.universe.apps.PianoApp
import com.siyeon.universe.apps.PinScreen
import com.siyeon.universe.apps.RecorderApp
import com.siyeon.universe.apps.SettingsApp
import com.siyeon.universe.apps.WallpaperApp
import com.siyeon.universe.apps.CalculatorApp
import com.siyeon.universe.apps.ComingSoonApp
import com.siyeon.universe.apps.FlashApp
import com.siyeon.universe.apps.GameApp
import com.siyeon.universe.apps.StopwatchApp
import com.siyeon.universe.apps.TimerApp
import com.siyeon.universe.ui.FitToScreen
import com.siyeon.universe.ui.HomeScreen
import com.siyeon.universe.ui.LockScreen
import com.siyeon.universe.ui.PhoneFrame
import com.siyeon.universe.ui.SiyeonTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        hideRealPhoneBars()
        AppSettings.load(this)
        Thread { Sfx.warmUp() }.start()
        AlarmScheduler.scheduleAll(this)

        setContent {
            SiyeonTheme {
                val context = LocalContext.current
                val scope = rememberCoroutineScope()
                // "lock", "home", or the name of an app opened inside 시연유니버스
                var screen by rememberSaveable { mutableStateOf("lock") }
                val pager = rememberPagerState(pageCount = { 2 })

                fun goHome() {
                    screen = "home"
                    scope.launch { pager.scrollToPage(0) }
                }

                BackHandler(enabled = screen != "lock" && !(screen == "home" && pager.currentPage == 0)) {
                    if (screen == "pin") {
                        screen = "lock"
                        return@BackHandler
                    }
                    if (screen == "home") {
                        scope.launch { pager.animateScrollToPage(0) }
                    } else {
                        screen = "home"
                    }
                }

                FitToScreen {
                PhoneFrame(onHomeButton = { if (screen != "lock" && screen != "pin") goHome() }) {
                    when {
                        screen == "lock" -> LockScreen(onUnlock = {
                            if (AppSettings.pin == null) Sfx.play("unlock")
                            screen = if (AppSettings.pin != null) "pin" else "home"
                        })
                        screen == "pin" -> PinScreen(title = "비밀번호를 눌러요", onCancel = { screen = "lock" }) { code ->
                            val ok = code == AppSettings.pin
                            if (ok) Sfx.play("unlock")
                            if (ok) screen = "home"
                            ok
                        }
                        screen == "home" -> HomeScreen(pager) { app ->
                            when (val action = app.action) {
                                is AppAction.Inside -> { screen = action.screen }
                                is AppAction.Installed -> { openInstalledApp(context, action.packageName) }
                                AppAction.Dialer -> { openDialer(context) }
                                AppAction.Messages -> { openMessages(context) }
                            }
                        }
                        screen == "alarm" -> AlarmApp(onBack = { screen = "home" })
                        screen == "stopwatch" -> StopwatchApp(onBack = { screen = "home" })
                        screen == "timer" -> TimerApp(onBack = { screen = "home" })
                        screen == "calc" -> CalculatorApp(onBack = { screen = "home" })
                        screen == "flash" -> FlashApp(onBack = { screen = "home" })
                        screen == "game" -> GameApp(onBack = { screen = "home" })
                        screen == "album" -> AlbumApp(onBack = { screen = "home" })
                        screen == "wallpaper" -> WallpaperApp(onBack = { screen = "home" })
                        screen == "piano" -> PianoApp(onBack = { screen = "home" })
                        screen == "draw" -> DrawApp(onBack = { screen = "home" })
                        screen == "memo" -> MemoApp(onBack = { screen = "home" })
                        screen == "diary" -> DiaryApp(onBack = { screen = "home" })
                        screen == "calendar" -> CalendarApp(onBack = { screen = "home" })
                        screen == "record" -> RecorderApp(onBack = { screen = "home" })
                        screen == "plant" -> PlantApp(onBack = { screen = "home" })
                        screen == "farm" -> FarmApp(onBack = { screen = "home" })
                        screen == "mimic" -> MimicApp(onBack = { screen = "home" })
                        screen == "abc" -> AbcApp(onBack = { screen = "home" })
                        screen == "camera" -> CameraApp(onBack = { screen = "home" })
                        screen == "settings" -> SettingsApp(
                            onBack = { screen = "home" },
                            openWallpaper = { screen = "wallpaper" },
                        )
                        screen.startsWith("soon:") ->
                            ComingSoonApp(screen.removePrefix("soon:"), onBack = { screen = "home" })
                        else -> {
                            LaunchedEffect(screen) { screen = "home" }
                        }
                    }
                }
                }
            }
        }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) hideRealPhoneBars()
    }

    /** Hides the real phone's status and navigation bars so the inner phone fills the screen. */
    private fun hideRealPhoneBars() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        WindowInsetsControllerCompat(window, window.decorView).apply {
            hide(WindowInsetsCompat.Type.systemBars())
            systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }
    }
}
