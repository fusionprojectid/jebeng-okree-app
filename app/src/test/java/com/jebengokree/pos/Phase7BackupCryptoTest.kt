package com.jebengokree.pos

import com.jebengokree.pos.backup.BackupCrypto
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Test
import javax.crypto.AEADBadTagException

class Phase7BackupCryptoTest {

    @Test
    fun encryptAndDecrypt_worksAcrossDevicesWithSamePassphrase() {
        val original = "jebeng_okree_pos_db_payload".toByteArray()
        val checksumBefore = BackupCrypto.sha256Hex(original)

        val encrypted = BackupCrypto.encrypt(original, "RahasiaWarung2026")
        val decrypted = BackupCrypto.decrypt(encrypted, "RahasiaWarung2026")
        val checksumAfter = BackupCrypto.sha256Hex(decrypted)

        assertArrayEquals(original, decrypted)
        assertEquals(checksumBefore, checksumAfter)
    }

    @Test(expected = AEADBadTagException::class)
    fun decrypt_withWrongPassphrase_throwsException() {
        val encrypted = BackupCrypto.encrypt("data".toByteArray(), "PassBenar123")
        BackupCrypto.decrypt(encrypted, "PassSalah999")
    }
}
