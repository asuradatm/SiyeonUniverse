package com.siyeon.universe

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.ui.graphics.Color
import com.siyeon.universe.ui.SiyeonColors

/** What happens when an icon is tapped. */
sealed class AppAction {
    /** Opens a screen inside 시연유니버스. */
    data class Inside(val screen: String) : AppAction()

    /** Opens an app installed on the real phone. */
    data class Installed(val packageName: String) : AppAction()

    object Dialer : AppAction()
    object Messages : AppAction()
}

data class AppItem(
    val label: String,
    val tile: Color,
    val icon: Int?,
    val action: AppAction,
    val iconText: String? = null,
)

object Apps {
    const val YOUTUBE = "com.google.android.youtube"
    const val YOUTUBE_MUSIC = "com.google.android.apps.youtube.music"

    val page1 = listOf(
        AppItem("알람", SiyeonColors.Blue, R.drawable.ic_app_alarm, AppAction.Inside("alarm")),
        AppItem("타이머", SiyeonColors.Pink, R.drawable.ic_app_timer, AppAction.Inside("timer")),
        AppItem("스톱워치", SiyeonColors.Yellow, R.drawable.ic_app_stopwatch, AppAction.Inside("stopwatch")),
        AppItem("앨범", SiyeonColors.Mint, R.drawable.ic_app_album, AppAction.Inside("album")),
        AppItem("배경화면", SiyeonColors.LavenderLight, R.drawable.ic_app_wallpaper_app, AppAction.Inside("wallpaper")),
        AppItem("피아노", SiyeonColors.LavenderLight, R.drawable.ic_app_piano, AppAction.Inside("piano")),
        AppItem("게임", SiyeonColors.Pink, R.drawable.ic_app_game, AppAction.Inside("game")),
        AppItem("일기장", SiyeonColors.Pink, R.drawable.ic_app_diary, AppAction.Inside("diary")),
        AppItem("계산기", SiyeonColors.Mint, R.drawable.ic_app_calc, AppAction.Inside("calc")),
    )

    val page2 = listOf(
        AppItem("달력", SiyeonColors.Peach, R.drawable.ic_app_calendar, AppAction.Inside("calendar")),
        AppItem("메모", SiyeonColors.Yellow, R.drawable.ic_app_memo, AppAction.Inside("memo")),
        AppItem("녹음", SiyeonColors.Blue, R.drawable.ic_app_record, AppAction.Inside("record")),
        AppItem("플래시", SiyeonColors.Yellow, R.drawable.ic_app_flash, AppAction.Inside("flash")),
        AppItem("문자", SiyeonColors.Peach, R.drawable.ic_app_sms, AppAction.Messages),
        AppItem("유튜브뮤직", SiyeonColors.Pink, R.drawable.ic_app_ytmusic, AppAction.Installed(YOUTUBE_MUSIC)),
        AppItem("식물 키우기", SiyeonColors.Mint, R.drawable.ic_app_plant, AppAction.Inside("plant")),
        AppItem("농장", SiyeonColors.Peach, R.drawable.ic_app_farm, AppAction.Inside("farm")),
        AppItem("따라쟁이 토토", SiyeonColors.LavenderLight, R.drawable.ic_app_mimic, AppAction.Inside("mimic")),
        AppItem("ABC 한글", SiyeonColors.Mint, null, AppAction.Inside("abc"), iconText = "가A"),
        AppItem("설정", SiyeonColors.LavenderLight, R.drawable.ic_app_settings, AppAction.Inside("settings")),
        AppItem("잠금", SiyeonColors.Yellow, R.drawable.ic_app_lock, AppAction.Inside("lock")),
    )

    val dock = listOf(
        AppItem("카메라", SiyeonColors.Pink, R.drawable.ic_app_camera, AppAction.Inside("soon:카메라")),
        AppItem("그리기", SiyeonColors.Yellow, R.drawable.ic_app_draw, AppAction.Inside("draw")),
        AppItem("전화", SiyeonColors.Mint, R.drawable.ic_app_phone, AppAction.Dialer),
        AppItem("유튜브", SiyeonColors.LavenderLight, R.drawable.ic_app_youtube, AppAction.Installed(YOUTUBE)),
    )
}

/** Opens a real app on the phone. When it is missing, opens its Play Store page instead. */
fun openInstalledApp(context: Context, packageName: String) {
    val launch = context.packageManager.getLaunchIntentForPackage(packageName)
    if (launch != null) {
        context.startActivity(launch)
        return
    }
    Toast.makeText(context, "이 폰에 앱이 없어요. 플레이스토어를 열게요.", Toast.LENGTH_SHORT).show()
    try {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=$packageName")))
    } catch (e: ActivityNotFoundException) {
        context.startActivity(
            Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/apps/details?id=$packageName")),
        )
    }
}

fun openDialer(context: Context) {
    try {
        context.startActivity(Intent(Intent.ACTION_DIAL))
    } catch (e: ActivityNotFoundException) {
        Toast.makeText(context, "전화 앱을 찾지 못했어요.", Toast.LENGTH_SHORT).show()
    }
}

fun openMessages(context: Context) {
    try {
        context.startActivity(Intent.makeMainSelectorActivity(Intent.ACTION_MAIN, Intent.CATEGORY_APP_MESSAGING))
    } catch (e: ActivityNotFoundException) {
        try {
            context.startActivity(Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:")))
        } catch (e2: ActivityNotFoundException) {
            Toast.makeText(context, "문자 앱을 찾지 못했어요.", Toast.LENGTH_SHORT).show()
        }
    }
}
