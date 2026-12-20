package com.siyeon.universe.ui

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.siyeon.universe.AppItem
import com.siyeon.universe.Apps
import com.siyeon.universe.R

@Composable
fun HomeScreen(pagerState: PagerState, onOpen: (AppItem) -> Unit) {
    Box(modifier = Modifier.fillMaxSize()) {
        Wallpaper()
        Column(modifier = Modifier.fillMaxSize()) {
            StatusBar()
            HorizontalPager(state = pagerState, modifier = Modifier.weight(1f)) { page ->
                if (page == 0) HomePageOne(onOpen) else HomePageTwo(onOpen)
            }
            PageDots(current = pagerState.currentPage, count = 2)
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .padding(start = 12.dp, end = 12.dp, bottom = 12.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(30.dp))
                    .background(Color.White.copy(alpha = 0.78f))
                    .padding(vertical = 10.dp),
            ) {
                Apps.dock.forEach { AppIcon(it, Modifier.weight(1f), onOpen, tileSize = 66, labelSize = 13) }
            }
        }
    }
}

@Composable
private fun HomePageOne(onOpen: (AppItem) -> Unit) {
    Column(modifier = Modifier.fillMaxSize().padding(top = 8.dp)) {
        ClockWidget()
        Spacer(Modifier.height(16.dp))
        AppGrid(Apps.page1, onOpen)
    }
}

@Composable
private fun HomePageTwo(onOpen: (AppItem) -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(top = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        AppGrid(Apps.page2, onOpen)
    }
}

@Composable
private fun ClockWidget() {
    val now by rememberNow()
    Row(
        modifier = Modifier
            .padding(horizontal = 14.dp)
            .fillMaxWidth()
            .height(128.dp)
            .clip(RoundedCornerShape(28.dp))
            .background(Color.White.copy(alpha = 0.88f))
            .padding(start = 20.dp, end = 10.dp, top = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(amPm(now), fontSize = 15.sp, color = SiyeonColors.SoftPurple)
            Text(clock(now), fontSize = 46.sp, color = SiyeonColors.Purple)
            Text(koreanDate(now), fontSize = 16.sp, color = SiyeonColors.Ink)
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                "메리 크리스마스!",
                fontSize = 12.sp,
                color = Color(0xFFB0305A),
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFFFFE3EC))
                    .padding(horizontal = 8.dp, vertical = 3.dp),
            )
            TotoImage(Modifier.height(88.dp), hat = true)
        }
    }
}

@Composable
private fun AppGrid(apps: List<AppItem>, onOpen: (AppItem) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        apps.chunked(3).forEach { row ->
            Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp)) {
                row.forEach { AppIcon(it, Modifier.weight(1f), onOpen) }
                repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
fun AppIcon(
    item: AppItem,
    modifier: Modifier = Modifier,
    onOpen: (AppItem) -> Unit,
    tileSize: Int = 80,
    labelSize: Int = 16,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    // "통통 튀기": the tile squashes when pressed and springs back.
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.86f else 1f,
        animationSpec = spring(dampingRatio = 0.35f, stiffness = Spring.StiffnessMedium),
        label = "iconBounce",
    )
    Column(
        modifier = modifier.clickable(
            interactionSource = interaction,
            indication = null,
            onClick = { onOpen(item) },
        ),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .graphicsLayer { scaleX = scale; scaleY = scale }
                .size(tileSize.dp)
                .shadow(4.dp, RoundedCornerShape((tileSize / 3).dp))
                .background(item.tile, RoundedCornerShape((tileSize / 3).dp)),
            contentAlignment = Alignment.Center,
        ) {
            if (item.icon != null) {
                Image(painterResource(item.icon), contentDescription = null, modifier = Modifier.size((tileSize * 0.56f).dp))
            } else {
                Text(item.iconText ?: "", fontSize = (tileSize / 3).sp, color = SiyeonColors.Purple)
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(
            item.label,
            fontSize = labelSize.sp,
            fontWeight = FontWeight.Bold,
            color = SiyeonColors.Ink,
            style = GlowText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun PageDots(current: Int, count: Int) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        repeat(count) { i ->
            Box(
                modifier = Modifier
                    .padding(horizontal = 4.dp)
                    .height(8.dp)
                    .width(if (i == current) 22.dp else 8.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(if (i == current) SiyeonColors.Lavender else Color(0xFFCDBDF2)),
            )
        }
    }
}
