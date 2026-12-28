package com.jebengokree.pos.ui.components

import android.content.Context
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.jebengokree.pos.R

object StoreInfo {
    const val NAME = "Warung Jebeng Okree"
    const val ADDRESS = "Jl. Anusopati 28, Banyuwangi"
    const val WHATSAPP = "WhatsApp: +62812-5245-4186"

    fun getName(context: Context): String {
        return context.getSharedPreferences("jop_store", Context.MODE_PRIVATE)
            .getString("store_name", NAME)?.takeIf { it.isNotBlank() } ?: NAME
    }

    fun getAddress(context: Context): String {
        return context.getSharedPreferences("jop_store", Context.MODE_PRIVATE)
            .getString("store_address", ADDRESS)?.takeIf { it.isNotBlank() } ?: ADDRESS
    }

    fun getWhatsApp(context: Context): String {
        return context.getSharedPreferences("jop_store", Context.MODE_PRIVATE)
            .getString("store_wa", WHATSAPP)?.takeIf { it.isNotBlank() } ?: WHATSAPP
    }

    fun getInstagram(context: Context): String =
        context.getSharedPreferences("jop_store", Context.MODE_PRIVATE).getString("store_ig", "")?.trim().orEmpty()

    fun getFacebook(context: Context): String =
        context.getSharedPreferences("jop_store", Context.MODE_PRIVATE).getString("store_fb", "")?.trim().orEmpty()

    fun getYoutube(context: Context): String =
        context.getSharedPreferences("jop_store", Context.MODE_PRIVATE).getString("store_yt", "")?.trim().orEmpty()

    fun getTiktok(context: Context): String =
        context.getSharedPreferences("jop_store", Context.MODE_PRIVATE).getString("store_tt", "")?.trim().orEmpty()

    fun getX(context: Context): String =
        context.getSharedPreferences("jop_store", Context.MODE_PRIVATE).getString("store_x", "")?.trim().orEmpty()

    fun getWeb(context: Context): String =
        context.getSharedPreferences("jop_store", Context.MODE_PRIVATE).getString("store_web", "")?.trim().orEmpty()

    fun getSocialLines(context: Context): List<String> = buildList {
        getInstagram(context).takeIf { it.isNotBlank() }?.let { add("IG:$it") }
        getFacebook(context).takeIf { it.isNotBlank() }?.let { add("FB:$it") }
        getTiktok(context).takeIf { it.isNotBlank() }?.let { add("TT:$it") }
        getYoutube(context).takeIf { it.isNotBlank() }?.let { add("YT:$it") }
        getX(context).takeIf { it.isNotBlank() }?.let { add("X:$it") }
        getWeb(context).takeIf { it.isNotBlank() }?.let { add(it) }
    }.chunked(3).map { it.joinToString(" | ") }

    fun getSocialEntries(context: Context): List<Pair<String, String>> = buildList {
        getInstagram(context).takeIf { it.isNotBlank() }?.let { add("IG" to it) }
        getFacebook(context).takeIf { it.isNotBlank() }?.let { add("FB" to it) }
        getTiktok(context).takeIf { it.isNotBlank() }?.let { add("TT" to it) }
        getYoutube(context).takeIf { it.isNotBlank() }?.let { add("YT" to it) }
        getX(context).takeIf { it.isNotBlank() }?.let { add("X" to it) }
        getWeb(context).takeIf { it.isNotBlank() }?.let { add("WEB" to it) }
    }
}

@Composable
fun StoreHeader(
    logoSize: Dp = 72.dp,
    largeText: Boolean = false,
    logoResId: Int = R.drawable.jop_icon,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val address = StoreInfo.getAddress(context)
    val whatsapp = StoreInfo.getWhatsApp(context)
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(
            painter = painterResource(id = logoResId),
            contentDescription = "Logo Warung Jebeng Okree",
            modifier = Modifier.size(logoSize)
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = address,
            style = if (largeText) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_social_wa),
                contentDescription = "WhatsApp",
                modifier = Modifier.size(if (largeText) 16.dp else 14.dp)
            )
            Text(
                text = whatsapp,
                style = if (largeText) MaterialTheme.typography.bodyMedium else MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}
