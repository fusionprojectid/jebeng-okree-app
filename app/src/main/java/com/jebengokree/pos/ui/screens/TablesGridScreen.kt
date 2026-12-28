package com.jebengokree.pos.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.jebengokree.pos.data.local.entity.TableEntity
import com.jebengokree.pos.ui.components.JopBottomSheetPopup
import com.jebengokree.pos.ui.components.TableIllustrationThumb
import com.jebengokree.pos.ui.theme.JopStatusAvailable
import com.jebengokree.pos.ui.theme.JopStatusAvailableBorder
import com.jebengokree.pos.ui.theme.JopStatusAvailableText
import com.jebengokree.pos.ui.theme.JopStatusInactive
import com.jebengokree.pos.ui.theme.JopStatusInactiveBorder
import com.jebengokree.pos.ui.theme.JopStatusInactiveText
import com.jebengokree.pos.ui.theme.JopStatusOccupied
import com.jebengokree.pos.ui.theme.JopStatusOccupiedBorder
import com.jebengokree.pos.ui.theme.JopStatusOccupiedText
import com.jebengokree.pos.ui.theme.JopStatusWaitingPayment
import com.jebengokree.pos.ui.theme.JopStatusWaitingPaymentBorder
import com.jebengokree.pos.ui.theme.JopStatusWaitingPaymentText

@Composable
fun TablesGridScreen(
    tables: List<TableEntity>,
    onSelectTable: (TableEntity) -> Unit,
    onCreateTakeaway: () -> Unit,
    onAddTable: () -> Unit,
    onDeleteTable: (TableEntity) -> Unit
) {
    var tablePendingDelete by remember { mutableStateOf<TableEntity?>(null) }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Daftar Meja", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                androidx.compose.material3.OutlinedButton(onClick = onAddTable) {
                    Text("+ Meja")
                }
                Button(onClick = onCreateTakeaway) {
                    Text("Dibungkus")
                }
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 115.dp),
            contentPadding = PaddingValues(2.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(tables, key = { it.id }) { table ->
                val (bg, border, fg, label, icon) = when (table.status) {
                    "AVAILABLE" -> Tuple5(JopStatusAvailable, JopStatusAvailableBorder, JopStatusAvailableText, "Tersedia", Icons.Default.CheckCircle)
                    "OCCUPIED" -> Tuple5(JopStatusOccupied, JopStatusOccupiedBorder, JopStatusOccupiedText, "Terisi", Icons.Default.Restaurant)
                    "WAITING_PAYMENT" -> Tuple5(JopStatusWaitingPayment, JopStatusWaitingPaymentBorder, JopStatusWaitingPaymentText, "Bayar", Icons.Default.Payments)
                    else -> Tuple5(JopStatusInactive, JopStatusInactiveBorder, JopStatusInactiveText, "Nonaktif", Icons.Default.Block)
                }
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(enabled = table.status != "INACTIVE") { onSelectTable(table) },
                    colors = CardDefaults.cardColors(containerColor = bg),
                    border = BorderStroke(1.5.dp, border),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(icon, contentDescription = label, tint = fg, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.size(4.dp))
                                Text(label, style = MaterialTheme.typography.labelSmall, color = fg)
                            }
                            if (table.status == "AVAILABLE" && table.activeSessionId == null) {
                                IconButton(
                                    onClick = { tablePendingDelete = table },
                                    modifier = Modifier.size(26.dp)
                                ) {
                                    Icon(
                                        Icons.Default.DeleteOutline,
                                        contentDescription = "Hapus ${table.tableNumber}",
                                        tint = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        TableIllustrationThumb(tableNumber = table.tableNumber, accentColor = fg)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(table.tableNumber, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = fg)
                    }
                }
            }
        }
    }

    tablePendingDelete?.let { target ->
        JopBottomSheetPopup(
            onDismiss = { tablePendingDelete = null }
        ) {
            Text(
                text = "Hapus Meja?",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Yakin ingin menghapus ${target.tableNumber}? Meja yang dihapus dapat ditambahkan kembali kapan saja.",
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(modifier = Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = { tablePendingDelete = null },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Batal")
                }
                Button(
                    onClick = {
                        onDeleteTable(target)
                        tablePendingDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Hapus")
                }
            }
        }
    }
}

private data class Tuple5<A, B, C, D, E>(val a: A, val b: B, val c: C, val d: D, val e: E)
