package com.jebengokree.pos.util

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import java.text.NumberFormat
import java.util.Locale

object Formatters {
    private val idLocale = Locale("id", "ID")

    fun formatRupiah(amount: Long): String {
        val nf = NumberFormat.getIntegerInstance(idLocale)
        return "Rp ${nf.format(amount)}"
    }

    fun formatDigitsWithDots(digits: String): String {
        val clean = digits.filter { it.isDigit() }
        if (clean.isEmpty()) return ""
        val num = clean.toLongOrNull() ?: return clean
        return NumberFormat.getIntegerInstance(idLocale).format(num)
    }
}

/**
 * VisualTransformation untuk menampilkan titik ribuan otomatis saat kasir mengetik nominal
 * (misal "60000" tampil sebagai "60.000"), sementara nilai mentah tetap angka murni.
 */
object ThousandSeparatorTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val original = text.text
        val formatted = Formatters.formatDigitsWithDots(original)
        val mapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int = formatted.length
            override fun transformedToOriginal(offset: Int): Int = original.length
        }
        return TransformedText(AnnotatedString(formatted), mapping)
    }
}
