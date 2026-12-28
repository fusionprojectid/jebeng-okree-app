package com.jebengokree.pos.util

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import com.jebengokree.pos.R
import com.jebengokree.pos.ui.components.StoreInfo
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class ReceiptItemLine(
    val name: String,
    val qty: Int,
    val unitPrice: Long,
    val subtotal: Long
)

data class ReceiptData(
    val orderNumber: String,
    val title: String,
    val lines: List<Pair<String, String>> = emptyList(),
    val itemLines: List<ReceiptItemLine> = emptyList(),
    val total: Long,
    val paid: Long,
    val changeOrRemainingLabel: String,
    val changeOrRemainingAmount: Long,
    val cashierName: String = "Kasir",
    val paymentMethod: String = "Tunai",
    val tableNumber: String? = null,
    val customerName: String? = null,
    val customerPhone: String? = null,
    val deliveryAddress: String? = null,
    val shippingFee: Long? = null
)

object ReceiptShareHelper {
    private fun calculateReceiptDimensions(data: ReceiptData): Pair<Int, Int> {
        val pageWidth = 280
        var extraMetaLines = 0
        if (data.title.contains("\n")) extraMetaLines++
        if (!data.tableNumber.isNullOrBlank()) extraMetaLines++
        if (!data.customerName.isNullOrBlank()) extraMetaLines++
        if (!data.customerPhone.isNullOrBlank()) extraMetaLines++
        if (!data.deliveryAddress.isNullOrBlank()) extraMetaLines++
        val shippingLine = if (data.shippingFee != null && data.shippingFee > 0L) 1 else 0
        val itemsHeight = if (data.itemLines.isNotEmpty()) data.itemLines.size * 32 else data.lines.size * 18
        val pageHeight = 490 + (extraMetaLines * 14) + itemsHeight + (shippingLine * 16)
        return pageWidth to pageHeight
    }

    private fun drawReceiptToCanvas(context: Context, canvas: Canvas, data: ReceiptData, pageWidth: Int) {
        val centerBold = Paint(Paint.ANTI_ALIAS_FLAG).apply { textSize = 12f; isFakeBoldText = true; textAlign = Paint.Align.CENTER; color = Color.BLACK }
        val centerBody = Paint(Paint.ANTI_ALIAS_FLAG).apply { textSize = 9.5f; textAlign = Paint.Align.CENTER; color = Color.BLACK }
        val leftBody = Paint(Paint.ANTI_ALIAS_FLAG).apply { textSize = 9.5f; textAlign = Paint.Align.LEFT; color = Color.BLACK }
        val rightBody = Paint(Paint.ANTI_ALIAS_FLAG).apply { textSize = 9.5f; textAlign = Paint.Align.RIGHT; color = Color.BLACK }
        val leftTotal = Paint(Paint.ANTI_ALIAS_FLAG).apply { textSize = 13f; isFakeBoldText = true; textAlign = Paint.Align.LEFT; color = Color.BLACK }
        val rightTotal = Paint(Paint.ANTI_ALIAS_FLAG).apply { textSize = 13f; isFakeBoldText = true; textAlign = Paint.Align.RIGHT; color = Color.BLACK }
        val dashPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.DKGRAY
            strokeWidth = 1f
            pathEffect = DashPathEffect(floatArrayOf(4f, 3f), 0f)
        }

        val cx = pageWidth / 2f
        val leftX = 16f
        val rightX = pageWidth - 16f
        var y = 18f

        // 1. Logo monokrom khusus struk di tengah atas
        val rawLogo = BitmapFactory.decodeResource(context.resources, R.drawable.jop_receipt_logo)
        if (rawLogo != null) {
            val logoSize = 116
            val dst = Rect((pageWidth - logoSize) / 2, y.toInt(), (pageWidth + logoSize) / 2, (y + logoSize).toInt())
            canvas.drawBitmap(rawLogo, null, dst, null)
            y += logoSize + 14f
        }

        // 2. Nama Warung, Alamat, & WhatsApp (rata tengah — mengikuti data warung tersimpan)
        val storeName = StoreInfo.getName(context)
        val storeAddress = StoreInfo.getAddress(context)
        val storeWa = StoreInfo.getWhatsApp(context)
        canvas.drawText(storeName, cx, y, centerBold); y += 14f
        canvas.drawText(storeAddress, cx, y, centerBody); y += 12f
        drawCenteredIconText(context, canvas, cx, y, "WA", storeWa, leftBody); y += 12f
        canvas.drawLine(leftX, y, rightX, y, dashPaint); y += 14f

        // 3. Meja & Pelanggan (plus Telp/Alamat jika katering)
        if (!data.tableNumber.isNullOrBlank()) {
            val cleanTable = data.tableNumber.removePrefix("Meja ").trim()
            canvas.drawText("Meja: $cleanTable", leftX, y, leftBody); y += 13f
        }
        if (!data.customerName.isNullOrBlank()) {
            canvas.drawText("Pelanggan: ${data.customerName}", leftX, y, leftBody); y += 13f
        }
        if (!data.customerPhone.isNullOrBlank()) {
            canvas.drawText("Telp: ${data.customerPhone}", leftX, y, leftBody); y += 13f
        }
        if (!data.deliveryAddress.isNullOrBlank()) {
            canvas.drawText("Alamat: ${data.deliveryAddress}", leftX, y, leftBody); y += 13f
        }
        y += 2f
        canvas.drawLine(leftX, y, rightX, y, dashPaint); y += 14f

        // 4. Tanggal/Jam, Nomor Struk, Order ID, Kasir, & Jenis
        val timestamp = SimpleDateFormat("dd/MM/yy HH:mm", Locale("id", "ID")).format(Date())
        canvas.drawText("Tanggal/Jam: $timestamp", leftX, y, leftBody); y += 13f
        canvas.drawText("Nomor Struk: #${data.orderNumber.takeLast(8)}", leftX, y, leftBody); y += 13f
        canvas.drawText("Order ID: ${data.orderNumber}", leftX, y, leftBody); y += 13f
        canvas.drawText("Kasir: ${data.cashierName}", leftX, y, leftBody); y += 13f
        val titleParts = data.title.split("\n")
        canvas.drawText("Jenis: ${titleParts.first()}", leftX, y, leftBody); y += 13f
        titleParts.drop(1).forEach { sub ->
            canvas.drawText(sub, leftX, y, leftBody); y += 13f
        }
        y += 4f
        canvas.drawLine(leftX, y, rightX, y, dashPaint); y += 14f

        // 4. Daftar Item (2 baris: Nama Menu di atas, "qty x harga_satuan" kiri & subtotal kanan)
        if (data.itemLines.isNotEmpty()) {
            for (item in data.itemLines) {
                canvas.drawText(item.name, leftX, y, leftBody); y += 13f
                canvas.drawText("${item.qty} x ${Formatters.formatRupiah(item.unitPrice)}", leftX, y, leftBody)
                canvas.drawText(Formatters.formatRupiah(item.subtotal), rightX, y, rightBody)
                y += 17f
            }
        } else {
            for ((left, right) in data.lines) {
                canvas.drawText(left, leftX, y, leftBody)
                canvas.drawText(right, rightX, y, rightBody)
                y += 16f
            }
        }
        if (data.shippingFee != null && data.shippingFee > 0L) {
            canvas.drawText("Ongkos Kirim", leftX, y, leftBody)
            canvas.drawText(Formatters.formatRupiah(data.shippingFee), rightX, y, rightBody)
            y += 16f
        }

        y += 2f
        canvas.drawLine(leftX, y, rightX, y, dashPaint); y += 18f

        // 5. Total (Bold besar) & Metode Bayar
        canvas.drawText("Total", leftX, y, leftTotal)
        canvas.drawText(Formatters.formatRupiah(data.total), rightX, y, rightTotal); y += 18f

        canvas.drawText(data.paymentMethod, leftX, y, leftBody)
        canvas.drawText(Formatters.formatRupiah(data.paid), rightX, y, rightBody); y += 14f

        canvas.drawText(data.changeOrRemainingLabel, leftX, y, leftBody)
        canvas.drawText(Formatters.formatRupiah(data.changeOrRemainingAmount), rightX, y, rightBody); y += 10f

        canvas.drawLine(leftX, y, rightX, y, dashPaint); y += 16f

        // 6. Footer (rata tengah) + Media Sosial 3 kolom per baris di bagian paling bawah (jika diisi)
        canvas.drawText("Terima kasih telah berkunjung ke", cx, y, centerBody); y += 13f
        canvas.drawText("${storeName}!", cx, y, centerBold); y += 16f
        val socialPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { textSize = 7.5f; textAlign = Paint.Align.LEFT; color = Color.BLACK }
        val socialEntries = StoreInfo.getSocialEntries(context)
        socialEntries.chunked(3).forEach { rowItems ->
            drawCenteredSocialRow(context, canvas, cx, y, rowItems, socialPaint)
            y += 13f
        }
    }

    private fun drawCenteredSocialRow(
        context: Context,
        canvas: Canvas,
        cx: Float,
        baselineY: Float,
        items: List<Pair<String, String>>,
        textPaint: Paint
    ) {
        val iconSize = 8.5f
        val iconGap = 2.5f
        val sep = " | "
        val sepWidth = textPaint.measureText(sep)
        var totalWidth = 0f
        items.forEachIndexed { idx, (_, handle) ->
            totalWidth += iconSize + iconGap + textPaint.measureText(handle)
            if (idx < items.lastIndex) totalWidth += sepWidth
        }
        var curX = cx - totalWidth / 2f
        val topY = baselineY - iconSize + 1.5f
        items.forEachIndexed { idx, (platform, handle) ->
            val resId = when (platform) {
                "WA" -> R.drawable.ic_social_wa
                "IG" -> R.drawable.ic_social_ig
                "FB" -> R.drawable.ic_social_fb
                "YT" -> R.drawable.ic_social_yt
                "TT" -> R.drawable.ic_social_tt
                else -> null
            }
            val bmp = resId?.let { BitmapFactory.decodeResource(context.resources, it) }
            if (bmp != null) {
                val dst = Rect(curX.toInt(), topY.toInt(), (curX + iconSize).toInt(), (topY + iconSize).toInt())
                canvas.drawBitmap(bmp, null, dst, null)
                bmp.recycle()
            } else {
                canvas.drawText(if (platform == "X") "𝕏" else "🌐", curX, baselineY, textPaint)
            }
            curX += iconSize + iconGap
            canvas.drawText(handle, curX, baselineY, textPaint)
            curX += textPaint.measureText(handle)
            if (idx < items.lastIndex) {
                canvas.drawText(sep, curX, baselineY, textPaint)
                curX += sepWidth
            }
        }
    }

    private fun drawCenteredIconText(context: Context, canvas: Canvas, cx: Float, baselineY: Float, iconType: String, text: String, textPaint: Paint) {
        val iconSize = 11f
        val gap = 4f
        val textWidth = textPaint.measureText(text)
        val totalWidth = iconSize + gap + textWidth
        val startX = cx - totalWidth / 2f
        val topY = baselineY - iconSize + 2f
        val resId = when (iconType) {
            "WA" -> R.drawable.ic_social_wa
            "IG" -> R.drawable.ic_social_ig
            "FB" -> R.drawable.ic_social_fb
            "YT" -> R.drawable.ic_social_yt
            "TT" -> R.drawable.ic_social_tt
            else -> null
        }
        val bmp = resId?.let { BitmapFactory.decodeResource(context.resources, it) }
        if (bmp != null) {
            val dst = Rect(startX.toInt(), topY.toInt(), (startX + iconSize).toInt(), (topY + iconSize).toInt())
            canvas.drawBitmap(bmp, null, dst, null)
            bmp.recycle()
        }
        canvas.drawText(text, startX + iconSize + gap, baselineY, textPaint)
    }

    fun generateReceiptPdf(context: Context, data: ReceiptData): File {
        val dir = File(context.cacheDir, "receipts").apply { mkdirs() }
        val file = File(dir, "${data.orderNumber}.pdf")
        val (pageWidth, pageHeight) = calculateReceiptDimensions(data)
        val doc = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 1).create()
        val page = doc.startPage(pageInfo)
        drawReceiptToCanvas(context, page.canvas, data, pageWidth)
        doc.finishPage(page)
        FileOutputStream(file).use { doc.writeTo(it) }
        doc.close()
        return file
    }

    fun generateReceiptImage(context: Context, data: ReceiptData): File {
        val dir = File(context.cacheDir, "receipts").apply { mkdirs() }
        val file = File(dir, "${data.orderNumber}.png")
        val (pageWidth, pageHeight) = calculateReceiptDimensions(data)
        val scale = 2
        val bitmap = Bitmap.createBitmap(pageWidth * scale, pageHeight * scale, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawColor(Color.WHITE)
        canvas.scale(scale.toFloat(), scale.toFloat())
        drawReceiptToCanvas(context, canvas, data, pageWidth)
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
        bitmap.recycle()
        return file
    }

    fun shareImageFile(context: Context, imageFile: File, preferWhatsApp: Boolean = true) {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", imageFile)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            if (preferWhatsApp) {
                setPackage("com.whatsapp")
            }
        }
        try {
            context.startActivity(if (preferWhatsApp) intent else Intent.createChooser(intent, "Bagikan Gambar Nota"))
        } catch (_: Exception) {
            intent.setPackage(null)
            context.startActivity(Intent.createChooser(intent, "Bagikan Gambar Nota"))
        }
    }

    fun sharePdfFile(context: Context, pdfFile: File, preferWhatsApp: Boolean = false) {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", pdfFile)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            if (preferWhatsApp) {
                setPackage("com.whatsapp")
            }
        }
        try {
            context.startActivity(if (preferWhatsApp) intent else Intent.createChooser(intent, "Bagikan Nota PDF"))
        } catch (_: Exception) {
            intent.setPackage(null)
            context.startActivity(Intent.createChooser(intent, "Bagikan Nota PDF"))
        }
    }

    fun shareTextToWhatsApp(context: Context, data: ReceiptData) {
        // Kirim gambar PNG ber-logo langsung ke WhatsApp agar langsung tampil di chat pelanggan
        val imageFile = generateReceiptImage(context, data)
        shareImageFile(context, imageFile, preferWhatsApp = true)
    }

    fun exportCsvAndShare(context: Context, fileName: String, csvContent: String) {
        val dir = File(context.cacheDir, "exports").apply { mkdirs() }
        val file = File(dir, fileName)
        file.writeText(csvContent, Charsets.UTF_8)
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/csv"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Ekspor Laporan (Excel/CSV)"))
    }
}
