package com.siyeon.universe.apps

import androidx.compose.animation.fadeIn
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.mutableLongStateOf
import kotlin.math.roundToInt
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
import com.siyeon.universe.Sfx
import com.siyeon.universe.rememberSpeaker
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
private val ouch = listOf("아포~", "하지마~", "아야!")

@Composable
fun MoleGame(level: Int, onClear: () -> Unit, onNext: () -> Unit, onLevels: () -> Unit) {
    val target = moleTarget(level)
    val speaker = rememberSpeaker()
    var score by remember { mutableIntStateOf(0) }
    var timeLeft by remember { mutableIntStateOf(30) }
    var running by remember { mutableStateOf(false) }
    var finished by remember { mutableStateOf(false) }
    var up by remember { mutableIntStateOf(-1) }
    var totoUp by remember { mutableStateOf(false) }
    var hitThisRound by remember { mutableStateOf(false) }
    var bonked by remember { mutableIntStateOf(-1) }
    var lastVoice by remember { mutableLongStateOf(0L) }

    fun voice(text: String, pitch: Float) {
        lastVoice = System.currentTimeMillis()
        speaker.say(text, pitch = pitch, rate = 1.1f)
    }

    LaunchedEffect(running) {
        if (running) {
            val start = System.currentTimeMillis()
            while (running) {
                // the last mole got away: tease a little (not every time, so it isn't noisy)
                if (up >= 0 && !totoUp && !hitThisRound && System.currentTimeMillis() - lastVoice > 1800) {
                    voice("메~롱", 1.6f)
                }
                val left = 30 - ((System.currentTimeMillis() - start) / 1000).toInt()
                timeLeft = left.coerceAtLeast(0)
                if (left <= 0) {
                    running = false
                    finished = true
                    up = -1
                    if (score < target) Sfx.play("wrong")
                } else {
                    var next = Random.nextInt(9)
                    if (next == up) next = (next + 1) % 9
                    totoUp = Random.nextInt(100) < 15
                    hitThisRound = false
                    up = next
                    if (totoUp) {
                        Sfx.play("bell")
                        voice("야옹", 1.8f)
                    } else {
                        Sfx.play("pop")
                    }
                    delay(moleInterval(level))
                }
            }
        }
    }

    val won = finished && score >= target

    AppScreen("두더지 잡기 ${level}단계", SiyeonColors.Mint, onLevels) {
        if (won) {
            Spacer(Modifier.height(30.dp))
            LevelClear(level, onNext, onLevels)
            LaunchedEffect(Unit) { onClear() }
        } else {
            Text("30초 안에 ${target}마리! 토토는 때리면 안 돼요", fontSize = 17.sp, color = SiyeonColors.Ink)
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
                                            if (totoUp) {
                                                voice("야옹! 나는 토토야~", 1.7f)
                                            } else {
                                                score++
                                                Sfx.play("place")
                                                voice(ouch.random(), 1.5f)
                                            }
                                            hitThisRound = true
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
                                    modifier = Modifier.padding(bottom = 12.dp),
                                ) {
                                    if (totoUp) {
                                        TotoImage(Modifier.height(78.dp))
                                    } else {
                                        Text("🐹", fontSize = 58.sp)
                                    }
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
                Text(
                    "아쉬워요! ${target - score}마리만 더 잡으면 돼요",
                    fontSize = 20.sp, color = Color(0xFFE0485A), fontWeight = FontWeight.Bold,
                )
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
private val Stone = Color(0xFFB8AFC8)

private fun randomPiece() = Piece(shapes.random(), blockColors.random())
/** Points to reach: level 1 = 300 (about 3 lines), +100 each level, level 30 = 3,200. */
private fun blockTarget(level: Int) = 200 + level * 100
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

private fun fits(board: List<Color?>, p: Piece, r: Int, c: Int): Boolean =
    p.cells.all { (dr, dc) ->
        val rr = r + dr
        val cc = c + dc
        rr in 0 until N && cc in 0 until N && board[rr * N + cc] == null
    }

private fun fitsAnywhere(board: List<Color?>, p: Piece): Boolean =
    (0 until N).any { r -> (0 until N).any { c -> fits(board, p, r, c) } }

/** Rows and columns that would be full once these cells are filled. */
private fun linesToClear(board: List<Color?>, extra: Set<Int>): Set<Int> {
    val filled = { i: Int -> board[i] != null || i in extra }
    val out = HashSet<Int>()
    for (r in 0 until N) if ((0 until N).all { c -> filled(r * N + c) }) (0 until N).forEach { c -> out.add(r * N + c) }
    for (c in 0 until N) if ((0 until N).all { r -> filled(r * N + c) }) (0 until N).forEach { r -> out.add(r * N + c) }
    return out
}

@Composable
fun BlockGame(level: Int, onClear: () -> Unit, onNext: () -> Unit, onLevels: () -> Unit) {
    val target = blockTarget(level)
    val density = LocalDensity.current
    val board = remember { mutableStateListOf<Color?>().apply { addAll(startBoard(level)) } }
    val tray = remember { mutableStateListOf<Piece?>(randomPiece(), randomPiece(), randomPiece()) }
    var score by remember { mutableIntStateOf(0) }
    var over by remember { mutableStateOf(false) }
    var lastBonus by remember { mutableIntStateOf(0) }

    LaunchedEffect(lastBonus) {
        if (lastBonus > 0) {
            delay(1200)
            lastBonus = 0
        }
    }

    // where things are on screen, for dragging
    var rootPos by remember { mutableStateOf(Offset.Zero) }
    var boardRect by remember { mutableStateOf(Rect.Zero) }
    val trayRects = remember { mutableStateListOf(Rect.Zero, Rect.Zero, Rect.Zero) }
    var dragIndex by remember { mutableIntStateOf(-1) }
    var finger by remember { mutableStateOf(Offset.Zero) }
    val lift = with(density) { 80.dp.toPx() }
    val boardPad = with(density) { 4.dp.toPx() }

    fun cellSize(): Float = (boardRect.width - boardPad * 2) / N

    /** The piece floats above the finger; this is the board cell under its top-left corner. */
    fun targetFor(p: Piece, at: Offset): Pair<Int, Int>? {
        val cell = cellSize()
        if (cell <= 0f) return null
        val left = at.x - p.cols * cell / 2
        val top = at.y - lift - p.rows * cell / 2
        val c = ((left - boardRect.left - boardPad) / cell).roundToInt()
        val r = ((top - boardRect.top - boardPad) / cell).roundToInt()
        return if (fits(board, p, r, c)) r to c else null
    }

    fun place(p: Piece, r: Int, c: Int, index: Int) {
        p.cells.forEach { (dr, dc) -> board[(r + dr) * N + (c + dc)] = p.color }
        score += p.cells.size
        tray[index] = null
        val clearing = linesToClear(board, emptySet())
        clearing.forEach { board[it] = null }
        val lines = (0 until N).count { rr -> (0 until N).all { cc -> (rr * N + cc) in clearing } } +
            (0 until N).count { cc -> (0 until N).all { rr -> (rr * N + cc) in clearing } }
        // a cleared line is worth 100; clearing several at once adds 50 for each extra line
        if (lines > 0) {
            score += lines * 100 + (lines - 1) * 50
            lastBonus = lines * 100 + (lines - 1) * 50
            Sfx.play("chime")
        } else {
            Sfx.play("place")
        }
        if (tray.all { it == null }) {
            tray[0] = randomPiece(); tray[1] = randomPiece(); tray[2] = randomPiece()
        }
        over = tray.filterNotNull().none { fitsAnywhere(board, it) }
        if (over && score < target) Sfx.play("wrong")
    }

    fun drop() {
        val i = dragIndex
        val p = tray.getOrNull(i)
        if (p != null) {
            val t = targetFor(p, finger)
            if (t != null) place(p, t.first, t.second, i) else Sfx.play("bump")
        }
        dragIndex = -1
    }

    fun restart() {
        val fresh = startBoard(level)
        for (i in 0 until N * N) board[i] = fresh[i]
        tray[0] = randomPiece(); tray[1] = randomPiece(); tray[2] = randomPiece()
        score = 0
        over = false
    }

    val dragged = tray.getOrNull(dragIndex)
    val ghostAt = if (dragged != null) targetFor(dragged, finger) else null
    val ghost: Set<Int> = if (dragged != null && ghostAt != null) {
        dragged.cells.map { (dr, dc) -> (ghostAt.first + dr) * N + ghostAt.second + dc }.toSet()
    } else emptySet()
    val willClear = if (ghost.isEmpty()) emptySet() else linesToClear(board, ghost)
    val won = score >= target

    Box(modifier = Modifier.fillMaxSize().onGloballyPositioned { rootPos = it.positionInRoot() }) {
        AppScreen("블록 맞추기 ${level}단계", SiyeonColors.Blue, onLevels) {
            if (won) {
                Spacer(Modifier.height(30.dp))
                LevelClear(level, onNext, onLevels)
                LaunchedEffect(Unit) { onClear() }
            } else {
                Text("점수 $score / $target", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = SiyeonColors.Purple)
                Text(
                    when {
                        lastBonus > 0 -> "펑! +${lastBonus}점"
                        over -> "더 놓을 곳이 없어요! 다시 해 봐요"
                        else -> "줄을 꽉 채워서 터트리면 100점!"
                    },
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
                        .onGloballyPositioned { boardRect = it.boundsInRoot() }
                        .padding(4.dp),
                ) {
                    (0 until N).forEach { r ->
                        Row(modifier = Modifier.weight(1f)) {
                            (0 until N).forEach { c ->
                                val i = r * N + c
                                val placed = board[i]
                                val color = when {
                                    dragged != null && i in willClear -> dragged.color
                                    placed != null -> placed
                                    dragged != null && i in ghost -> dragged.color.copy(alpha = 0.45f)
                                    else -> Color(0xFFEDE6FA)
                                }
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxSize()
                                        .padding(1.5.dp)
                                        .clip(RoundedCornerShape(5.dp))
                                        .background(color)
                                        .then(
                                            if (i in willClear) Modifier.border(2.dp, Color.White, RoundedCornerShape(5.dp))
                                            else Modifier,
                                        ),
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
                                .onGloballyPositioned { trayRects[i] = it.boundsInRoot() }
                                .pointerInput(i, p, over) {
                                    if (p != null && !over) {
                                        detectDragGestures(
                                            onDragStart = { start ->
                                                finger = trayRects[i].topLeft + start
                                                dragIndex = i
                                                Sfx.play("flip")
                                            },
                                            onDrag = { change, amount ->
                                                change.consume()
                                                finger += amount
                                            },
                                            onDragEnd = { drop() },
                                            onDragCancel = { dragIndex = -1 },
                                        )
                                    }
                                },
                            contentAlignment = Alignment.Center,
                        ) {
                            if (p != null && i != dragIndex) MiniPiece(p, 18.dp, 1f)
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                BigButton(
                    "다시 하기", if (over) SiyeonColors.Lavender else Color.White, Modifier.fillMaxWidth(),
                    textColor = if (over) Color.White else SiyeonColors.Ink,
                ) { restart() }
                Spacer(Modifier.height(14.dp))
            }
        }
        // the piece being dragged, faint, just above the finger
        if (dragged != null) {
            val cell = cellSize().coerceAtLeast(1f)
            val cellDp = with(density) { cell.toDp() }
            val x = finger.x - rootPos.x - dragged.cols * cell / 2
            val y = finger.y - rootPos.y - lift - dragged.rows * cell / 2
            Box(modifier = Modifier.offset { IntOffset(x.roundToInt(), y.roundToInt()) }) {
                MiniPiece(dragged, cellDp, 0.6f)
            }
        }
    }
}

@Composable
private fun MiniPiece(p: Piece, cell: androidx.compose.ui.unit.Dp, alpha: Float) {
    Column {
        (0 until p.rows).forEach { r ->
            Row {
                (0 until p.cols).forEach { c ->
                    Box(
                        modifier = Modifier
                            .size(cell)
                            .padding(1.5.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(if ((r to c) in p.cells) p.color.copy(alpha = alpha) else Color.Transparent),
                    )
                }
            }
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
    val speaker = rememberSpeaker()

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
        if (!blocked && nr in 0 until rows && nc in 0 until cols) {
            pos = nr * cols + nc
            Sfx.play("step")
        } else {
            Sfx.play("bump")
        }
    }

    LaunchedEffect(won) {
        if (won) {
            onClear()
            cheer(speaker)
        }
    }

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
