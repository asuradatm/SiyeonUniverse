package com.siyeon.universe.apps

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.siyeon.universe.AppSettings
import com.siyeon.universe.ui.AppScreen
import com.siyeon.universe.ui.BigButton
import com.siyeon.universe.ui.SiyeonColors
import com.siyeon.universe.ui.TotoImage
import java.io.File
import java.io.FileOutputStream

/** 시연유니버스's own album: pictures live inside the app, not in the phone's gallery. */
object AlbumStore {
    fun dir(context: Context): File = File(context.filesDir, "album").apply { mkdirs() }

    fun list(context: Context): List<File> =
        dir(context).listFiles { f -> f.extension == "png" || f.extension == "jpg" }
            ?.sortedByDescending { it.lastModified() } ?: emptyList()

    fun save(context: Context, bitmap: Bitmap, prefix: String): File {
        val file = File(dir(context), "${prefix}_${System.currentTimeMillis()}.png")
        FileOutputStream(file).use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        return file
    }

    /** Copies a picture into the phone's own gallery (사진첩), in a 시연유니버스 folder. */
    fun exportToGallery(context: Context, file: File): Boolean {
        return try {
            val values = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, file.name)
                put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                if (Build.VERSION.SDK_INT >= 29) {
                    put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/시연유니버스")
                }
            }
            val uri = context.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                ?: return false
            context.contentResolver.openOutputStream(uri)?.use { out -> file.inputStream().use { it.copyTo(out) } }
            true
        } catch (e: Exception) {
            false
        }
    }
}

/** Loads a picture small enough to show quickly. */
fun loadPicture(path: String, maxSide: Int = 1200): ImageBitmap? {
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeFile(path, bounds)
    if (bounds.outWidth <= 0) return null
    var sample = 1
    while (bounds.outWidth / (sample * 2) >= maxSide || bounds.outHeight / (sample * 2) >= maxSide) sample *= 2
    val bmp = BitmapFactory.decodeFile(path, BitmapFactory.Options().apply { inSampleSize = sample }) ?: return null
    return bmp.asImageBitmap()
}

@Composable
private fun PictureGrid(files: List<File>, selectedPath: String? = null, onPick: (File) -> Unit) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(3),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        items(files, key = { it.path }) { f ->
            val pic = remember(f.path) { loadPicture(f.path, 300) }
            Box(
                modifier = Modifier
                    .aspectRatio(0.8f)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.White)
                    .then(
                        if (f.path == selectedPath) Modifier.border(4.dp, SiyeonColors.Lavender, RoundedCornerShape(16.dp))
                        else Modifier,
                    )
                    .clickable { onPick(f) },
            ) {
                if (pic != null) {
                    Image(pic, contentDescription = "사진", contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                }
            }
        }
    }
}

@Composable
private fun EmptyAlbum(message: String) {
    Spacer(Modifier.height(30.dp))
    TotoImage(Modifier.height(160.dp), pose = "wave")
    Spacer(Modifier.height(14.dp))
    Text(message, fontSize = 20.sp, color = SiyeonColors.Ink, textAlign = TextAlign.Center, lineHeight = 30.sp)
}

/* ---------------- 앨범 ---------------- */

@Composable
fun AlbumApp(onBack: () -> Unit) {
    val context = LocalContext.current
    var files by remember { mutableStateOf(AlbumStore.list(context)) }
    var open by remember { mutableStateOf<File?>(null) }

    val current = open
    if (current != null) {
        AppScreen("앨범", SiyeonColors.Mint, onBack = { open = null }) {
            val pic = remember(current.path) { loadPicture(current.path) }
            Box(
                modifier = Modifier.fillMaxWidth().weight(1f).clip(RoundedCornerShape(20.dp)).background(Color.White),
                contentAlignment = Alignment.Center,
            ) {
                if (pic != null) Image(pic, contentDescription = "크게 보기", modifier = Modifier.fillMaxSize())
            }
            Spacer(Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                BigButton("배경으로", SiyeonColors.Lavender, Modifier.weight(1f), textColor = Color.White) {
                    AppSettings.wallpaperPath = current.path
                    AppSettings.save(context)
                    Toast.makeText(context, "배경화면으로 바꿨어요!", Toast.LENGTH_SHORT).show()
                }
                BigButton("폰에 저장", Color.White, Modifier.weight(1f)) {
                    val ok = AlbumStore.exportToGallery(context, current)
                    Toast.makeText(
                        context,
                        if (ok) "폰 사진첩의 '시연유니버스' 폴더에 저장했어요" else "저장하지 못했어요",
                        Toast.LENGTH_SHORT,
                    ).show()
                }
                BigButton("지우기", Color.White, Modifier.weight(1f)) {
                    if (AppSettings.wallpaperPath == current.path) {
                        AppSettings.wallpaperPath = null
                        AppSettings.save(context)
                    }
                    current.delete()
                    files = AlbumStore.list(context)
                    open = null
                }
            }
            Spacer(Modifier.height(16.dp))
        }
        return
    }

    AppScreen("앨범", SiyeonColors.Mint, onBack) {
        if (files.isEmpty()) {
            EmptyAlbum("아직 사진이 없어요.\n그리기에서 그림을 저장하면\n여기에 모여요!")
        } else {
            PictureGrid(files) { open = it }
        }
    }
}

/* ---------------- 배경화면 ---------------- */

@Composable
fun WallpaperApp(onBack: () -> Unit) {
    val context = LocalContext.current
    val files = remember { AlbumStore.list(context) }

    AppScreen("배경화면", SiyeonColors.LavenderLight, onBack) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            BigButton(
                "크리스마스",
                if (AppSettings.wallpaperPath == null) SiyeonColors.Lavender else Color.White,
                textColor = if (AppSettings.wallpaperPath == null) Color.White else SiyeonColors.Ink,
                modifier = Modifier.weight(1f),
            ) {
                AppSettings.wallpaperPath = null
                AppSettings.save(context)
            }
            BigButton(
                if (AppSettings.wallpaperFill) "꽉 채우기" else "전체 보기",
                Color.White,
                modifier = Modifier.weight(1f),
            ) {
                AppSettings.wallpaperFill = !AppSettings.wallpaperFill
                AppSettings.save(context)
            }
        }
        Spacer(Modifier.height(10.dp))
        Text("앨범에서 고르기", fontSize = 18.sp, color = SiyeonColors.Ink)
        Spacer(Modifier.height(8.dp))
        if (files.isEmpty()) {
            EmptyAlbum("앨범에 사진이 없어요.\n그림을 그려서 저장해 봐요!")
        } else {
            PictureGrid(files, selectedPath = AppSettings.wallpaperPath) {
                AppSettings.wallpaperPath = it.path
                AppSettings.save(context)
            }
        }
    }
}
