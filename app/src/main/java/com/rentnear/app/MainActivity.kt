package com.rentnear.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rentnear.app.ui.RentNearApp
import com.rentnear.app.ui.auth.AuthScreen
import com.rentnear.app.ui.auth.AuthViewModel
import com.rentnear.app.ui.theme.RentNearTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private val authViewModel: AuthViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RentNearTheme {
                val form by authViewModel.form.collectAsStateWithLifecycle()
                if (form.signedIn) {
                    RentNearApp()
                } else {
                    AuthScreen(form, authViewModel)
                }
            }
        }
    }
}
