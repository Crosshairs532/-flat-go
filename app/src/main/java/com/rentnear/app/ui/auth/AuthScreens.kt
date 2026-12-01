package com.rentnear.app.ui.auth

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.Image
import com.rentnear.app.R

@Composable
internal fun AuthScreen(state: AuthFormState, viewModel: AuthViewModel) {
    BackHandler(enabled = state.registering && !state.busy) { viewModel.showRegistration(false) }

    key(state.registering) {
        var name by rememberSaveable { mutableStateOf("") }
        var email by rememberSaveable(state.emailHint) { mutableStateOf(state.emailHint) }
        var password by remember { mutableStateOf("") }
        var confirmation by remember { mutableStateOf("") }

        Box(
            modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)
                .safeDrawingPadding().imePadding(),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier.widthIn(max = 480.dp).fillMaxWidth()
                    .verticalScroll(rememberScrollState()).padding(horizontal = 24.dp, vertical = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Image(
                    painter = painterResource(R.drawable.ic_rentnear),
                    contentDescription = null,
                    modifier = Modifier.align(Alignment.CenterHorizontally).size(56.dp),
                )
                Text(
                    stringResource(R.string.app_name),
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    stringResource(if (state.registering) R.string.auth_create_account else R.string.auth_welcome),
                    style = MaterialTheme.typography.headlineMedium,
                )
                if (state.registering) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it; viewModel.clearMessage() },
                        label = { Text(stringResource(R.string.auth_full_name)) },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !state.busy,
                        singleLine = true,
                    )
                }
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it; viewModel.clearMessage() },
                    label = { Text(stringResource(R.string.auth_email)) },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !state.busy,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    singleLine = true,
                )
                PasswordField(
                    password, { password = it; viewModel.clearMessage() },
                    R.string.auth_password, !state.busy,
                )
                if (state.registering) {
                    PasswordField(
                        confirmation, { confirmation = it; viewModel.clearMessage() },
                        R.string.auth_confirm_password, !state.busy,
                    )
                }
                state.message?.let { AuthMessage(it) }
                Button(
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !state.busy,
                    onClick = {
                        if (state.registering) viewModel.register(name, email, password, confirmation)
                        else viewModel.signIn(email, password)
                    },
                ) {
                    if (state.busy) {
                        CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                    } else {
                        Text(stringResource(if (state.registering) R.string.auth_create_account else R.string.auth_sign_in))
                    }
                }
                TextButton(
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                    enabled = !state.busy,
                    onClick = { viewModel.showRegistration(!state.registering) },
                ) {
                    Text(stringResource(if (state.registering) R.string.auth_go_sign_in else R.string.auth_go_sign_up))
                }
            }
        }
    }
}

@Composable
private fun PasswordField(value: String, onChange: (String) -> Unit, label: Int, enabled: Boolean) {
    var visible by remember { mutableStateOf(false) }
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(stringResource(label)) },
        modifier = Modifier.fillMaxWidth(),
        enabled = enabled,
        singleLine = true,
        visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
        trailingIcon = {
            TextButton(enabled = enabled, onClick = { visible = !visible }) {
                Text(stringResource(if (visible) R.string.auth_hide else R.string.auth_show))
            }
        },
    )
}

@Composable
private fun AuthMessage(message: Int) {
    Text(
        text = stringResource(message),
        color = if (message == R.string.auth_account_created) MaterialTheme.colorScheme.primary
        else MaterialTheme.colorScheme.error,
        style = MaterialTheme.typography.bodyMedium,
    )
}
