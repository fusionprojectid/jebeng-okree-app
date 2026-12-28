package com.jebengokree.pos.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory

/**
 * Menghasilkan Bitmap yang benar-benar blur di SEMUA versi Android (API 24–35, termasuk Android 11)
 * dengan teknik downscale -> upscale berulang yang ringan dan cepat.
 */
object BlurBitmapHelper {
    fun loadBlurredLogo(context: Context, resId: Int): Bitmap? {
        val raw = BitmapFactory.decodeResource(context.resources, resId) ?: return null
        val tiny = Bitmap.createScaledBitmap(raw, 24, 24, true)
        return Bitmap.createScaledBitmap(tiny, 360, 360, true)
    }
}
