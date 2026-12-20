package com.siyeon.universe.apps

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.siyeon.universe.R
import com.siyeon.universe.ui.AppScreen
import com.siyeon.universe.ui.BigButton
import com.siyeon.universe.ui.SiyeonColors
import com.siyeon.universe.ui.TotoImage
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.math.min
import kotlin.random.Random

/* ======================= 두더지 잡기 ======================= */

private fun moleTarget(level: Int) = 5 + level
private fun moleInterval(level: Int) = (1150L - (level - 1) * 23L).coerceAtLeast(480L)

@Composable
fun MoleGame(level: Int, onClear: () -> Unit, onNext: () -> Unit, onLevels: () -> Unit) {
    val target = moleTarget(level)
    var score by remember { mutableIntStateOf(0) }
    var timeLeft by remember { mutableIntStateOf(30) }
    var running by remember { mutableStateOf(false) }
    var finished by remember { mutableStateOf(false) }
    var up by remember { mutableIntStateOf(-1) }
    var bonked by remember { mutableIntStateOf(-1) }

    LaunchedEffect(running) {
        if (running) {
            val start = System.currentTimeMillis()
            while (running) {
                val left = 30 - ((System.currentTimeMillis() - start) / 1000).toInt()
                timeLeft = left.coerceAtLeast(0)
                if (left <= 0) {
                    running = false
                    finished = true
                    up = -1
                } else {
                    var next = Random.nextInt(9)
                    if (next == up) next = (next + 1) % 9
                    up = next
                    delay(moleInterval(level))
                }
            }
        }
    }

    val won = finished && score >= target
    LaunchedEffect(won) { if (won) onClear() }

    AppScreen("두더지 잡기 ${level}단계", SiyeonColors.Mint, onLevels) {
        if (won) {
            Spacer(Modifier.height(30.dp))
            LevelClear(level, onNext, onLevels)
        } else {
        Text("30초 안에 ${target}마리를 잡아요!", fontSize = 18.sp, color = SiyeonColors.Ink)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("잡은 수 $score / $target", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = SiyeonColors.Purple)
            Text("남은 시간 $timeLeft", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = SiyeonColors.Ink)
        }
        Spacer(Modifier.height(12.dp))
        Column(modifier = Modifier.fillMaxWidth().weight(1f), verticalArrangement = Arrangement.SpaceEvenly) {
            (0 until 3).forEach { r ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    (0 until 3).forEach { c ->
                        val i = r * 3 + c
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .clip(RoundedCornerShape(24.dp))
                                .clickable(enabled = running) {
                                    if (up == i) {
                                        score++
                                        bonked = i
                                        up = -1
                                    }
                                },
                            contentAlignment = Alignment.BottomCenter,
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(0.9f)
                                    .height(36.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF6B4A3A)),
                            )
                            androidx.compose.animation.AnimatedVisibility(
                                visible = up == i,
                                enter = slideInVertically { it / 2 } + fadeIn(),
                                exit = slideOutVertically { it / 2 } + fadeOut(),
                                modifier = Modifier.padding(bottom = 14.dp),
                            ) {
                                Text("🐹", fontSize = 58.sp)
                            }
                            if (bonked == i && up != i) {
                                Text(
                                    "뿅!",
                                    fontSize = 26.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFE0485A),
                                    modifier = Modifier.align(Alignment.TopCenter).padding(top = 8.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
        if (finished) {
            Text("아쉬워요! ${target - score}마리만 더 잡으면 돼요", fontSize = 20.sp, color = Color(0xFFE0485A), fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
        }
        if (!running) {
            BigButton(if (finished) "다시 하기" else "시작!", SiyeonColors.Lavender, Modifier.fillMaxWidth(), textColor = Color.White) {
                score = 0
                timeLeft = 30
                bonked = -1
                finished = false
                running = true
            }
        }
        Spacer(Modifier.height(16.dp))
        }
    }
}

/* ======================= 블록 맞추기 ======================= */

private const val N = 8

private class Piece(val cells: List<Pair<Int, Int>>, val color: Color) {
    val rows = cells.maxOf { it.first } + 1
    val cols = cells.maxOf { it.second } + 1
}

private val shapes: List<List<Pair<Int, Int>>> = listOf(
    listOf(0 to 0),
    listOf(0 to 0, 0 to 1),
    listOf(0 to 0, 1 to 0),
    listOf(0 to 0, 0 to 1, 0 to 2),
    listOf(0 to 0, 1 to 0, 2 to 0),
    listOf(0 to 0, 0 to 1, 1 to 0, 1 to 1),
    listOf(0 to 0, 1 to 0, 1 to 1),
    listOf(0 to 1, 1 to 0, 1 to 1),
    listOf(0 to 0, 0 to 1, 1 to 0),
    listOf(0 to 0, 0 to 1, 0 to 2, 1 to 1),
    listOf(0 to 0, 1 to 0, 2 to 0, 2 to 1),
    listOf(0 to 0, 0 to 1, 0 to 2, 0 to 3),
)

private val blockColors = listOf(
    Color(0xFFFF8FA3), Color(0xFFFFC46B), Color(0xFF7CD4A0), Color(0xFF7CC0F2), Color(0xFFB79BEA), Color(0xFFFFA07A),
)

private fun randomPiece() = Piece(shapes.random(), blockColors.random())

private fun fits(board: List<Color?>, p: Piece, r: Int, c: Int): Boolean =
    p.cells.all { (dr, dc) ->
        val rr = r + dr
        val cc = c + dc
        rr in 0 until N && cc in 0 until N && board[rr * N + cc] == null
    }

private fun fitsAnywhere(board: List<Color?>, p: Piece): Boolean =
    (0 until N).any { r -> (0 until N).any { c -> fits(board, p, r, c) } }

private val Stone = Color(0xFFB8AFC8)
private fun blockTarget(level: Int) = 20 + level * 6
private fun stonesFor(level: Int) = (level - 1) / 3

private fun startBoard(level: Int): List<Color?> {
    val cells = MutableList<Color?>(N * N) { null }
    val rnd = Random(level * 7919)
    var placed = 0
    while (placed < stonesFor(level)) {
        val i = rnd.nextInt(N * N)
        if (cells[i] == null) { cells[i] = Stone; placed++ }
    }
    return cells
}

@Composable
fun BlockGame(level: Int, onClear: () -> Unit, onNext: () -> Unit, onLevels: () -> Unit) {
    val target = blockTarget(level)
    val board = remember { mutableStateListOf<Color?>().apply { addAll(startBoard(level)) } }
    val tray = remember { mutableStateListOf<Piece?>(randomPiece(), randomPiece(), randomPiece()) }
    var selected by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    var over by remember { mutableStateOf(false) }

    fun place(r: Int, c: Int) {
        val p = tray.getOrNull(selected) ?: return
        if (!fits(board, p, r, c)) return
        p.cells.forEach { (dr, dc) -> board[(r + dr) * N + (c + dc)] = p.color }
        score += p.cells.size
        tray[selected] = null
        val fullRows = (0 until N).filter { rr -> (0 until N).all { cc -> board[rr * N + cc] != null } }
        val fullCols = (0 until N).filter { cc -> (0 until N).all { rr -> board[rr * N + cc] != null } }
        fullRows.forEach { rr -> (0 until N).forEach { cc -> board[rr * N + cc] = null } }
        fullCols.forEach { cc -> (0 until N).forEach { rr -> board[rr * N + cc] = null } }
        score += (fullRows.size + fullCols.size) * 10
        if (tray.all { it == null }) {
            tray[0] = randomPiece(); tray[1] = randomPiece(); tray[2] = randomPiece()
        }
        selected = tray.indexOfFirst { it != null }.coerceAtLeast(0)
        over = tray.filterNotNull().none { fitsAnywhere(board, it) }
    }

    fun restart() {
        val fresh = startBoard(level)
        for (i in 0 until N * N) board[i] = fresh[i]
        tray[0] = randomPiece(); tray[1] = randomPiece(); tray[2] = randomPiece()
        selected = 0
        score = 0
        over = false
    }

    val won = score >= target
    LaunchedEffect(won) { if (won) onClear() }

    AppScreen("블록 맞추기 ${level}단계", SiyeonColors.Blue, onLevels) {
        if (won) {
            Spacer(Modifier.height(30.dp))
            LevelClear(level, onNext, onLevels)
        } else {
        Text("점수 $score / $target", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = SiyeonColors.Purple)
        Text(
            if (over) "더 놓을 곳이 없어요! 다시 해 봐요" else "조각을 고르고, 놓을 칸을 눌러요",
            fontSize = 17.sp,
            color = SiyeonColors.Ink,
        )
        Spacer(Modifier.height(8.dp))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(RoundedCornerShape(16.dp))
                .background(Color.White.copy(alpha = 0.8f))
                .padding(4.dp),
        ) {
            (0 until N).forEach { r ->
                Row(modifier = Modifier.weight(1f)) {
                    (0 until N).forEach { c ->
                        val color = board[r * N + c]
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxSize()
                                .padding(1.5.dp)
                                .clip(RoundedCornerShape(5.dp))
                                .background(color ?: Color(0xFFEDE6FA))
                                .clickable(enabled = !over) { place(r, c) },
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        Row(modifier = Modifier.fillMaxWidth().weight(1f), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            tray.forEachIndexed { i, p ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color.White.copy(alpha = if (p == null) 0.3f else 0.9f))
                        .border(if (i == selected && p != null) 4.dp else 0.dp, SiyeonColors.Lavender, RoundedCornerShape(18.dp))
                        .clickable(enabled = p != null) { selected = i },
                    contentAlignment = Alignment.Center,
                ) {
                    if (p != null) {
                        Column {
                            (0 until p.rows).forEach { r ->
                                Row {
                                    (0 until p.cols).forEach { c ->
                                        Box(
                                            modifier = Modifier
                                                .size(18.dp)
                                                .padding(1.dp)
                                                .clip(RoundedCornerShape(3.dp))
                                                .background(if ((r to c) in p.cells) p.color else Color.Transparent),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        BigButton("다시 하기", if (over) SiyeonColors.Lavender else Color.White, Modifier.fillMaxWidth(),
            textColor = if (over) Color.White else SiyeonColors.Ink) { restart() }
        Spacer(Modifier.height(14.dp))
        }
    }
}

/* ======================= 미로 찾기 ======================= */

private const val WALL_N = 1
private const val WALL_E = 2
private const val WALL_S = 4
private const val WALL_W = 8

/** Makes a maze by wandering and backing up; every cell starts with all four walls. */
private fun makeMaze(rows: Int, cols: Int, rnd: Random): IntArray {
    val walls = IntArray(rows * cols) { WALL_N or WALL_E or WALL_S or WALL_W }
    val seen = BooleanArray(rows * cols)
    val stack = ArrayDeque<Int>()
    stack.addLast(0)
    seen[0] = true
    while (stack.isNotEmpty()) {
        val cur = stack.last()
        val r = cur / cols
        val c = cur % cols
        val options = mutableListOf<Triple<Int, Int, Int>>() // next cell, wall here, wall there
        if (r > 0 && !seen[cur - cols]) options.add(Triple(cur - cols, WALL_N, WALL_S))
        if (c < cols - 1 && !seen[cur + 1]) options.add(Triple(cur + 1, WALL_E, WALL_W))
        if (r < rows - 1 && !seen[cur + cols]) options.add(Triple(cur + cols, WALL_S, WALL_N))
        if (c > 0 && !seen[cur - 1]) options.add(Triple(cur - 1, WALL_W, WALL_E))
        if (options.isEmpty()) {
            stack.removeLast()
        } else {
            val (next, here, there) = options.random(rnd)
            walls[cur] = walls[cur] and here.inv()
            walls[next] = walls[next] and there.inv()
            seen[next] = true
            stack.addLast(next)
        }
    }
    return walls
}

@Composable
fun MazeGame(level: Int, onClear: () -> Unit, onNext: () -> Unit, onLevels: () -> Unit) {
    val rows = (5 + level / 3).coerceAtMost(14)
    val cols = (4 + level / 4).coerceAtMost(11)
    val big = level
    val walls = remember { makeMaze(rows, cols, Random(level * 104729)) }
    var pos by remember { mutableIntStateOf(0) }
    val goal = rows * cols - 1
    val won = pos == goal
    val toto: ImageBitmap = ImageBitmap.imageResource(R.drawable.toto)

    fun move(dr: Int, dc: Int) {
        if (won) return
        val r = pos / cols
        val c = pos % cols
        val blocked = when {
            dr == -1 -> walls[pos] and WALL_N != 0
            dr == 1 -> walls[pos] and WALL_S != 0
            dc == 1 -> walls[pos] and WALL_E != 0
            else -> walls[pos] and WALL_W != 0
        }
        val nr = r + dr
        val nc = c + dc
        if (!blocked && nr in 0 until rows && nc in 0 until cols) pos = nr * cols + nc
    }

    LaunchedEffect(won) { if (won) onClear() }

    AppScreen("미로 찾기 ${level}단계", SiyeonColors.Peach, onLevels) {
        Text(
            if (won) "도착! 토토가 물고기를 찾았어요!" else "토토를 물고기에게 데려다줘요",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = SiyeonColors.Ink,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(6.dp))
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(16.dp))
                .background(Color.White)
                .pointerInput(walls, big) {
                    var dx = 0f
                    var dy = 0f
                    detectDragGestures(
                        onDragStart = { dx = 0f; dy = 0f },
                        onDrag = { change, amount ->
                            change.consume()
                            dx += amount.x
                            dy += amount.y
                            val step = 60f
                            if (abs(dx) > step || abs(dy) > step) {
                                if (abs(dx) > abs(dy)) move(0, if (dx > 0) 1 else -1) else move(if (dy > 0) 1 else -1, 0)
                                dx = 0f
                                dy = 0f
                            }
                        },
                    )
                }
                .semantics { contentDescription = "미로" },
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val cell = min(size.width / cols, size.height / rows)
                val ox = (size.width - cell * cols) / 2
                val oy = (size.height - cell * rows) / 2
                val line = Color(0xFF6B5BA8)
                val sw = (cell * 0.09f).coerceAtLeast(4f)
                for (i in 0 until rows * cols) {
                    val x = ox + (i % cols) * cell
                    val y = oy + (i / cols) * cell
                    val w = walls[i]
                    if (w and WALL_N != 0) drawLine(line, Offset(x, y), Offset(x + cell, y), sw, StrokeCap.Round)
                    if (w and WALL_S != 0) drawLine(line, Offset(x, y + cell), Offset(x + cell, y + cell), sw, StrokeCap.Round)
                    if (w and WALL_W != 0) drawLine(line, Offset(x, y), Offset(x, y + cell), sw, StrokeCap.Round)
                    if (w and WALL_E != 0) drawLine(line, Offset(x + cell, y), Offset(x + cell, y + cell), sw, StrokeCap.Round)
                }
                // fish at the goal
                val gx = ox + (goal % cols) * cell + cell / 2
                val gy = oy + (goal / cols) * cell + cell / 2
                drawOval(Color(0xFFFF9F45), Offset(gx - cell * 0.28f, gy - cell * 0.16f), Size(cell * 0.46f, cell * 0.32f))
                drawCircle(Color(0xFFFF9F45), cell * 0.12f, Offset(gx + cell * 0.24f, gy))
                drawCircle(Color(0xFF3B2F2F), cell * 0.04f, Offset(gx - cell * 0.14f, gy - cell * 0.03f))
                // 토토
                val px = ox + (pos % cols) * cell
                val py = oy + (pos / cols) * cell
                val inset = cell * 0.1f
                val h = cell - inset * 2
                val w = h * toto.width / toto.height
                drawImage(
                    toto,
                    dstOffset = IntOffset((px + (cell - w) / 2).toInt(), (py + inset).toInt()),
                    dstSize = IntSize(w.toInt(), h.toInt()),
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        if (won) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                BigButton("단계 고르기", Color.White, Modifier.weight(1f), onClick = onLevels)
                if (level < MAX_LEVEL) {
                    BigButton("다음 단계 ▶", SiyeonColors.Lavender, Modifier.weight(1f), textColor = Color.White, onClick = onNext)
                }
            }
        } else {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                ArrowKey("▲", "위로") { move(-1, 0) }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(60.dp, Alignment.CenterHorizontally)) {
                ArrowKey("◀", "왼쪽으로") { move(0, -1) }
                ArrowKey("▶", "오른쪽으로") { move(0, 1) }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                ArrowKey("▼", "아래로") { move(1, 0) }
            }
        }
        Spacer(Modifier.height(10.dp))
    }
}

@Composable
private fun ArrowKey(symbol: String, description: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(58.dp)
            .clip(CircleShape)
            .background(SiyeonColors.Lavender)
            .clickable(onClick = onClick)
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        Text(symbol, fontSize = 24.sp, color = Color.White)
    }
}
