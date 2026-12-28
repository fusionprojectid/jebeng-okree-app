package com.jebengokree.pos

import com.jebengokree.pos.printer.CashDrawerConfig
import com.jebengokree.pos.printer.CashDrawerPolicy
import com.jebengokree.pos.printer.EscPosReceiptBuilder
import com.jebengokree.pos.printer.PaperWidth
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class Phase6PrinterDrawerRuleTest {

    @Test
    fun drawerOpensOnlyOnNewCashPayment() {
        assertTrue(CashDrawerPolicy.shouldAutoOpenDrawer(isCashPayment = true, isNewPaymentRecorded = true, isReprint = false))
        assertFalse(CashDrawerPolicy.shouldAutoOpenDrawer(isCashPayment = true, isNewPaymentRecorded = true, isReprint = true))
        assertFalse(CashDrawerPolicy.shouldAutoOpenDrawer(isCashPayment = false, isNewPaymentRecorded = true, isReprint = false))
        assertFalse(CashDrawerPolicy.shouldAutoOpenDrawer(isCashPayment = true, isNewPaymentRecorded = false, isReprint = false))
    }

    @Test
    fun drawerEscPosCommand_encodesPinAndPulse() {
        val cmd = CashDrawerConfig(pin = 0, pulseOnMs = 100, pulseOffMs = 200).toEscPosCommand()
        assertEquals(5, cmd.size)
        assertEquals(0x1B.toByte(), cmd[0])
        assertEquals(0x70.toByte(), cmd[1])
        assertEquals(0.toByte(), cmd[2])
        assertEquals(50.toByte(), cmd[3])
        assertEquals(100.toByte(), cmd[4])
    }

    @Test
    fun receiptColumnFormat_respectsPaperWidth() {
        val line58 = EscPosReceiptBuilder.formatColumns("Total", "Rp50.000", PaperWidth.MM_58)
        val line80 = EscPosReceiptBuilder.formatColumns("Total", "Rp50.000", PaperWidth.MM_80)
        assertEquals(32, line58.length)
        assertEquals(48, line80.length)
    }
}
