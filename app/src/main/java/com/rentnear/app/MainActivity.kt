package com.rentnear.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.rentnear.app.ui.RentNearApp
import com.rentnear.app.ui.theme.RentNearTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RentNearTheme {
                RentNearApp()
            }
        }
    }
}
