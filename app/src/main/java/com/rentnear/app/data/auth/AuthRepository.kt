package com.rentnear.app.data.auth

import com.rentnear.app.data.local.AccountDao
import com.rentnear.app.data.local.AccountEntity
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepository @Inject constructor(
    private val accounts: AccountDao,
    private val passwords: PasswordHasher,
) {
    suspend fun register(name: String, email: String, password: String): Boolean {
        if (accounts.findByEmail(email) != null) return false
        val digest = passwords.create(password)
        return accounts.insert(
            AccountEntity(
                name = name,
                email = email,
                passwordSalt = digest.salt,
                passwordHash = digest.hash,
                passwordAlgorithm = digest.algorithm,
                passwordIterations = digest.iterations,
            ),
        ) != -1L
    }

    suspend fun signIn(email: String, password: String): Boolean {
        val account = accounts.findByEmail(email) ?: return false
        val digest = PasswordDigest(
            account.passwordSalt, account.passwordHash, account.passwordAlgorithm, account.passwordIterations,
        )
        return passwords.matches(password, digest)
    }
}
