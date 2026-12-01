package com.sergio.holocron

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.sergio.holocron.ui.navigation.HolocronNavHost
import com.sergio.holocron.ui.theme.HolocronTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            HolocronTheme {
                HolocronNavHost()
            }
        }
    }
}