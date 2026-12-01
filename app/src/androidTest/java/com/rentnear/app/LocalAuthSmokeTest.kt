package com.rentnear.app

import androidx.room.Room
import androidx.test.platform.app.InstrumentationRegistry
import com.rentnear.app.data.auth.AuthRepository
import com.rentnear.app.data.auth.PasswordHasher
import com.rentnear.app.data.local.RentNearDatabase
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LocalAuthSmokeTest {
    @Test
    fun registerAndSignInLocally() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val database = Room.inMemoryDatabaseBuilder(context, RentNearDatabase::class.java).build()
        try {
            val repository = AuthRepository(database.accountDao(), PasswordHasher())
            val email = "account@example.com"
            val password = "DemoPassword2468"
            assertTrue(repository.register("Demo Account", email, password))
            assertFalse(repository.register("Duplicate Account", email, password))
            assertFalse(repository.signIn(email, "WrongPassword"))
            assertTrue(repository.signIn(email, password))
        } finally {
            database.close()
        }
    }
}
