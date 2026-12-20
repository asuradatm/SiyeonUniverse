package com.siyeon.universe.apps

import android.graphics.Bitmap
import android.widget.Toast
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.siyeon.universe.ui.AppScreen
import com.siyeon.universe.ui.BigButton
import com.siyeon.universe.ui.SiyeonColors

private enum class Pen(val label: String, val width: Float, val alpha: Float) {
    Pencil("연필", 6f, 1f),
    BallPen("볼펜", 9f, 1f),
    Crayon("색연필", 16f, 0.75f),
    Highlighter("형광펜", 32f, 0.35f),
    Glitter("반짝이펜", 14f, 1f),
    Eraser("지우개", 40f, 1f),
}

private class Line(val points: List<Offset>, val color: Color, val pen: Pen)

private val palette = listOf(
    "빨강" to Color(0xFFF0403C), "주황" to Color(0xFFFF9F45), "노랑" to Color(0xFFFFD23F),
    "초록" to Color(0xFF4CC38A), "하늘" to Color(0xFF4DB3F5), "파랑" to Color(0xFF3F6FE0),
    "보라" to Color(0xFF9B7BE0), "분홍" to Color(0xFFFF7FB0), "갈색" to Color(0xFF8A5E40),
    "검정" to Color(0xFF3B2F2F),
)

/** Sparkle positions for the glitter pen; the same for the screen and for the saved picture. */
private fun sparkles(points: List<Offset>): List<Pair<Offset, Boolean>> =
    points.filterIndexed { i, _ -> i % 3 == 0 }.mapIndexed { i, p ->
        val dx = ((i * 37) % 17 - 8).toFloat()
        val dy = ((i * 53) % 17 - 8).toFloat()
        Offset(p.x + dx * 1.6f, p.y + dy * 1.6f) to (i % 2 == 0)
    }

private fun DrawScope.drawPenLine(line: Line) {
    val color = if (line.pen == Pen.Eraser) Color.White else line.color.copy(alpha = line.pen.alpha)
    if (line.points.size == 1) {
        drawCircle(color, radius = line.pen.width / 2, center = line.points[0])
    } else {
        val path = Path().apply {
            moveTo(line.points[0].x, line.points[0].y)
            line.points.drop(1).forEach { lineTo(it.x, it.y) }
        }
        drawPath(path, color, style = Stroke(line.pen.width, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
    if (line.pen == Pen.Glitter) {
        sparkles(line.points).forEach { (p, gold) ->
            drawCircle(if (gold) Color(0xFFFFE27A) else Color.White, radius = 3.5f, center = p)
        }
    }
}

private fun renderToBitmap(lines: List<Line>, size: IntSize): Bitmap {
    val bmp = Bitmap.createBitmap(size.width.coerceAtLeast(1), size.height.coerceAtLeast(1), Bitmap.Config.ARGB_8888)
    val canvas = android.graphics.Canvas(bmp)
    canvas.drawColor(android.graphics.Color.WHITE)
    val paint = android.graphics.Paint().apply {
        isAntiAlias = true
        strokeCap = android.graphics.Paint.Cap.ROUND
        strokeJoin = android.graphics.Paint.Join.ROUND
    }
    lines.forEach { line ->
        val color = if (line.pen == Pen.Eraser) Color.White else line.color.copy(alpha = line.pen.alpha)
        paint.color = color.toArgb()
        if (line.points.size == 1) {
            paint.style = android.graphics.Paint.Style.FILL
            canvas.drawCircle(line.points[0].x, line.points[0].y, line.pen.width / 2, paint)
        } else {
            paint.style = android.graphics.Paint.Style.STROKE
            paint.strokeWidth = line.pen.width
            val path = android.graphics.Path()
            path.moveTo(line.points[0].x, line.points[0].y)
            line.points.drop(1).forEach { path.lineTo(it.x, it.y) }
            canvas.drawPath(path, paint)
        }
        if (line.pen == Pen.Glitter) {
            paint.style = android.graphics.Paint.Style.FILL
            sparkles(line.points).forEach { (p, gold) ->
                paint.color = (if (gold) Color(0xFFFFE27A) else Color.White).toArgb()
                canvas.drawCircle(p.x, p.y, 3.5f, paint)
            }
        }
    }
    return bmp
}

@Composable
fun DrawApp(onBack: () -> Unit) {
    val context = LocalContext.current
    val lines = remember { mutableStateListOf<Line>() }
    val current = remember { mutableStateListOf<Offset>() }
    var pen by remember { mutableStateOf(Pen.Crayon) }
    var color by remember { mutableStateOf(palette[0].second) }
    var canvasSize by remember { mutableStateOf(IntSize(1, 1)) }

    AppScreen("그리기", SiyeonColors.Yellow, onBack) {
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Pen.values().forEach { p ->
                val selected = p == pen
                Text(
                    p.label,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (selected) Color.White else SiyeonColors.Ink,
                    modifier = Modifier
                        .clip(RoundedCornerShape(18.dp))
                        .background(if (selected) SiyeonColors.Lavender else Color.White)
                        .clickable { pen = p }
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            palette.forEach { (name, c) ->
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(c)
                        .border(if (c == color) 4.dp else 2.dp, if (c == color) SiyeonColors.Ink else Color.White, CircleShape)
                        .clickable {
                            color = c
                            if (pen == Pen.Eraser) pen = Pen.Crayon
                        }
                        .semantics { contentDescription = name },
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(20.dp))
                .background(Color.White)
                .onSizeChanged { canvasSize = it }
                .pointerInput(pen, color) {
                    detectTapGestures { p -> lines.add(Line(listOf(p), color, pen)) }
                }
                .pointerInput(pen, color) {
                    detectDragGestures(
                        onDragStart = { p -> current.clear(); current.add(p) },
                        onDrag = { change, _ -> current.add(change.position) },
                        onDragEnd = {
                            lines.add(Line(current.toList(), color, pen))
                            current.clear()
                        },
                        onDragCancel = { current.clear() },
                    )
                },
        ) {
            lines.forEach { drawPenLine(it) }
            if (current.isNotEmpty()) drawPenLine(Line(current.toList(), color, pen))
        }
        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BigButton("되돌리기", Color.White, Modifier.weight(1f)) { if (lines.isNotEmpty()) lines.removeAt(lines.size - 1) }
            BigButton("다 지우기", Color.White, Modifier.weight(1f)) { lines.clear() }
            BigButton("저장", SiyeonColors.Lavender, Modifier.weight(1f), textColor = Color.White) {
                if (lines.isEmpty()) {
                    Toast.makeText(context, "먼저 그림을 그려 봐요!", Toast.LENGTH_SHORT).show()
                } else {
                    AlbumStore.save(context, renderToBitmap(lines.toList(), canvasSize), "draw")
                    Toast.makeText(context, "앨범에 저장했어요!", Toast.LENGTH_SHORT).show()
                }
            }
        }
        Spacer(Modifier.height(12.dp))
    }
}
