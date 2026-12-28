package com.jebengokree.pos.ui.components

import android.graphics.BitmapFactory
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.io.File

private data class MenuVisualStyle(
    val emoji: String,
    val startColor: Color,
    val endColor: Color,
    val tag: String
)

private fun resolveMenuVisual(name: String): MenuVisualStyle {
    val n = name.lowercase()
    return when {
        n.contains("seblak") -> MenuVisualStyle("🍜", Color(0xFFFFE0D6), Color(0xFFFFB49A), "SEBLAK")
        n.contains("topping") || n.contains("bakso") || n.contains("sosis") || n.contains("odeng") || n.contains("ceker") || n.contains("dumpling") || n.contains("enoki") || n.contains("scallop") || n.contains("shrimp") || n.contains("squid") || n.contains("wings") || n.contains("snow") || n.contains("selada") || n.contains("telur") ->
            MenuVisualStyle("🍢", Color(0xFFFFF0D4), Color(0xFFFFD591), "TOPPING")
        n.contains("soto") || n.contains("rawon") || n.contains("kesrut") ->
            MenuVisualStyle("🍲", Color(0xFFFFF4D6), Color(0xFFFDE08D), "KUAH")
        n.contains("betutu") || n.contains("ayam") || n.contains("paru") || n.contains("koloke") ->
            MenuVisualStyle("🍗", Color(0xFFFFE8D6), Color(0xFFFFC599), "LAUK")
        n.contains("nasi") ->
            MenuVisualStyle("🍛", Color(0xFFFFF3E0), Color(0xFFFFCC80), "NASI")
        n.contains("kopi") || n.contains("coffee") || n.contains("good day") || n.contains("milo") ->
            MenuVisualStyle("☕", Color(0xFFEFE2D8), Color(0xFFD7B89C), "KOPI")
        n.contains("air mineral") ->
            MenuVisualStyle("💧", Color(0xFFE0F2FE), Color(0xFFBAE6FD), "AIR")
        n.contains("teh") || n.contains("jeruk") || n.contains("nutrisari") || n.contains("sirup") || n.contains("dawet") || n.contains("kuwut") ->
            MenuVisualStyle("🧋", Color(0xFFE0F7EC), Color(0xFFA7F3D0), "SEGAR")
        n.contains("jahe") || n.contains("kencur") || n.contains("temulawak") || n.contains("gula asem") ->
            MenuVisualStyle("🍵", Color(0xFFFEF3C7), Color(0xFFFDE68A), "JAMU")
        else ->
            MenuVisualStyle("🍽️", Color(0xFFFCE7F3), Color(0xFFFBCFE8), "MENU")
    }
}

/**
 * Thumbnail menu cerdas:
 * - Jika admin sudah mengunggah foto (photoPath), tampilkan foto galeri (Fit, downsampled hemat RAM).
 * - Jika belum ada foto, otomatis men-generate ilustrasi visual sesuai nama menu.
 */
@Composable
fun MenuIllustrationThumb(
    productName: String,
    photoPath: String?,
    sizeDp: Int = 64,
    fillSquare: Boolean = false
) {
    val bmp = remember(photoPath) {
        photoPath?.let { path ->
            val file = File(path)
            if (file.exists()) {
                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                BitmapFactory.decodeFile(path, bounds)
                val maxDim = maxOf(bounds.outWidth, bounds.outHeight)
                val sample = if (maxDim > 320) (maxDim / 320).coerceAtLeast(2) else 1
                BitmapFactory.decodeFile(path, BitmapFactory.Options().apply { inSampleSize = sample })
            } else null
        }
    }
    val style = remember(productName) { resolveMenuVisual(productName) }
    val boxMod = if (fillSquare) {
        Modifier.fillMaxWidth().aspectRatio(1f)
    } else {
        Modifier.size(sizeDp.dp)
    }

    Box(
        modifier = boxMod
            .clip(RoundedCornerShape(12.dp))
            .background(Brush.linearGradient(listOf(style.startColor, style.endColor))),
        contentAlignment = Alignment.Center
    ) {
        if (bmp != null) {
            Image(
                bitmap = bmp.asImageBitmap(),
                contentDescription = productName,
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.padding(4.dp)
            ) {
                Text(
                    text = style.emoji,
                    fontSize = if (fillSquare) 32.sp else (sizeDp / 2.2f).sp
                )
                if (fillSquare) {
                    Text(
                        text = style.tag,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF4A1D1D),
                        textAlign = TextAlign.Center,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

/**
 * Thumbnail ilustrasi meja makan dengan nomor meja di tengah (untuk TablesGridScreen).
 */
@Composable
fun TableIllustrationThumb(
    tableNumber: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    val shortNum = tableNumber.removePrefix("Meja ").trim()
    Box(
        modifier = modifier
            .size(54.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(accentColor.copy(alpha = 0.12f)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(6.dp)) {
            val w = size.width
            val h = size.height
            // 4 kursi di atas, bawah, kiri, kanan
            val chairColor = accentColor.copy(alpha = 0.45f)
            drawRoundRect(chairColor, Offset(w * 0.3f, 0f), Size(w * 0.4f, h * 0.14f), CornerRadius(4f, 4f))
            drawRoundRect(chairColor, Offset(w * 0.3f, h * 0.86f), Size(w * 0.4f, h * 0.14f), CornerRadius(4f, 4f))
            drawRoundRect(chairColor, Offset(0f, h * 0.3f), Size(w * 0.14f, h * 0.4f), CornerRadius(4f, 4f))
            drawRoundRect(chairColor, Offset(w * 0.86f, h * 0.3f), Size(w * 0.14f, h * 0.4f), CornerRadius(4f, 4f))
            // Permukaan meja di tengah
            drawRoundRect(
                color = accentColor.copy(alpha = 0.25f),
                topLeft = Offset(w * 0.18f, h * 0.18f),
                size = Size(w * 0.64f, h * 0.64f),
                cornerRadius = CornerRadius(10f, 10f)
            )
        }
        Text(
            text = shortNum,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = accentColor
        )
    }
}
