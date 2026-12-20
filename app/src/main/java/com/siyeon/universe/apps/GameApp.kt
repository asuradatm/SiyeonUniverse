package com.siyeon.universe.apps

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.siyeon.universe.R
import com.siyeon.universe.ui.AppScreen
import com.siyeon.universe.ui.BigButton
import com.siyeon.universe.ui.SiyeonColors
import com.siyeon.universe.ui.TotoImage
import kotlinx.coroutines.delay

@Composable
fun GameApp(onBack: () -> Unit) {
    var game by remember { mutableStateOf<String?>(null) }
    when (game) {
        "memory" -> MemoryGame(onBack = { game = null })
        else -> AppScreen("게임", SiyeonColors.Pink, onBack) {
            Spacer(Modifier.height(10.dp))
            TotoImage(Modifier.height(120.dp))
            Spacer(Modifier.height(16.dp))
            GameMenuItem("짝 맞추기", "같은 그림 두 장을 찾아요", true) { game = "memory" }
            GameMenuItem("두더지 잡기", "다음 버전에서 만나요", false) {}
            GameMenuItem("블록 맞추기", "다음 버전에서 만나요", false) {}
            GameMenuItem("미로 찾기", "다음 버전에서 만나요", false) {}
        }
    }
}

@Composable
private fun GameMenuItem(title: String, sub: String, ready: Boolean, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(if (ready) Color.White else Color.White.copy(alpha = 0.5f))
            .clickable(enabled = ready, onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 14.dp),
    ) {
        Text(title, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = SiyeonColors.Ink)
        Text(sub, fontSize = 15.sp, color = SiyeonColors.SoftPurple)
    }
}

private data class Card(val id: Int, val face: Int, val color: Color)

private val faces = listOf(
    R.drawable.ic_app_alarm to SiyeonColors.Blue,
    R.drawable.ic_app_plant to SiyeonColors.Mint,
    R.drawable.ic_app_flash to SiyeonColors.Yellow,
    R.drawable.ic_app_camera to SiyeonColors.Pink,
    R.drawable.ic_app_piano to SiyeonColors.LavenderLight,
    R.drawable.ic_app_farm to SiyeonColors.Peach,
    R.drawable.ic_app_draw to SiyeonColors.Yellow,
    R.drawable.ic_app_mimic to SiyeonColors.LavenderLight,
)

private fun newDeck(): List<Card> =
    (faces + faces).shuffled().mapIndexed { i, (face, color) -> Card(i, face, color) }

@Composable
private fun MemoryGame(onBack: () -> Unit) {
    var deck by remember { mutableStateOf(newDeck()) }
    val open = remember { mutableStateListOf<Int>() }
    val matched = remember { mutableStateListOf<Int>() }
    var tries by remember { mutableIntStateOf(0) }

    LaunchedEffect(open.toList()) {
        if (open.size == 2) {
            val a = deck[open[0]]
            val b = deck[open[1]]
            tries++
            if (a.face == b.face) {
                matched.addAll(open)
                open.clear()
            } else {
                delay(800)
                open.clear()
            }
        }
    }

    val won = matched.size == deck.size

    AppScreen("짝 맞추기", SiyeonColors.Pink, onBack) {
        Text(
            if (won) "다 찾았어요! 시연이 최고!" else "같은 그림 두 장을 찾아요",
            fontSize = 20.sp,
            color = SiyeonColors.Ink,
        )
        Text("뒤집은 횟수: $tries", fontSize = 15.sp, color = SiyeonColors.SoftPurple)
        Spacer(Modifier.height(10.dp))
        if (won) {
            Box(modifier = Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                TotoImage(Modifier.height(220.dp))
            }
        } else {
            Column(
                modifier = Modifier.fillMaxWidth().weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                deck.chunked(4).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        row.forEach { card ->
                            val index = card.id
                            val faceUp = index in open || index in matched
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(0.85f)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(if (faceUp) card.color else SiyeonColors.Lavender)
                                    .clickable(enabled = !faceUp && open.size < 2) { open.add(index) },
                                contentAlignment = Alignment.Center,
                            ) {
                                if (faceUp) {
                                    Image(painterResource(card.face), null, Modifier.fillMaxSize(0.55f))
                                } else {
                                    Text("?", fontSize = 28.sp, color = Color.White, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
        BigButton("새 게임", SiyeonColors.Lavender, textColor = Color.White, modifier = Modifier.fillMaxWidth()) {
            deck = newDeck()
            open.clear()
            matched.clear()
            tries = 0
        }
        Spacer(Modifier.height(16.dp))
    }
}
