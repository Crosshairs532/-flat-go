package com.rentnear.app.ui.auth

import android.database.sqlite.SQLiteException
import android.util.Patterns
import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rentnear.app.R
import com.rentnear.app.data.auth.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import java.io.IOException
import java.util.Locale
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AuthFormState(
    val signedIn: Boolean = false,
    val registering: Boolean = false,
    val emailHint: String = "",
    val busy: Boolean = false,
    @param:StringRes val message: Int? = null,
)

@HiltViewModel
class AuthViewModel @Inject constructor(private val repository: AuthRepository) : ViewModel() {
    private val mutableForm = MutableStateFlow(AuthFormState())
    val form = mutableForm.asStateFlow()

    fun showRegistration(registering: Boolean) {
        if (form.value.busy) return
        mutableForm.update { it.copy(registering = registering, message = null) }
    }

    fun clearMessage() {
        if (!form.value.busy) mutableForm.update { it.copy(message = null) }
    }

    fun register(name: String, email: String, password: String, confirmation: String) {
        val cleanName = name.trim()
        val cleanEmail = normalizeEmail(email)
        val error = when {
            cleanName.isEmpty() || cleanName.length > 100 -> R.string.auth_invalid_name
            !isValidEmail(cleanEmail) -> R.string.auth_invalid_email
            password.length !in 8..128 || password.isBlank() -> R.string.auth_invalid_password
            password != confirmation -> R.string.auth_password_mismatch
            else -> null
        }
        if (error != null) {
            showMessage(error)
            return
        }
        perform {
            val registered = repository.register(cleanName, cleanEmail, password)
            if (registered) {
                mutableForm.value = AuthFormState(
                    emailHint = cleanEmail,
                    busy = true,
                    message = R.string.auth_account_created,
                )
            } else {
                showMessage(R.string.auth_duplicate_email)
            }
        }
    }

    fun signIn(email: String, password: String) {
        val cleanEmail = normalizeEmail(email)
        val error = when {
            !isValidEmail(cleanEmail) -> R.string.auth_invalid_email
            password.isEmpty() || password.length > 128 -> R.string.auth_invalid_credentials
            else -> null
        }
        if (error != null) {
            showMessage(error)
            return
        }
        perform {
            if (repository.signIn(cleanEmail, password)) {
                mutableForm.value = AuthFormState(signedIn = true)
            } else {
                showMessage(R.string.auth_invalid_credentials)
            }
        }
    }

    private fun perform(operation: suspend () -> Unit) {
        if (form.value.busy) return
        mutableForm.update { it.copy(busy = true, message = null) }
        viewModelScope.launch {
            try {
                operation()
            } catch (_: IOException) {
                showMessage(R.string.auth_storage_error)
            } catch (_: SQLiteException) {
                showMessage(R.string.auth_storage_error)
            } finally {
                mutableForm.update { it.copy(busy = false) }
            }
        }
    }

    private fun showMessage(@StringRes message: Int) {
        mutableForm.update { it.copy(message = message) }
    }

    private fun normalizeEmail(email: String) = email.trim().lowercase(Locale.ROOT)

    private fun isValidEmail(email: String) =
        email.length <= 254 && Patterns.EMAIL_ADDRESS.matcher(email).matches()
}
