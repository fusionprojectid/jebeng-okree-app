package com.jebengokree.pos.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.jebengokree.pos.ui.theme.JopOutline

@Composable
fun PinPad(
    pin: String,
    maxLength: Int = 6,
    isLoading: Boolean = false,
    onDigit: (String) -> Unit,
    onBackspace: () -> Unit,
    onSubmit: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Indikator titik PIN
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            repeat(maxLength) { idx ->
                val filled = idx < pin.length
                Box(
                    modifier = Modifier
                        .size(14.dp)
                        .clip(CircleShape)
                        .background(
                            if (filled) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.outlineVariant
                        )
                )
            }
        }
        Spacer(modifier = Modifier.height(16.dp))

        val rows = listOf(
            listOf("1", "2", "3"),
            listOf("4", "5", "6"),
            listOf("7", "8", "9"),
            listOf("⌫", "0", "OK")
        )
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            rows.forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    row.forEach { key ->
                        when (key) {
                            "OK" -> Button(
                                onClick = onSubmit,
                                enabled = !isLoading,
                                modifier = Modifier.weight(1f).height(54.dp),
                                shape = MaterialTheme.shapes.medium
                            ) {
                                Text(if (isLoading) "..." else "Masuk", fontWeight = FontWeight.Bold)
                            }
                            "⌫" -> OutlinedButton(
                                onClick = onBackspace,
                                enabled = !isLoading && pin.isNotEmpty(),
                                modifier = Modifier.weight(1f).height(54.dp),
                                border = BorderStroke(1.dp, JopOutline),
                                shape = MaterialTheme.shapes.medium
                            ) {
                                Text("Hapus")
                            }
                            else -> OutlinedButton(
                                onClick = { if (pin.length < maxLength) onDigit(key) },
                                enabled = !isLoading,
                                modifier = Modifier.weight(1f).height(54.dp),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = MaterialTheme.colorScheme.surface
                                ),
                                border = BorderStroke(1.dp, JopOutline),
                                shape = MaterialTheme.shapes.medium
                            ) {
                                Text(key, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
        }
    }
}
