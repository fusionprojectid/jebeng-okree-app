package com.jebengokree.pos.domain

enum class UserRole {
    OWNER,
    CASHIER;

    companion object {
        fun fromString(value: String): UserRole = when (value.uppercase()) {
            "OWNER", "PEMILIK" -> OWNER
            else -> CASHIER
        }
    }
}

enum class SensitiveAction {
    CORRECT_PAYMENT,
    CHANGE_PRICE,
    OPEN_DRAWER_MANUAL,
    RESTORE_BACKUP,
    MANAGE_USERS,
    MANAGE_SETTINGS
}

object AccessControl {
    fun isAllowed(role: UserRole, action: SensitiveAction): Boolean {
        return when (role) {
            UserRole.OWNER -> true
            UserRole.CASHIER -> false
        }
    }
}
