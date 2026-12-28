package com.jebengokree.pos.data.repository

import com.jebengokree.pos.data.local.dao.AuditLogDao
import com.jebengokree.pos.data.local.dao.UserDao
import com.jebengokree.pos.data.local.entity.AuditLogEntity
import com.jebengokree.pos.data.local.entity.UserEntity
import com.jebengokree.pos.domain.AccessControl
import com.jebengokree.pos.domain.SensitiveAction
import com.jebengokree.pos.domain.UserRole
import com.jebengokree.pos.util.SecurityUtils

sealed class LoginResult {
    data class Success(val user: UserEntity) : LoginResult()
    data class ValidationError(val message: String) : LoginResult()
    data class InvalidCredentials(val message: String) : LoginResult()
    data class Error(val message: String) : LoginResult()
}

class AuthRepository(
    private val userDao: UserDao,
    private val auditLogDao: AuditLogDao
) {
    suspend fun createInitialOwner(
        displayName: String,
        username: String,
        pin: String
    ): LoginResult {
        val cleanName = displayName.trim()
        val cleanUser = username.trim().lowercase()
        if (cleanName.isBlank()) return LoginResult.ValidationError("Nama lengkap wajib diisi")
        if (cleanUser.isBlank()) return LoginResult.ValidationError("Username wajib diisi")
        if (pin.length != 6 || !pin.all { it.isDigit() }) {
            return LoginResult.ValidationError("PIN harus 6 digit angka")
        }
        return runCatching {
            val user = UserEntity(
                username = cleanUser,
                pinHash = SecurityUtils.hashCredential(pin),
                role = UserRole.OWNER.name,
                displayName = cleanName
            )
            val id = userDao.insert(user)
            auditLogDao.insert(
                AuditLogEntity(
                    userId = id,
                    username = cleanUser,
                    action = "SETUP_WIZARD_OWNER",
                    details = "Akun Admin pertama dibuat melalui Setup Wizard"
                )
            )
            LoginResult.Success(user.copy(id = id))
        }.getOrElse { err ->
            LoginResult.Error(err.message ?: "Gagal membuat akun Admin")
        }
    }
    suspend fun ensureDefaultUsersSeeded() {
        // Akun default dihapus — akun Admin pertama dibuat manual melalui Setup Wizard saat instalasi baru.
        val legacyOwner = userDao.findByUsername("pemilik")
        if (legacyOwner != null && userDao.findByUsername("admin") == null) {
            userDao.update(legacyOwner.copy(username = "admin", displayName = "Yani"))
        }
        userDao.findByUsername("admin")?.let { adm ->
            if (adm.displayName in listOf("Admin", "Pemilik Warung", "Pemilik")) {
                userDao.update(adm.copy(displayName = "Yani"))
            }
        }
        if (userDao.countUsers() > 0) {
            // Migrasi aman PIN kasir lama (4 digit "1234") ke 6 digit "654321" jika masih default lama
            val existingCashier = userDao.findByUsername("kasir")
            if (existingCashier != null && SecurityUtils.verifyCredential("1234", existingCashier.pinHash)) {
                userDao.update(existingCashier.copy(pinHash = SecurityUtils.hashCredential("654321")))
            }
        }
    }

    suspend fun login(username: String, pin: String): LoginResult {
        val cleanUser = username.trim().lowercase()
        val cleanPin = pin.trim()

        if (cleanUser.isEmpty() || cleanPin.isEmpty()) {
            return LoginResult.ValidationError("Username dan PIN wajib diisi")
        }

        return try {
            val user = userDao.findByUsername(cleanUser)
            if (user != null && SecurityUtils.verifyCredential(cleanPin, user.pinHash)) {
                auditLogDao.insert(
                    AuditLogEntity(
                        userId = user.id,
                        username = user.username,
                        action = "LOGIN_SUCCESS",
                        details = "Login berhasil sebagai ${user.role}"
                    )
                )
                LoginResult.Success(user)
            } else {
                auditLogDao.insert(
                    AuditLogEntity(
                        userId = user?.id,
                        username = cleanUser,
                        action = "LOGIN_FAILED",
                        details = "Username atau PIN tidak cocok"
                    )
                )
                LoginResult.InvalidCredentials("Username atau PIN salah")
            }
        } catch (e: Exception) {
            LoginResult.Error("Terjadi kesalahan saat masuk. Silakan coba lagi.")
        }
    }

    suspend fun updateCashier(
        existing: UserEntity,
        newDisplayName: String,
        newPinOrBlank: String,
        actor: UserEntity
    ): Boolean {
        val role = UserRole.fromString(actor.role)
        if (!AccessControl.isAllowed(role, SensitiveAction.MANAGE_USERS)) return false
        val cleanName = newDisplayName.trim()
        if (cleanName.isEmpty()) return false
        val cleanPin = newPinOrBlank.trim()
        val updatedHash = if (cleanPin.isEmpty()) {
            existing.pinHash
        } else {
            if (cleanPin.length != 6 || !cleanPin.all { it.isDigit() }) return false
            SecurityUtils.hashCredential(cleanPin)
        }
        userDao.update(existing.copy(displayName = cleanName, pinHash = updatedHash))
        auditLogDao.insert(
            AuditLogEntity(
                userId = actor.id,
                username = actor.username,
                action = "EDIT_CASHIER",
                details = "Data kasir ${existing.username} diubah menjadi '$cleanName'"
            )
        )
        return true
    }

    suspend fun createCashier(displayName: String, username: String, pin: String, actor: UserEntity): Boolean {
        val role = UserRole.fromString(actor.role)
        if (!AccessControl.isAllowed(role, SensitiveAction.MANAGE_USERS)) return false
        val cleanName = displayName.trim()
        val cleanUser = username.trim().lowercase()
        val cleanPin = pin.trim()
        if (cleanName.isEmpty() || cleanUser.isEmpty() || cleanPin.length != 6 || !cleanPin.all { it.isDigit() }) {
            return false
        }
        if (userDao.findByUsername(cleanUser) != null) return false
        userDao.insert(
            UserEntity(
                username = cleanUser,
                pinHash = SecurityUtils.hashCredential(cleanPin),
                role = UserRole.CASHIER.name,
                displayName = cleanName
            )
        )
        auditLogDao.insert(
            AuditLogEntity(
                userId = actor.id,
                username = actor.username,
                action = "CREATE_CASHIER",
                details = "Kasir baru '$cleanName' ($cleanUser) ditambahkan"
            )
        )
        return true
    }

    suspend fun updateUserPin(targetUsername: String, newPin: String, actor: UserEntity): Boolean {
        val role = UserRole.fromString(actor.role)
        if (!AccessControl.isAllowed(role, SensitiveAction.MANAGE_USERS)) return false
        val cleanPin = newPin.trim()
        if (cleanPin.length != 6 || !cleanPin.all { it.isDigit() }) return false
        val target = userDao.findByUsername(targetUsername.lowercase()) ?: return false
        userDao.update(target.copy(pinHash = SecurityUtils.hashCredential(cleanPin)))
        auditLogDao.insert(
            AuditLogEntity(
                userId = actor.id,
                username = actor.username,
                action = "CHANGE_PIN",
                details = "PIN untuk $targetUsername diperbarui"
            )
        )
        return true
    }

    suspend fun logSensitiveAction(user: UserEntity, action: SensitiveAction, details: String): Boolean {
        val role = UserRole.fromString(user.role)
        val allowed = AccessControl.isAllowed(role, action)
        auditLogDao.insert(
            AuditLogEntity(
                userId = user.id,
                username = user.username,
                action = if (allowed) action.name else "${action.name}_DENIED",
                details = details
            )
        )
        return allowed
    }
}
