package com.siyeon.universe.apps

import android.content.Context
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.siyeon.universe.R
import com.siyeon.universe.Sfx
import com.siyeon.universe.Speaker
import com.siyeon.universe.rememberSpeaker
import com.siyeon.universe.ui.AppScreen
import com.siyeon.universe.ui.BigButton
import com.siyeon.universe.ui.SiyeonColors
import com.siyeon.universe.ui.TotoImage
import kotlinx.coroutines.delay

const val MAX_LEVEL = 30

/** Which level each game has reached, saved on the phone. */
object LevelStore {
    private fun prefs(c: Context) = c.getSharedPreferences("levels", Context.MODE_PRIVATE)
    fun unlocked(c: Context, game: String): Int = prefs(c).getInt(game, 1)
    fun clear(c: Context, game: String, level: Int) {
        if (level >= unlocked(c, game)) {
            prefs(c).edit().putInt(game, (level + 1).coerceAtMost(MAX_LEVEL)).apply()
        }
        if (level == MAX_LEVEL) prefs(c).edit().putBoolean("${game}_done", true).apply()
    }
    fun allDone(c: Context, game: String) = prefs(c).getBoolean("${game}_done", false)
}

private data class GameInfo(val id: String, val title: String, val sub: String, val color: Color)

private val games = listOf(
    GameInfo("memory", "짝 맞추기", "같은 그림 두 장을 찾아요", SiyeonColors.Pink),
    GameInfo("mole", "두더지 잡기", "튀어나오는 두더지를 콕!", SiyeonColors.Mint),
    GameInfo("block", "블록 맞추기", "줄을 꽉 채우면 사라져요", SiyeonColors.Blue),
    GameInfo("maze", "미로 찾기", "토토를 물고기에게 데려다줘요", SiyeonColors.Peach),
)

@Composable
fun GameApp(onBack: () -> Unit) {
    val context = LocalContext.current
    var gameId by remember { mutableStateOf<String?>(null) }
    var level by remember { mutableIntStateOf(0) } // 0 = choosing a level
    var refresh by remember { mutableIntStateOf(0) }

    val info = games.firstOrNull { it.id == gameId }
    if (info == null) {
        AppScreen("게임", SiyeonColors.Pink, onBack) {
            Spacer(Modifier.height(6.dp))
            TotoImage(Modifier.height(100.dp), pose = "wave")
            Spacer(Modifier.height(10.dp))
            games.forEach { g ->
                val reached = remember(refresh) { LevelStore.unlocked(context, g.id) }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(Color.White)
                        .clickable { gameId = g.id; level = 0 }
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(g.title, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = SiyeonColors.Ink)
                        Text(g.sub, fontSize = 15.sp, color = SiyeonColors.SoftPurple)
                    }
                    Text("${reached}단계", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = SiyeonColors.Lavender)
                }
            }
        }
        return
    }

    if (level == 0) {
        LevelSelect(info.title, info.color, LevelStore.unlocked(context, info.id), LevelStore.allDone(context, info.id),
            onPick = { level = it }, onBack = { gameId = null; refresh++ })
        return
    }

    val clear = { LevelStore.clear(context, info.id, level) }
    val next = { level = (level + 1).coerceAtMost(MAX_LEVEL) }
    val toLevels = { level = 0 }
    key(info.id, level) {
        when (info.id) {
            "memory" -> MemoryGame(level, clear, next, toLevels)
            "mole" -> MoleGame(level, clear, next, toLevels)
            "block" -> BlockGame(level, clear, next, toLevels)
            else -> MazeGame(level, clear, next, toLevels)
        }
    }
}

@Composable
private fun LevelSelect(title: String, color: Color, unlocked: Int, allDone: Boolean, onPick: (Int) -> Unit, onBack: () -> Unit) {
    AppScreen(title, color, onBack) {
        Text(
            if (allDone) "30단계를 모두 깼어요! 최고!" else "단계를 골라요",
            fontSize = 20.sp, fontWeight = FontWeight.Bold, color = SiyeonColors.Ink,
        )
        Spacer(Modifier.height(10.dp))
        LazyVerticalGrid(
            columns = GridCells.Fixed(5),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth().weight(1f),
        ) {
            items((1..MAX_LEVEL).toList()) { n ->
                val open = n <= unlocked
                val done = n < unlocked || (allDone && n == MAX_LEVEL)
                Column(
                    modifier = Modifier
                        .aspectRatio(1f)
                        .clip(CircleShape)
                        .background(
                            when {
                                done -> SiyeonColors.Lavender
                                open -> Color.White
                                else -> Color.White.copy(alpha = 0.45f)
                            },
                        )
                        .clickable(enabled = open) { onPick(n) }
                        .semantics { contentDescription = if (open) "${n}단계" else "${n}단계 잠김" },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Text(
                        if (open) "$n" else "🔒",
                        fontSize = if (open) 22.sp else 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (done) Color.White else SiyeonColors.Ink,
                    )
                    if (done) Text("⭐", fontSize = 11.sp)
                }
            }
        }
        Spacer(Modifier.height(12.dp))
    }
}

/** Fanfare, a little bell, and 토토 says 야옹. */
suspend fun cheer(speaker: Speaker) {
    Sfx.play("win")
    delay(650)
    Sfx.play("bell")
    delay(250)
    speaker.say("야옹! 잘했어!", pitch = 1.7f, rate = 1.05f)
}

/** Shown when a level is won: 토토 cheers, then the next level or the level list. */
@Composable
fun LevelClear(level: Int, onNext: () -> Unit, onLevels: () -> Unit, modifier: Modifier = Modifier) {
    val speaker = rememberSpeaker()
    LaunchedEffect(Unit) { cheer(speaker) }
    Column(modifier = modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        TotoImage(Modifier.height(150.dp), pose = "wave")
        Text(
            if (level >= MAX_LEVEL) "마지막 단계까지 다 깼어요!\n정말 대단해요!" else "${level}단계 성공!",
            fontSize = 26.sp, fontWeight = FontWeight.Bold, color = SiyeonColors.Purple, textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(14.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            BigButton("단계 고르기", Color.White, Modifier.weight(1f), onClick = onLevels)
            if (level < MAX_LEVEL) {
                BigButton("다음 단계 ▶", SiyeonColors.Lavender, Modifier.weight(1f), textColor = Color.White, onClick = onNext)
            }
        }
    }
}

/* ======================= 짝 맞추기 ======================= */

private data class Card(val id: Int, val face: Int, val color: Color)

private val faces = listOf(
    R.drawable.ic_app_alarm to SiyeonColors.Blue,
    R.drawable.ic_app_camera to SiyeonColors.Pink,
    R.drawable.ic_app_piano to SiyeonColors.LavenderLight,
    R.drawable.ic_app_draw to SiyeonColors.Yellow,
    R.drawable.ic_app_calendar to SiyeonColors.Peach,
    R.drawable.ic_app_game to SiyeonColors.Mint,
    R.drawable.ic_app_ytmusic to SiyeonColors.Blue,
    R.drawable.ic_app_diary to SiyeonColors.Pink,
    R.drawable.ic_app_farm to SiyeonColors.Mint,
    R.drawable.ic_app_flash to SiyeonColors.Yellow,
    R.drawable.ic_app_wallpaper_app to SiyeonColors.LavenderLight,
    R.drawable.ic_app_album to SiyeonColors.Peach,
)

private fun pairsFor(level: Int) = when {
    level <= 5 -> 3
    level <= 10 -> 4
    level <= 15 -> 6
    level <= 20 -> 8
    level <= 25 -> 10
    else -> 12
}

private fun columnsFor(pairs: Int) = if (pairs == 3) 3 else 4

@Composable
fun MemoryGame(level: Int, onClear: () -> Unit, onNext: () -> Unit, onLevels: () -> Unit) {
    val pairs = pairsFor(level)
    val deck = remember {
        val chosen = faces.shuffled().take(pairs)
        (chosen + chosen).shuffled().mapIndexed { i, (face, color) -> Card(i, face, color) }
    }
    val open = remember { mutableStateListOf<Int>() }
    val matched = remember { mutableStateListOf<Int>() }
    var tries by remember { mutableIntStateOf(0) }

    LaunchedEffect(open.toList()) {
        if (open.size == 2) {
            val a = deck[open[0]]
            val b = deck[open[1]]
            tries++
            if (a.face == b.face) {
                Sfx.play("match")
                matched.addAll(open)
                open.clear()
            } else {
                delay(if (level > 20) 650 else 850)
                open.clear()
            }
        }
    }
    val won = matched.size == deck.size
    LaunchedEffect(won) { if (won) onClear() }

    AppScreen("짝 맞추기 ${level}단계", SiyeonColors.Pink, onLevels) {
        if (won) {
            Spacer(Modifier.height(30.dp))
            LevelClear(level, onNext, onLevels)
        } else {
            Text("같은 그림 두 장을 찾아요 · 뒤집은 횟수 $tries", fontSize = 17.sp, color = SiyeonColors.Ink)
            Spacer(Modifier.height(10.dp))
            val cols = columnsFor(pairs)
            Column(modifier = Modifier.fillMaxWidth().weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                deck.chunked(cols).forEach { row ->
                    Row(modifier = Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        row.forEach { card ->
                            val faceUp = card.id in open || card.id in matched
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(if (faceUp) card.color else SiyeonColors.Lavender)
                                    .clickable(enabled = !faceUp && open.size < 2) {
                                        Sfx.play("flip")
                                        open.add(card.id)
                                    },
                                contentAlignment = Alignment.Center,
                            ) {
                                if (faceUp) {
                                    Image(painterResource(card.face), null, Modifier.fillMaxSize(0.62f))
                                } else {
                                    Text("?", fontSize = 28.sp, color = Color.White, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}
