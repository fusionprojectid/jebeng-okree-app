package com.jebengokree.pos

import com.jebengokree.pos.data.local.dao.AuditLogDao
import com.jebengokree.pos.data.local.dao.UserDao
import com.jebengokree.pos.data.local.entity.AuditLogEntity
import com.jebengokree.pos.data.local.entity.UserEntity
import com.jebengokree.pos.data.repository.AuthRepository
import com.jebengokree.pos.data.repository.LoginResult
import com.jebengokree.pos.domain.AccessControl
import com.jebengokree.pos.domain.SensitiveAction
import com.jebengokree.pos.domain.UserRole
import com.jebengokree.pos.util.SecurityUtils
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class Phase2AuthAndSecurityTest {

    @Test
    fun hashAndVerifyCredential_worksAndUsesUniqueSalt() {
        val hash1 = SecurityUtils.hashCredential("123456")
        val hash2 = SecurityUtils.hashCredential("123456")

        assertNotEquals(hash1, hash2)
        assertTrue(SecurityUtils.verifyCredential("123456", hash1))
        assertTrue(SecurityUtils.verifyCredential("123456", hash2))
        assertFalse(SecurityUtils.verifyCredential("000000", hash1))
        assertFalse(SecurityUtils.verifyCredential("", hash1))
    }

    @Test
    fun accessControl_separatesOwnerAndCashierPermissions() {
        for (action in SensitiveAction.entries) {
            assertTrue(AccessControl.isAllowed(UserRole.OWNER, action))
            assertFalse(AccessControl.isAllowed(UserRole.CASHIER, action))
        }
    }

    @Test
    fun loginValidation_handlesEmptySpacesWrongAndValidInputsWithoutCrash() = runTest {
        val fakeUser = UserEntity(
            id = 1L,
            username = "pemilik",
            pinHash = SecurityUtils.hashCredential("123456"),
            role = "OWNER",
            displayName = "Pemilik Warung"
        )
        val repo = AuthRepository(
            userDao = object : UserDao {
                override suspend fun findByUsername(username: String) = if (username == "pemilik") fakeUser else null
                override fun observeAll(): Flow<List<UserEntity>> = emptyFlow()
                override suspend fun countUsers() = 1
                override suspend fun insert(user: UserEntity) = 1L
                override suspend fun update(user: UserEntity) {}
            },
            auditLogDao = object : AuditLogDao {
                override suspend fun insert(log: AuditLogEntity) = 1L
                override fun observeRecent(limit: Int): Flow<List<AuditLogEntity>> = emptyFlow()
            }
        )

        assertTrue(repo.login("pemilik", "") is LoginResult.ValidationError)
        assertTrue(repo.login("", "123456") is LoginResult.ValidationError)
        assertTrue(repo.login("", "") is LoginResult.ValidationError)
        assertTrue(repo.login("   ", "   ") is LoginResult.ValidationError)
        assertTrue(repo.login("pemilik", "000000") is LoginResult.InvalidCredentials)
        assertTrue(repo.login("tidakada", "123456") is LoginResult.InvalidCredentials)
        assertTrue(repo.login("pemilik", "123456") is LoginResult.Success)
    }
}
