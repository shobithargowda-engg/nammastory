package com.example.nammakathey1

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.nammakathey1.ui.navigation.AppNavigation
import com.example.nammakathey1.ui.theme.Nammakathey1Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Nammakathey1Theme {
                AppNavigation()
            }
        }
    }
}
