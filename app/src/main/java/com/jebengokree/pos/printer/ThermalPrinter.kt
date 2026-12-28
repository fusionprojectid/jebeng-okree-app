package com.jebengokree.pos.printer

import android.Manifest
import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothManager
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Color as AndroidColor
import android.os.Build
import androidx.core.content.ContextCompat
import java.io.ByteArrayOutputStream
import java.util.UUID

enum class PaperWidth(val charsPerLine: Int) {
    MM_58(32),
    MM_80(48)
}

data class CashDrawerConfig(
    val pin: Int = 0,          // 0 = pin 2, 1 = pin 5
    val pulseOnMs: Int = 100,  // t1 = pulseOnMs / 2
    val pulseOffMs: Int = 100  // t2 = pulseOffMs / 2
) {
    fun toEscPosCommand(): ByteArray {
        val m = if (pin == 1) 1 else 0
        val t1 = (pulseOnMs / 2).coerceIn(1, 255)
        val t2 = (pulseOffMs / 2).coerceIn(1, 255)
        return byteArrayOf(0x1B, 0x70, m.toByte(), t1.toByte(), t2.toByte())
    }
}

object CashDrawerPolicy {
    fun shouldAutoOpenDrawer(
        isCashPayment: Boolean,
        isNewPaymentRecorded: Boolean,
        isReprint: Boolean
    ): Boolean {
        return isCashPayment && isNewPaymentRecorded && !isReprint
    }
}

interface ThermalPrinterService {
    fun getPairedPrinters(context: Context): List<Pair<String, String>>
    suspend fun testConnection(context: Context, macAddress: String): Result<String>
    suspend fun printBytes(context: Context, macAddress: String, payload: ByteArray): Result<Unit>
}

class EscPosBluetoothPrinter : ThermalPrinterService {
    private val sppUuid: UUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB")

    private fun hasBluetoothConnectPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.BLUETOOTH_CONNECT
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    // Izin BLUETOOTH_CONNECT diperiksa lewat hasBluetoothConnectPermission() sebelum pemanggilan.
    @SuppressLint("MissingPermission")
    override fun getPairedPrinters(context: Context): List<Pair<String, String>> {
        if (!hasBluetoothConnectPermission(context)) return emptyList()
        val manager = context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
        val adapter: BluetoothAdapter = manager?.adapter ?: return emptyList()
        if (!adapter.isEnabled) return emptyList()
        return adapter.bondedDevices.orEmpty().map { device ->
            (device.name ?: "Printer Tanpa Nama") to device.address
        }
    }

    @SuppressLint("MissingPermission")
    override suspend fun testConnection(context: Context, macAddress: String): Result<String> {
        if (!hasBluetoothConnectPermission(context)) {
            return Result.failure(SecurityException("Izin BLUETOOTH_CONNECT belum diberikan"))
        }
        return runCatching {
            val manager = context.getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager
            val device = manager.adapter.getRemoteDevice(macAddress)
            device.createRfcommSocketToServiceRecord(sppUuid).use { socket ->
                socket.connect()
                "Terhubung ke ${device.name ?: macAddress}"
            }
        }
    }

    @SuppressLint("MissingPermission")
    override suspend fun printBytes(context: Context, macAddress: String, payload: ByteArray): Result<Unit> {
        if (!hasBluetoothConnectPermission(context)) {
            return Result.failure(SecurityException("Izin BLUETOOTH_CONNECT belum diberikan"))
        }
        return runCatching {
            val manager = context.getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager
            val device = manager.adapter.getRemoteDevice(macAddress)
            device.createRfcommSocketToServiceRecord(sppUuid).use { socket ->
                socket.connect()
                socket.outputStream.use { out ->
                    val chunkSize = 128
                    var offset = 0
                    while (offset < payload.size) {
                        val len = minOf(chunkSize, payload.size - offset)
                        out.write(payload, offset, len)
                        out.flush()
                        offset += len
                        if (offset < payload.size) {
                            Thread.sleep(50)
                        }
                    }
                    out.flush()
                    Thread.sleep(800)
                }
            }
        }
    }
}

object EscPosReceiptBuilder {
    /**
     * Mengonversi Bitmap logo menjadi perintah ESC/POS raster monochrome (GS v 0)
     * agar logo Warung Jebeng Okree tercetak di tengah atas struk thermal.
     */
    fun bitmapToEscPosRaster(source: Bitmap, targetWidthPx: Int = 240): ByteArray {
        val ratio = source.height.toFloat() / source.width.toFloat()
        val width = (targetWidthPx / 8) * 8
        val height = (width * ratio).toInt().coerceAtLeast(8)
        val scaled = Bitmap.createScaledBitmap(source, width, height, true)

        val widthBytes = width / 8
        val out = ByteArrayOutputStream()
        out.write(byteArrayOf(0x1B, 0x61, 0x01)) // ESC a 1 (Center)
        out.write(byteArrayOf(0x1D, 0x76, 0x30, 0x00, (widthBytes and 0xFF).toByte(), ((widthBytes shr 8) and 0xFF).toByte(), (height and 0xFF).toByte(), ((height shr 8) and 0xFF).toByte()))

        for (y in 0 until height) {
            for (xByte in 0 until widthBytes) {
                var b = 0
                for (bit in 0 until 8) {
                    val px = scaled.getPixel(xByte * 8 + bit, y)
                    val gray = (AndroidColor.red(px) * 0.3 + AndroidColor.green(px) * 0.59 + AndroidColor.blue(px) * 0.11)
                    if (AndroidColor.alpha(px) > 128 && gray < 150) {
                        b = b or (1 shl (7 - bit))
                    }
                }
                out.write(b)
            }
        }
        out.write("\n".toByteArray(Charsets.UTF_8))
        return out.toByteArray()
    }

    fun buildInitAndText(
        lines: List<String>,
        logoBitmap: Bitmap? = null,
        drawerConfig: CashDrawerConfig? = null,
        footerMeta: String? = null,
        storeName: String = "Warung Jebeng Okree",
        storeAddress: String = "Jl. Anusopati 28, Banyuwangi",
        storeWhatsApp: String = "WhatsApp: +62812-5245-4186",
        socialLines: List<String> = emptyList(),
        waLineBitmap: Bitmap? = null,
        socialFooterBitmap: Bitmap? = null,
        isKitchenTicket: Boolean = false
    ): ByteArray {
        val out = ByteArrayOutputStream()
        out.write(byteArrayOf(0x1B, 0x40)) // ESC @ Init
        if (logoBitmap != null) {
            out.write(bitmapToEscPosRaster(logoBitmap))
        }
        out.write(byteArrayOf(0x1B, 0x61, 0x01)) // Center
        if (!isKitchenTicket) {
            out.write(byteArrayOf(0x1B, 0x45, 0x01)) // Bold ON
            out.write("$storeName\n".toByteArray(Charsets.UTF_8))
            out.write(byteArrayOf(0x1B, 0x45, 0x00)) // Bold OFF
            wrapText(storeAddress, PaperWidth.MM_58.charsPerLine).forEach { addrLine ->
                out.write("$addrLine\n".toByteArray(Charsets.UTF_8))
            }
            if (waLineBitmap != null) {
                out.write(bitmapToEscPosRaster(waLineBitmap, targetWidthPx = 384))
            } else {
                out.write("$storeWhatsApp\n".toByteArray(Charsets.UTF_8))
            }
            out.write("--------------------------------\n".toByteArray(Charsets.UTF_8))
        }
        out.write(byteArrayOf(0x1B, 0x61, 0x00)) // Left
        for (line in lines) {
            wrapText(line, PaperWidth.MM_58.charsPerLine).forEach { wrapped ->
                out.write((wrapped + "\n").toByteArray(Charsets.UTF_8))
            }
        }
        if (!isKitchenTicket) {
            out.write(byteArrayOf(0x1B, 0x61, 0x01)) // Center footer
            out.write("--------------------------------\n".toByteArray(Charsets.UTF_8))
            out.write("Terima kasih telah berkunjung ke\n$storeName!\n".toByteArray(Charsets.UTF_8))
            if (socialFooterBitmap != null) {
                out.write(bitmapToEscPosRaster(socialFooterBitmap, targetWidthPx = 384))
            } else {
                socialLines.forEach { s ->
                    out.write("$s\n".toByteArray(Charsets.UTF_8))
                }
            }
            if (!footerMeta.isNullOrBlank()) {
                out.write((footerMeta + "\n").toByteArray(Charsets.UTF_8))
            }
        }
        out.write("\n\n".toByteArray(Charsets.UTF_8))
        out.write(byteArrayOf(0x1B, 0x64, 0x02)) // ESC d 2 (feed pas melewati pemotong kertas)
        if (drawerConfig != null) {
            out.write(drawerConfig.toEscPosCommand())
            out.write(CashDrawerConfig(pin = if (drawerConfig.pin == 0) 1 else 0, pulseOnMs = drawerConfig.pulseOnMs, pulseOffMs = drawerConfig.pulseOffMs).toEscPosCommand())
        }
        return out.toByteArray()
    }

    /**
     * Memotong baris untuk semua kalimat panjang agar tidak memutus kata di tengah.
     * Prioritas pemenggalan:
     * 1. Setelah tanda baca (, . ; : ! ?) yang diikuti spasi,
     * 2. Jika tidak ada, di batas spasi antar kata.
     */
    fun wrapText(text: String, maxChars: Int = PaperWidth.MM_58.charsPerLine): List<String> {
        val trimmed = text.trim()
        if (trimmed.length <= maxChars) return listOf(trimmed)
        val result = mutableListOf<String>()
        var remaining = trimmed
        val punctuations = setOf(',', '.', ';', ':', '!', '?')

        while (remaining.length > maxChars) {
            val window = remaining.substring(0, maxChars)
            // 1. Cari pemenggalan terakhir setelah tanda baca (mis. ", " atau ". ")
            var breakIdx = -1
            for (i in window.length - 1 downTo 1) {
                if (window[i] == ' ' && window[i - 1] in punctuations) {
                    breakIdx = i
                    break
                }
            }
            // 2. Fallback: cari spasi terakhir
            if (breakIdx == -1) {
                breakIdx = window.lastIndexOf(' ')
            }
            // 3. Fallback terakhir jika satu kata > maxChars
            if (breakIdx <= 0) {
                breakIdx = maxChars
            }
            result.add(remaining.substring(0, breakIdx).trimEnd())
            remaining = remaining.substring(breakIdx).trimStart()
        }
        if (remaining.isNotEmpty()) result.add(remaining)
        return result
    }

    fun formatColumns(left: String, right: String, paperWidth: PaperWidth): String {
        val width = paperWidth.charsPerLine
        val space = (width - left.length - right.length).coerceAtLeast(1)
        return left + " ".repeat(space) + right
    }
}
