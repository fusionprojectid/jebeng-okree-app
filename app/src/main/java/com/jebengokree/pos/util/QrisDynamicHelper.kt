package com.jebengokree.pos.util

import android.graphics.Bitmap
import android.graphics.Color
import com.google.zxing.BarcodeFormat
import com.google.zxing.BinaryBitmap
import com.google.zxing.MultiFormatReader
import com.google.zxing.RGBLuminanceSource
import com.google.zxing.common.HybridBinarizer
import com.google.zxing.qrcode.QRCodeWriter

object QrisDynamicHelper {
    /**
     * Menghitung checksum CRC-16/CCITT-FALSE (polynomial 0x1021, initial 0xFFFF)
     * sesuai standar resmi QRIS EMVCo Bank Indonesia.
     */
    fun crc16CcittFalse(input: String): String {
        var crc = 0xFFFF
        val bytes = input.toByteArray(Charsets.UTF_8)
        for (b in bytes) {
            crc = crc xor ((b.toInt() and 0xFF) shl 8)
            for (i in 0 until 8) {
                crc = if ((crc and 0x8000) != 0) {
                    (crc shl 1) xor 0x1021
                } else {
                    crc shl 1
                }
                crc = crc and 0xFFFF
            }
        }
        return "%04X".format(crc)
    }

    /**
     * Mengubah payload QRIS Statis menjadi QRIS Dinamis dengan nominal tertentu (Rupiah).
     * Dana tetap masuk 100% ke rekening merchant QRIS utama.
     */
    fun toDynamicQris(staticPayload: String, amountRupiah: Long): String {
        val trimmed = staticPayload.trim()
        if (amountRupiah <= 0L || !trimmed.startsWith("000201")) return trimmed

        // Hapus CRC lama (4 karakter terakhir setelah tag "6304")
        val crcIdx = trimmed.lastIndexOf("6304")
        val withoutCrc = if (crcIdx >= 0) trimmed.substring(0, crcIdx) else trimmed

        // Ubah Point of Initiation Method dari Statis (010211) -> Dinamis (010212)
        val dynamicHeader = withoutCrc.replaceFirst("010211", "010212")

        // Sisipkan Tag 54 (Transaction Amount) tepat sebelum Tag 5802ID (Country Code ID)
        val amountStr = amountRupiah.toString()
        val amountTag = "54" + "%02d".format(amountStr.length) + amountStr
        val countryIdx = dynamicHeader.indexOf("5802ID")
        val bodyWithAmount = if (countryIdx >= 0) {
            dynamicHeader.substring(0, countryIdx) + amountTag + dynamicHeader.substring(countryIdx)
        } else {
            dynamicHeader + amountTag
        }

        val payloadForCrc = bodyWithAmount + "6304"
        return payloadForCrc + crc16CcittFalse(payloadForCrc)
    }

    /**
     * Membaca teks payload QRIS dari gambar QRIS yang diunggah pemilik.
     */
    fun decodeQrFromBitmap(bitmap: Bitmap): String? {
        return runCatching {
            val maxDim = 900
            val scaled = if (bitmap.width > maxDim || bitmap.height > maxDim) {
                val ratio = minOf(maxDim.toFloat() / bitmap.width, maxDim.toFloat() / bitmap.height)
                Bitmap.createScaledBitmap(
                    bitmap,
                    (bitmap.width * ratio).toInt().coerceAtLeast(1),
                    (bitmap.height * ratio).toInt().coerceAtLeast(1),
                    true
                )
            } else bitmap

            val width = scaled.width
            val height = scaled.height
            val pixels = IntArray(width * height)
            scaled.getPixels(pixels, 0, width, 0, 0, width, height)
            val source = RGBLuminanceSource(width, height, pixels)
            val binaryBitmap = BinaryBitmap(HybridBinarizer(source))
            val result = MultiFormatReader().decode(binaryBitmap)
            result.text?.takeIf { it.startsWith("000201") }
        }.getOrNull()
    }

    /**
     * Membuat gambar QR Code (Bitmap) dari string QRIS Dinamis.
     */
    fun generateQrBitmap(payload: String, sizePx: Int = 512): Bitmap? {
        return runCatching {
            val matrix = QRCodeWriter().encode(payload, BarcodeFormat.QR_CODE, sizePx, sizePx)
            val bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
            for (x in 0 until sizePx) {
                for (y in 0 until sizePx) {
                    bmp.setPixel(x, y, if (matrix[x, y]) Color.BLACK else Color.WHITE)
                }
            }
            bmp
        }.getOrNull()
    }
}
