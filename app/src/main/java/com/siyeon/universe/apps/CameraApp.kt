package com.siyeon.universe.apps

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.RectF
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.AspectRatio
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
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateRotation
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.siyeon.universe.AppSettings
import com.siyeon.universe.R
import com.siyeon.universe.Sfx
import com.siyeon.universe.ui.AppScreen
import com.siyeon.universe.ui.BigButton
import com.siyeon.universe.ui.SiyeonColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.roundToInt

/* ---------------- looks ---------------- */

/** Photos are 3:4 (portrait), the same shape as the frames. */
private const val PHOTO_RATIO = 3f / 4f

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

/** Where the sparkles of the 반짝이 filter go (fractions of the photo). */
private val sparkleSpots = listOf(
    Triple(0.14f, 0.16f, 0.11f), Triple(0.86f, 0.12f, 0.08f), Triple(0.8f, 0.42f, 0.07f),
    Triple(0.18f, 0.72f, 0.08f), Triple(0.88f, 0.82f, 0.1f),
)

/** guide = show where the face should go (for ears and crown). */
private class FrameDef(val name: String, val res: Int?, val guide: Boolean = false, val caption: Boolean = false)

private val frames = listOf(
    FrameDef("없음", null),
    FrameDef("토토와 함께", R.drawable.frame_toto),
    FrameDef("고양이 귀", R.drawable.frame_cat, guide = true),
    FrameDef("토끼 귀", R.drawable.frame_bunny, guide = true),
    FrameDef("곰돌이 귀", R.drawable.frame_bear, guide = true),
    FrameDef("왕관", R.drawable.frame_crown, guide = true),
    FrameDef("딸기", R.drawable.frame_strawberry),
    FrameDef("크리스마스", R.drawable.frame_christmas),
    FrameDef("폴라로이드", R.drawable.frame_polaroid, caption = true),
)

private val stickerChoices = listOf(
    R.drawable.st_heart, R.drawable.st_star, R.drawable.st_sparkle, R.drawable.st_bow, R.drawable.st_strawberry,
    R.drawable.st_flower, R.drawable.st_paw, R.drawable.st_crown, R.drawable.toto_wave, R.drawable.toto,
    R.drawable.ic_app_mimic, R.drawable.ic_app_flash, R.drawable.ic_app_wallpaper_app, R.drawable.ic_app_ytmusic,
    R.drawable.st_snow, R.drawable.st_holly, R.drawable.st_candy, R.drawable.st_ornament,
)

private fun captionText(): String =
    "${AppSettings.childName}의 사진 · ${LocalDate.now().monthValue}월 ${LocalDate.now().dayOfMonth}일"

/* ---------------- stickers ---------------- */

/** Position and size are fractions of the photo, so they land in the same place when saved. */
private class Sticker(val res: Int, val ratio: Float, x: Float, y: Float) {
    var x by mutableStateOf(x)
    var y by mutableStateOf(y)
    var scale by mutableStateOf(1f)
    var rotation by mutableStateOf(0f)
}

/** Sticker width as a part of the photo width, before resizing. */
private const val STICKER_SIZE = 0.22f

private fun drawBitmapCentered(c: android.graphics.Canvas, bmp: Bitmap, cx: Float, cy: Float, width: Float, rotation: Float, paint: Paint) {
    val height = width * bmp.height / bmp.width
    c.save()
    c.translate(cx, cy)
    c.rotate(rotation)
    c.drawBitmap(bmp, null, RectF(-width / 2, -height / 2, width / 2, height / 2), paint)
    c.restore()
}

private fun renderPhoto(context: Context, photo: Bitmap, filter: Int, frame: FrameDef, stickers: List<Sticker>): Bitmap {
    val out = Bitmap.createBitmap(photo.width, photo.height, Bitmap.Config.ARGB_8888)
    val c = android.graphics.Canvas(out)
    val w = out.width.toFloat()
    val h = out.height.toFloat()
    val smooth = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
    val colored = Paint(Paint.FILTER_BITMAP_FLAG).apply {
        colorFilter = android.graphics.ColorMatrixColorFilter(android.graphics.ColorMatrix(filterMatrix(filter)))
    }
    c.drawBitmap(photo, 0f, 0f, colored)
    val cache = HashMap<Int, Bitmap>()
    fun bmp(res: Int) = cache.getOrPut(res) { BitmapFactory.decodeResource(context.resources, res) }
    if (filter == 4) sparkleSpots.forEach { (x, y, s) -> drawBitmapCentered(c, bmp(R.drawable.st_sparkle), x * w, y * h, s * w, 0f, smooth) }
    frame.res?.let { c.drawBitmap(bmp(it), null, RectF(0f, 0f, w, h), smooth) }
    if (frame.caption) {
        val text = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF5B4B8A.toInt()
            textSize = h * 0.038f
            textAlign = Paint.Align.CENTER
            isFakeBoldText = true
        }
        c.drawText(captionText(), w / 2, h * 0.905f, text)
    }
    stickers.forEach { s -> drawBitmapCentered(c, bmp(s.res), s.x * w, s.y * h, w * STICKER_SIZE * s.scale, s.rotation, smooth) }
    return out
}

/** Turns the camera picture upright, mirrors selfies like a mirror, shrinks it, and cuts it to 3:4. */
private fun fixPhoto(src: Bitmap, rotation: Int, mirror: Boolean): Bitmap {
    val m = Matrix()
    m.postRotate(rotation.toFloat())
    if (mirror) m.postScale(-1f, 1f)
    val upright = Bitmap.createBitmap(src, 0, 0, src.width, src.height, m, true)
    var cw = upright.width
    var ch = upright.height
    if (cw.toFloat() / ch > PHOTO_RATIO) cw = (ch * PHOTO_RATIO).roundToInt() else ch = (cw / PHOTO_RATIO).roundToInt()
    val cropped = Bitmap.createBitmap(upright, (upright.width - cw) / 2, (upright.height - ch) / 2, cw, ch)
    val scale = (1600f / max(cw, ch)).coerceAtMost(1f)
    return if (scale < 1f) Bitmap.createScaledBitmap(cropped, (cw * scale).roundToInt(), (ch * scale).roundToInt(), true) else cropped
}

/* ---------------- shared pieces ---------------- */

@Composable
private fun OptionChip(text: String, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Text(
        text,
        fontSize = 16.sp,
        fontWeight = FontWeight.Bold,
        textAlign = TextAlign.Center,
        maxLines = 1,
        color = if (selected) Color.White else SiyeonColors.Ink,
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(if (selected) SiyeonColors.Lavender else Color.White)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 9.dp),
    )
}

@Composable
private fun FrameChooser(selected: Int, onPick: (Int) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        frames.forEachIndexed { i, f -> OptionChip(f.name, selected == i) { onPick(i) } }
    }
}

/** A dotted face outline so the child can line up with the ears or crown. */
@Composable
private fun FaceGuide() {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        drawOval(
            color = Color.White.copy(alpha = 0.85f),
            topLeft = Offset(w * 0.25f, h * 0.25f),
            size = Size(w * 0.5f, h * 0.42f),
            style = Stroke(width = 5.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(22f, 16f))),
        )
    }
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
    var frame by remember { mutableIntStateOf(1) }

    val shot = photo
    if (shot != null) {
        DecorateScreen(shot, frame, onFrame = { frame = it }, onRetake = { photo = null }, onBack = onBack)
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
            CameraScreen(frame, onFrame = { frame = it }, onShot = { photo = it })
        }
    }
}

@Composable
private fun ColumnScope.CameraScreen(frameIndex: Int, onFrame: (Int) -> Unit, onShot: (Bitmap) -> Unit) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()
    var front by remember { mutableStateOf(true) }
    var timer by remember { mutableStateOf(false) }
    var countdown by remember { mutableIntStateOf(0) }
    var flash by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    val previewView = remember { PreviewView(context).apply { scaleType = PreviewView.ScaleType.FILL_CENTER } }
    @Suppress("DEPRECATION")
    val imageCapture = remember {
        ImageCapture.Builder()
            .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
            .setTargetAspectRatio(AspectRatio.RATIO_4_3)
            .build()
    }
    val frame = frames[frameIndex]

    LaunchedEffect(front) {
        val provider = withContext(Dispatchers.IO) { ProcessCameraProvider.getInstance(context).get() }
        @Suppress("DEPRECATION")
        val preview = Preview.Builder().setTargetAspectRatio(AspectRatio.RATIO_4_3).build()
            .also { it.setSurfaceProvider(previewView.surfaceProvider) }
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
        val selfie = front
        imageCapture.takePicture(
            ContextCompat.getMainExecutor(context),
            object : ImageCapture.OnImageCapturedCallback() {
                override fun onCaptureSuccess(image: ImageProxy) {
                    val rotation = image.imageInfo.rotationDegrees
                    val raw = image.toBitmap()
                    image.close()
                    busy = false
                    onShot(fixPhoto(raw, rotation, selfie))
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

    Text("먼저 테두리를 고르고 찍어요", fontSize = 15.sp, color = SiyeonColors.SoftPurple)
    Spacer(Modifier.height(4.dp))
    FrameChooser(frameIndex, onFrame)
    Spacer(Modifier.height(8.dp))
    Box(modifier = Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
        Box(
            modifier = Modifier
                .aspectRatio(PHOTO_RATIO, matchHeightConstraintsFirst = true)
                .clip(RoundedCornerShape(16.dp))
                .background(Color.Black),
            contentAlignment = Alignment.Center,
        ) {
            AndroidView(factory = { previewView }, modifier = Modifier.fillMaxSize())
            if (frame.guide) FaceGuide()
            frame.res?.let {
                Image(painterResource(it), contentDescription = null, contentScale = ContentScale.FillBounds, modifier = Modifier.fillMaxSize())
            }
            if (frame.guide && countdown == 0) {
                Text(
                    "얼굴을 점선 안에 맞춰요",
                    fontSize = 15.sp,
                    color = Color.White,
                    modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 14.dp)
                        .clip(RoundedCornerShape(12.dp)).background(Color.Black.copy(alpha = 0.35f))
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                )
            }
            if (countdown > 0) Text("$countdown", fontSize = 120.sp, fontWeight = FontWeight.Bold, color = Color.White)
            if (flash) Box(Modifier.fillMaxSize().background(Color.White))
        }
    }
    Spacer(Modifier.height(10.dp))
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BigButton(if (timer) "⏱ 3초" else "⏱ 바로", Color.White) { timer = !timer }
        Box(
            modifier = Modifier
                .size(80.dp)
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
    Spacer(Modifier.height(12.dp))
}

@Composable
private fun DecorateScreen(photo: Bitmap, frameIndex: Int, onFrame: (Int) -> Unit, onRetake: () -> Unit, onBack: () -> Unit) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val image = remember(photo) { photo.asImageBitmap() }
    var filter by remember { mutableIntStateOf(0) }
    var tab by remember { mutableIntStateOf(2) } // 0 필터, 1 테두리, 2 스티커
    val stickers = remember { mutableStateListOf<Sticker>() }
    var selected by remember { mutableStateOf<Sticker?>(null) }
    val frame = frames[frameIndex]

    fun saveToAlbum(): java.io.File =
        AlbumStore.save(context, renderPhoto(context, photo, filter, frame, stickers.toList()), "photo")

    AppScreen("꾸미기", SiyeonColors.Pink, onBack) {
        BoxWithConstraints(modifier = Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
            val ratio = photo.width.toFloat() / photo.height
            val w = if (ratio > maxWidth / maxHeight) maxWidth else maxHeight * ratio
            val h = w / ratio
            val wPx = with(density) { w.toPx() }
            val hPx = with(density) { h.toPx() }
            Box(
                modifier = Modifier
                    .size(w, h)
                    .clip(RoundedCornerShape(12.dp))
                    .pointerInput(wPx, hPx) {
                        // Touch a sticker to pick it and drag it. Two fingers anywhere: resize and turn it.
                        awaitEachGesture {
                            val down = awaitFirstDown(requireUnconsumed = false)
                            val hit = stickers.lastOrNull { s ->
                                val half = wPx * STICKER_SIZE * s.scale / 2 * max(1f, s.ratio)
                                hypot(down.position.x - s.x * wPx, down.position.y - s.y * hPx) < half
                            }
                            if (hit != null) selected = hit
                            var moved = false
                            while (true) {
                                val event = awaitPointerEvent()
                                val fingers = event.changes.count { it.pressed }
                                if (fingers == 0) break
                                val target = selected
                                if (target != null && (hit != null || fingers >= 2)) {
                                    val pan = event.calculatePan()
                                    val zoom = event.calculateZoom()
                                    val turn = event.calculateRotation()
                                    if (pan != Offset.Zero || zoom != 1f || turn != 0f) moved = true
                                    target.x = (target.x + pan.x / wPx).coerceIn(0f, 1f)
                                    target.y = (target.y + pan.y / hPx).coerceIn(0f, 1f)
                                    target.scale = (target.scale * zoom).coerceIn(0.3f, 5f)
                                    target.rotation += turn
                                    event.changes.forEach { if (it.positionChanged()) it.consume() }
                                }
                            }
                            if (hit == null && !moved) selected = null
                        }
                    },
            ) {
                Image(
                    bitmap = image,
                    contentDescription = "찍은 사진",
                    contentScale = ContentScale.FillBounds,
                    colorFilter = ColorFilter.colorMatrix(ColorMatrix(filterMatrix(filter))),
                    modifier = Modifier.fillMaxSize(),
                )
                if (filter == 4) {
                    sparkleSpots.forEach { (x, y, s) ->
                        val sw = with(density) { (wPx * s).toDp() }
                        Image(
                            painterResource(R.drawable.st_sparkle), null,
                            modifier = Modifier
                                .offset { IntOffset((x * wPx - wPx * s / 2).roundToInt(), (y * hPx - wPx * s / 2).roundToInt()) }
                                .width(sw),
                        )
                    }
                }
                frame.res?.let {
                    Image(painterResource(it), contentDescription = null, contentScale = ContentScale.FillBounds, modifier = Modifier.fillMaxSize())
                }
                if (frame.caption) {
                    Text(
                        captionText(),
                        fontSize = with(density) { (hPx * 0.038f).toSp() },
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF5B4B8A),
                        modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = with(density) { (hPx * 0.075f).toDp() }),
                    )
                }
                stickers.forEach { s ->
                    val widthPx = wPx * STICKER_SIZE * s.scale
                    val heightPx = widthPx * s.ratio
                    Image(
                        painterResource(s.res),
                        contentDescription = "스티커",
                        modifier = Modifier
                            .offset { IntOffset((s.x * wPx - widthPx / 2).roundToInt(), (s.y * hPx - heightPx / 2).roundToInt()) }
                            .size(with(density) { widthPx.toDp() }, with(density) { heightPx.toDp() })
                            .graphicsLayer { rotationZ = s.rotation }
                            .then(
                                if (selected === s) Modifier.border(2.dp, Color.White, RoundedCornerShape(8.dp)) else Modifier,
                            ),
                    )
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        val pick = selected
        if (pick != null) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                OptionChip("➖ 작게", false, Modifier.weight(1f)) { pick.scale = (pick.scale / 1.2f).coerceAtLeast(0.3f) }
                OptionChip("➕ 크게", false, Modifier.weight(1f)) { pick.scale = (pick.scale * 1.2f).coerceAtMost(5f) }
                OptionChip("↺", false, Modifier.weight(0.7f)) { pick.rotation -= 15f }
                OptionChip("↻", false, Modifier.weight(0.7f)) { pick.rotation += 15f }
                OptionChip("🗑 지우기", false, Modifier.weight(1.1f)) {
                    stickers.remove(pick)
                    selected = null
                }
            }
            Spacer(Modifier.height(6.dp))
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("🎨 필터", "🖼️ 테두리", "⭐ 스티커").forEachIndexed { i, name ->
                OptionChip(name, tab == i, Modifier.weight(1f)) { tab = i }
            }
        }
        Spacer(Modifier.height(6.dp))
        if (tab == 1) {
            FrameChooser(frameIndex, onFrame)
        } else {
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (tab == 0) {
                    filterNames.forEachIndexed { i, n -> OptionChip(n, filter == i) { filter = i } }
                } else {
                    stickerChoices.forEach { res ->
                        val painter = painterResource(res)
                        val ratio = painter.intrinsicSize.height / painter.intrinsicSize.width
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(CircleShape)
                                .background(Color.White)
                                .clickable {
                                    val s = Sticker(res, if (ratio.isFinite() && ratio > 0f) ratio else 1f, 0.5f, 0.5f)
                                    stickers.add(s)
                                    selected = s
                                    Sfx.play("pop")
                                }
                                .padding(6.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Image(painter, contentDescription = "스티커 붙이기", modifier = Modifier.fillMaxSize())
                        }
                    }
                }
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
