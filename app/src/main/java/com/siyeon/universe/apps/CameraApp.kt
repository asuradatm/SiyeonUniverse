package com.siyeon.universe.apps

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Matrix
import android.graphics.Paint
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.siyeon.universe.AppSettings
import com.siyeon.universe.Sfx
import com.siyeon.universe.ui.AppScreen
import com.siyeon.universe.ui.BigButton
import com.siyeon.universe.ui.SiyeonColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate
import kotlin.math.roundToInt

/* ---------------- looks: color filters and frames ---------------- */

private val filterNames = listOf("원본", "뽀샤샤", "핑크빛", "흑백", "반짝이")

private fun filterMatrix(i: Int): FloatArray = when (i) {
    1 -> floatArrayOf(1.05f, 0f, 0f, 0f, 28f, 0f, 1.05f, 0f, 0f, 28f, 0f, 0f, 1.05f, 0f, 32f, 0f, 0f, 0f, 1f, 0f)
    2 -> floatArrayOf(1.08f, 0f, 0f, 0f, 30f, 0f, 0.95f, 0f, 0f, 6f, 0f, 0f, 1.0f, 0f, 24f, 0f, 0f, 0f, 1f, 0f)
    3 -> floatArrayOf(
        0.299f, 0.587f, 0.114f, 0f, 0f, 0.299f, 0.587f, 0.114f, 0f, 0f,
        0.299f, 0.587f, 0.114f, 0f, 0f, 0f, 0f, 0f, 1f, 0f,
    )
    4 -> floatArrayOf(1.12f, 0f, 0f, 0f, 14f, 0f, 1.12f, 0f, 0f, 14f, 0f, 0f, 1.12f, 0f, 18f, 0f, 0f, 0f, 1f, 0f)
    else -> floatArrayOf(1f, 0f, 0f, 0f, 0f, 0f, 1f, 0f, 0f, 0f, 0f, 0f, 1f, 0f, 0f, 0f, 0f, 0f, 1f, 0f)
}

private val frameNames = listOf("없음", "딸기", "크리스마스", "폴라로이드", "고양이 귀", "곰돌이 귀")

private fun emojiPaint(size: Float) = Paint(Paint.ANTI_ALIAS_FLAG).apply {
    textSize = size
    textAlign = Paint.Align.CENTER
}

/** Draws the frame (and sparkles) on top of the photo. Used for the screen and the saved picture alike. */
private fun drawDecor(c: android.graphics.Canvas, w: Float, h: Float, frame: Int, sparkle: Boolean) {
    val fill = Paint(Paint.ANTI_ALIAS_FLAG)
    val line = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        color = 0xFF2F2A28.toInt()
        strokeWidth = w * 0.012f
        strokeJoin = Paint.Join.ROUND
    }
    if (sparkle) {
        val p = emojiPaint(w * 0.06f)
        listOf(0.12f to 0.18f, 0.85f to 0.12f, 0.75f to 0.42f, 0.2f to 0.7f, 0.9f to 0.8f, 0.5f to 0.9f).forEach { (x, y) ->
            c.drawText("✨", x * w, y * h, p)
        }
    }
    when (frame) {
        1 -> { // 딸기
            val b = w * 0.06f
            fill.color = 0xFFFFD6E7.toInt()
            c.drawRect(0f, 0f, w, b, fill); c.drawRect(0f, h - b, w, h, fill)
            c.drawRect(0f, 0f, b, h, fill); c.drawRect(w - b, 0f, w, h, fill)
            val p = emojiPaint(b * 1.3f)
            var x = b
            while (x < w) { c.drawText("🍓", x, b * 0.95f, p); c.drawText("🍓", x, h - b * 0.1f, p); x += b * 2.2f }
            var y = b * 3
            while (y < h - b) { c.drawText("🍓", b / 2, y, p); c.drawText("🍓", w - b / 2, y, p); y += b * 2.2f }
        }
        2 -> { // 크리스마스
            val b = w * 0.07f
            fill.color = 0xFFE25A55.toInt()
            c.drawRect(0f, 0f, w, b, fill); c.drawRect(0f, h - b, w, h, fill)
            c.drawRect(0f, 0f, b, h, fill); c.drawRect(w - b, 0f, w, h, fill)
            fill.color = 0xFF58A877.toInt()
            val g = b * 0.35f
            c.drawRect(b - g, b - g, w - b + g, b, fill); c.drawRect(b - g, h - b, w - b + g, h - b + g, fill)
            c.drawRect(b - g, b, b, h - b, fill); c.drawRect(w - b, b, w - b + g, h - b, fill)
            val p = emojiPaint(b * 1.5f)
            c.drawText("🎄", b * 1.4f, b * 1.6f, p); c.drawText("🎄", w - b * 1.4f, b * 1.6f, p)
            c.drawText("⭐", w / 2, b * 1.1f, p); c.drawText("🎁", b * 1.4f, h - b * 0.5f, p)
            c.drawText("🎅", w - b * 1.4f, h - b * 0.5f, p)
            val s = emojiPaint(b * 0.8f)
            listOf(0.3f, 0.7f).forEach { c.drawText("❄️", it * w, b * 0.8f, s) }
        }
        3 -> { // 폴라로이드
            val side = w * 0.05f
            val bottom = h * 0.17f
            fill.color = 0xFFFFFDF8.toInt()
            c.drawRect(0f, 0f, w, side, fill); c.drawRect(0f, h - bottom, w, h, fill)
            c.drawRect(0f, 0f, side, h, fill); c.drawRect(w - side, 0f, w, h, fill)
            val text = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFF5B4B8A.toInt()
                textSize = bottom * 0.32f
                textAlign = Paint.Align.CENTER
                isFakeBoldText = true
            }
            c.drawText("${AppSettings.childName}의 사진 · ${LocalDate.now().monthValue}월 ${LocalDate.now().dayOfMonth}일", w / 2, h - bottom * 0.4f, text)
        }
        4 -> { // 고양이 귀
            val e = w * 0.2f
            listOf(w * 0.18f, w * 0.82f).forEachIndexed { i, cx ->
                val dir = if (i == 0) -1 else 1
                val path = android.graphics.Path().apply {
                    moveTo(cx - e * 0.55f, e * 0.75f)
                    lineTo(cx + dir * e * 0.1f, -e * 0.05f + e * 0.08f)
                    lineTo(cx + e * 0.55f, e * 0.75f)
                    close()
                }
                fill.color = 0xFFFFFDF8.toInt(); c.drawPath(path, fill); c.drawPath(path, line)
                val inner = android.graphics.Path().apply {
                    moveTo(cx - e * 0.3f, e * 0.62f)
                    lineTo(cx + dir * e * 0.07f, e * 0.2f)
                    lineTo(cx + e * 0.3f, e * 0.62f)
                    close()
                }
                fill.color = 0xFFF7C6CF.toInt(); c.drawPath(inner, fill)
            }
            val p = emojiPaint(w * 0.07f)
            c.drawText("🐾", w * 0.1f, h * 0.95f, p); c.drawText("🐾", w * 0.9f, h * 0.95f, p)
        }
        5 -> { // 곰돌이 귀
            val r = w * 0.11f
            listOf(w * 0.16f, w * 0.84f).forEach { cx ->
                fill.color = 0xFFB5825A.toInt(); c.drawCircle(cx, r * 0.9f, r, fill); c.drawCircle(cx, r * 0.9f, r, line)
                fill.color = 0xFFF3DCC3.toInt(); c.drawCircle(cx, r * 0.95f, r * 0.55f, fill)
            }
            val p = emojiPaint(w * 0.07f)
            c.drawText("🍯", w * 0.1f, h * 0.95f, p); c.drawText("🐻", w * 0.9f, h * 0.95f, p)
        }
    }
}

/* ---------------- stickers ---------------- */

private val stickerChoices = listOf("❤️", "⭐", "🎀", "🍓", "🐱", "🐰", "🌈", "✨", "🎄", "🎅", "❄️", "👑", "🌸", "🦄", "🍭")

/** Position and size are kept as fractions of the photo, so they land in the same place when saved. */
private class Sticker(val emoji: String, x: Float, y: Float) {
    var x by mutableStateOf(x)
    var y by mutableStateOf(y)
    var scale by mutableStateOf(1f)
    var rotation by mutableStateOf(0f)
}

private const val STICKER_SIZE = 0.16f

private fun renderPhoto(photo: Bitmap, filter: Int, frame: Int, stickers: List<Sticker>): Bitmap {
    val out = Bitmap.createBitmap(photo.width, photo.height, Bitmap.Config.ARGB_8888)
    val c = android.graphics.Canvas(out)
    val paint = Paint(Paint.FILTER_BITMAP_FLAG).apply {
        colorFilter = android.graphics.ColorMatrixColorFilter(android.graphics.ColorMatrix(filterMatrix(filter)))
    }
    c.drawBitmap(photo, 0f, 0f, paint)
    val w = out.width.toFloat()
    val h = out.height.toFloat()
    drawDecor(c, w, h, frame, filter == 4)
    stickers.forEach { s ->
        val size = w * STICKER_SIZE * s.scale
        val p = emojiPaint(size)
        c.save()
        c.translate(s.x * w, s.y * h)
        c.rotate(s.rotation)
        c.drawText(s.emoji, 0f, size * 0.35f, p)
        c.restore()
    }
    return out
}

private fun fixPhoto(src: Bitmap, rotation: Int, mirror: Boolean): Bitmap {
    val maxSide = 1600f
    val scale = (maxSide / maxOf(src.width, src.height)).coerceAtMost(1f)
    val m = Matrix()
    m.postScale(if (mirror) -scale else scale, scale)
    m.postRotate(rotation.toFloat())
    return Bitmap.createBitmap(src, 0, 0, src.width, src.height, m, true)
}

/* ---------------- the app ---------------- */

@Composable
fun CameraApp(onBack: () -> Unit) {
    val context = LocalContext.current
    var granted by remember {
        mutableStateOf(ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED)
    }
    val ask = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted = it }
    var photo by remember { mutableStateOf<Bitmap?>(null) }

    val shot = photo
    if (shot != null) {
        DecorateScreen(shot, onRetake = { photo = null }, onBack = onBack)
        return
    }
    AppScreen("카메라", SiyeonColors.Pink, onBack) {
        if (!granted) {
            Spacer(Modifier.height(40.dp))
            Text("사진을 찍으려면 카메라를 허용해 주세요", fontSize = 20.sp, color = SiyeonColors.Ink)
            Spacer(Modifier.height(16.dp))
            BigButton("카메라 허용하기", SiyeonColors.Lavender, Modifier.fillMaxWidth(), textColor = Color.White) {
                ask.launch(Manifest.permission.CAMERA)
            }
        } else {
            CameraScreen(onShot = { photo = it })
        }
    }
}

@Composable
private fun androidx.compose.foundation.layout.ColumnScope.CameraScreen(onShot: (Bitmap) -> Unit) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()
    var front by remember { mutableStateOf(true) }
    var timer by remember { mutableStateOf(false) }
    var countdown by remember { mutableIntStateOf(0) }
    var flash by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    val previewView = remember { PreviewView(context).apply { scaleType = PreviewView.ScaleType.FILL_CENTER } }
    val imageCapture = remember { ImageCapture.Builder().setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY).build() }

    LaunchedEffect(front) {
        val provider = withContext(Dispatchers.IO) { ProcessCameraProvider.getInstance(context).get() }
        val preview = Preview.Builder().build().also { it.setSurfaceProvider(previewView.surfaceProvider) }
        val selector = if (front) CameraSelector.DEFAULT_FRONT_CAMERA else CameraSelector.DEFAULT_BACK_CAMERA
        try {
            provider.unbindAll()
            provider.bindToLifecycle(lifecycleOwner, selector, preview, imageCapture)
        } catch (e: Exception) {
            Toast.makeText(context, "카메라를 켜지 못했어요", Toast.LENGTH_SHORT).show()
        }
    }

    fun capture() {
        busy = true
        Sfx.play("shutter")
        flash = true
        imageCapture.takePicture(
            ContextCompat.getMainExecutor(context),
            object : ImageCapture.OnImageCapturedCallback() {
                override fun onCaptureSuccess(image: ImageProxy) {
                    val rotation = image.imageInfo.rotationDegrees
                    val raw = image.toBitmap()
                    image.close()
                    busy = false
                    onShot(fixPhoto(raw, rotation, front))
                }

                override fun onError(exception: ImageCaptureException) {
                    busy = false
                    Toast.makeText(context, "사진을 찍지 못했어요", Toast.LENGTH_SHORT).show()
                }
            },
        )
        scope.launch {
            delay(160)
            flash = false
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .weight(1f)
            .clip(RoundedCornerShape(24.dp))
            .background(Color.Black),
        contentAlignment = Alignment.Center,
    ) {
        AndroidView(factory = { previewView }, modifier = Modifier.fillMaxSize())
        if (countdown > 0) Text("$countdown", fontSize = 120.sp, fontWeight = FontWeight.Bold, color = Color.White)
        if (flash) Box(Modifier.fillMaxSize().background(Color.White))
    }
    Spacer(Modifier.height(12.dp))
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BigButton(if (timer) "⏱ 3초" else "⏱ 바로", Color.White) { timer = !timer }
        Box(
            modifier = Modifier
                .size(82.dp)
                .clip(CircleShape)
                .background(Color.White)
                .border(6.dp, SiyeonColors.Lavender, CircleShape)
                .clickable(enabled = !busy && countdown == 0) {
                    if (timer) {
                        scope.launch {
                            for (n in 3 downTo 1) {
                                countdown = n
                                Sfx.play("step")
                                delay(1000)
                            }
                            countdown = 0
                            capture()
                        }
                    } else {
                        capture()
                    }
                }
                .semantics { contentDescription = "사진 찍기" },
        )
        BigButton("🔄 바꾸기", Color.White) { front = !front }
    }
    Spacer(Modifier.height(14.dp))
}

@Composable
private fun DecorateScreen(photo: Bitmap, onRetake: () -> Unit, onBack: () -> Unit) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val image = remember(photo) { photo.asImageBitmap() }
    var filter by remember { mutableIntStateOf(0) }
    var frame by remember { mutableIntStateOf(0) }
    var tab by remember { mutableIntStateOf(0) } // 0 필터, 1 테두리, 2 스티커
    val stickers = remember { mutableStateListOf<Sticker>() }
    var selected by remember { mutableStateOf<Sticker?>(null) }

    fun saveToAlbum(): java.io.File = AlbumStore.save(context, renderPhoto(photo, filter, frame, stickers.toList()), "photo")

    AppScreen("꾸미기", SiyeonColors.Pink, onBack) {
        BoxWithConstraints(
            modifier = Modifier.fillMaxWidth().weight(1f),
            contentAlignment = Alignment.Center,
        ) {
            val ratio = photo.width.toFloat() / photo.height
            val boxRatio = maxWidth / maxHeight
            val w = if (ratio > boxRatio) maxWidth else maxHeight * ratio
            val h = w / ratio
            val wPx = with(density) { w.toPx() }
            val hPx = with(density) { h.toPx() }
            Box(
                modifier = Modifier
                    .size(w, h)
                    .clip(RoundedCornerShape(12.dp))
                    .pointerInput(Unit) { detectTapGestures { selected = null } },
            ) {
                Image(
                    bitmap = image,
                    contentDescription = "찍은 사진",
                    contentScale = ContentScale.FillBounds,
                    colorFilter = ColorFilter.colorMatrix(ColorMatrix(filterMatrix(filter))),
                    modifier = Modifier.fillMaxSize(),
                )
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawIntoCanvas { drawDecor(it.nativeCanvas, size.width, size.height, frame, filter == 4) }
                }
                stickers.forEach { s ->
                    val sizePx = wPx * STICKER_SIZE * s.scale
                    val sizeSp = with(density) { sizePx.toSp() }
                    Text(
                        s.emoji,
                        fontSize = sizeSp,
                        modifier = Modifier
                            .offset { IntOffset((s.x * wPx - sizePx * 0.6f).roundToInt(), (s.y * hPx - sizePx * 0.65f).roundToInt()) }
                            .graphicsLayer { rotationZ = s.rotation }
                            .then(
                                if (selected === s) Modifier.border(2.dp, Color.White, RoundedCornerShape(8.dp)) else Modifier,
                            )
                            .pointerInput(s) {
                                detectTransformGestures { _, pan, zoom, rotate ->
                                    selected = s
                                    s.x = (s.x + pan.x / wPx).coerceIn(0f, 1f)
                                    s.y = (s.y + pan.y / hPx).coerceIn(0f, 1f)
                                    s.scale = (s.scale * zoom).coerceIn(0.4f, 4f)
                                    s.rotation += rotate
                                }
                            }
                            .pointerInput(s) { detectTapGestures { selected = s } },
                    )
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("🎨 필터", "🖼️ 테두리", "⭐ 스티커").forEachIndexed { i, name ->
                Text(
                    name,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    color = if (tab == i) Color.White else SiyeonColors.Ink,
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (tab == i) SiyeonColors.Lavender else Color.White)
                        .clickable { tab = i }
                        .padding(vertical = 8.dp),
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            when (tab) {
                0 -> filterNames.forEachIndexed { i, n -> OptionChip(n, filter == i) { filter = i } }
                1 -> frameNames.forEachIndexed { i, n -> OptionChip(n, frame == i) { frame = i } }
                else -> {
                    stickerChoices.forEach { e ->
                        Text(
                            e,
                            fontSize = 30.sp,
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color.White)
                                .clickable {
                                    val s = Sticker(e, 0.5f, 0.45f)
                                    stickers.add(s)
                                    selected = s
                                    Sfx.play("pop")
                                }
                                .padding(6.dp),
                        )
                    }
                }
            }
        }
        if (selected != null) {
            Spacer(Modifier.height(6.dp))
            BigButton("선택한 스티커 지우기", Color.White, Modifier.fillMaxWidth()) {
                selected?.let { stickers.remove(it) }
                selected = null
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            BigButton("다시", Color.White, Modifier.weight(1f), onClick = onRetake)
            BigButton("앨범에", SiyeonColors.Lavender, Modifier.weight(1f), textColor = Color.White) {
                saveToAlbum()
                Sfx.play("chime")
                Toast.makeText(context, "앨범에 저장했어요!", Toast.LENGTH_SHORT).show()
            }
            BigButton("배경으로", Color.White, Modifier.weight(1f)) {
                val file = saveToAlbum()
                AppSettings.wallpaperPath = file.path
                AppSettings.save(context)
                Toast.makeText(context, "배경화면으로 바꿨어요!", Toast.LENGTH_SHORT).show()
            }
        }
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun OptionChip(text: String, selected: Boolean, onClick: () -> Unit) {
    Text(
        text,
        fontSize = 16.sp,
        fontWeight = FontWeight.Bold,
        color = if (selected) Color.White else SiyeonColors.Ink,
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(if (selected) SiyeonColors.Lavender else Color.White)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 9.dp),
    )
}
