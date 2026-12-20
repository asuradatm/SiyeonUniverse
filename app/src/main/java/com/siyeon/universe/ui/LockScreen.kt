package com.siyeon.universe.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.siyeon.universe.AppSettings
import com.siyeon.universe.R
import kotlin.math.roundToInt

@Composable
fun LockScreen(onUnlock: () -> Unit) {
    val now by rememberNow()
    Box(modifier = Modifier.fillMaxSize()) {
        Wallpaper()
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            StatusBar(leftText = "시연유니버스")
            Spacer(Modifier.height(18.dp))
            Text(amPm(now), fontSize = 17.sp, color = SiyeonColors.SoftPurple, style = GlowText)
            Text(clock(now), fontSize = 80.sp, color = SiyeonColors.Purple, style = GlowText)
            Text(koreanDate(now), fontSize = 19.sp, color = SiyeonColors.Ink, style = GlowText)
            Spacer(Modifier.height(14.dp))
            TotoBubble("${AppSettings.calling()}, 메리 크리스마스! 오늘도 같이 놀자")
            Image(
                painter = painterResource(R.drawable.sleigh),
                contentDescription = "빨간 코 순록이 끄는 썰매에 산타 할아버지와 토토가 타고 있어요",
                modifier = Modifier
                    .padding(top = 6.dp)
                    .fillMaxWidth(0.92f)
                    .aspectRatio(1380f / 772f),
            )
            Spacer(Modifier.weight(1f))
            UnlockSlider(onUnlock)
            Spacer(Modifier.height(22.dp))
        }
    }
}

@Composable
fun TotoBubble(message: String) {
    Row(
        modifier = Modifier
            .padding(horizontal = 26.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(Color.White.copy(alpha = 0.9f))
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(SiyeonColors.LavenderLight),
            contentAlignment = Alignment.Center,
        ) {
            TotoImage(Modifier.height(36.dp), pose = "wave")
        }
        Column {
            Text("토토", fontSize = 13.sp, color = SiyeonColors.SoftPurple)
            Text(message, fontSize = 16.sp, color = SiyeonColors.Ink)
        }
    }
}

@Composable
fun UnlockSlider(onUnlock: () -> Unit) {
    val density = LocalDensity.current
    val trackWidth = 300.dp
    val knobSize = 52.dp
    val inner = 6.dp
    val maxPx = with(density) { (trackWidth - knobSize - inner * 2).toPx() }
    var offset by remember { mutableFloatStateOf(0f) }

    Box(
        modifier = Modifier
            .width(trackWidth)
            .height(64.dp)
            .clip(RoundedCornerShape(32.dp))
            .background(Color.White.copy(alpha = 0.85f))
            .border(2.dp, Color(0xFFD9CCF7), RoundedCornerShape(32.dp))
            .padding(inner)
            .semantics {
                contentDescription = "밀어서 열기"
                onClick(label = "열기") { onUnlock(); true }
            },
    ) {
        Text(
            "밀어서 열기",
            fontSize = 20.sp,
            color = SiyeonColors.Purple,
            modifier = Modifier.align(Alignment.Center).padding(start = 40.dp),
        )
        Box(
            modifier = Modifier
                .offset { IntOffset(offset.roundToInt(), 0) }
                .size(knobSize)
                .clip(CircleShape)
                .background(SiyeonColors.Lavender)
                .draggable(
                    orientation = Orientation.Horizontal,
                    state = rememberDraggableState { delta ->
                        offset = (offset + delta).coerceIn(0f, maxPx)
                    },
                    onDragStopped = {
                        if (offset > maxPx * 0.6f) onUnlock()
                        offset = 0f
                    },
                ),
            contentAlignment = Alignment.Center,
        ) {
            Text("→", fontSize = 26.sp, color = Color.White)
        }
    }
}
