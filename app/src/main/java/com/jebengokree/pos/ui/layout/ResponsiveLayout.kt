package com.jebengokree.pos.ui.layout

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.width
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Menyimpan state transaksi aktif di ViewModel agar tidak hilang saat rotasi layar
 * (portrait <-> landscape).
 */
class PosSessionStateViewModel : ViewModel() {
    private val _activeTableLabel = MutableStateFlow<String?>(null)
    val activeTableLabel: StateFlow<String?> = _activeTableLabel.asStateFlow()

    private val _customerName = MutableStateFlow("")
    val customerName: StateFlow<String> = _customerName.asStateFlow()

    fun setActiveTable(label: String?) {
        _activeTableLabel.value = label
    }

    fun setCustomerName(name: String) {
        _customerName.value = name
    }
}

/**
 * Container responsif:
 * - Tablet (lebar >= 600.dp): Panel ganda (daftar utama di kiri, detail/keranjang di kanan).
 * - Smartphone (lebar < 600.dp): Panel tunggal.
 */
@Composable
fun ResponsiveTwoPaneLayout(
    showDetailOnPhone: Boolean,
    primaryPane: @Composable () -> Unit,
    detailPane: @Composable () -> Unit
) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isTablet = maxWidth >= 600.dp
        if (isTablet) {
            Row(modifier = Modifier.fillMaxSize()) {
                androidx.compose.foundation.layout.Box(
                    modifier = Modifier.weight(1.2f).fillMaxHeight()
                ) {
                    primaryPane()
                }
                VerticalDivider(modifier = Modifier.width(1.dp).fillMaxHeight())
                androidx.compose.foundation.layout.Box(
                    modifier = Modifier.weight(1f).fillMaxHeight()
                ) {
                    detailPane()
                }
            }
        } else {
            if (showDetailOnPhone) {
                detailPane()
            } else {
                primaryPane()
            }
        }
    }
}
