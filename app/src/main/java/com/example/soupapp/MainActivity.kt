package com.example.soupapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.example.soupapp.ui.SoupApp
import com.example.soupapp.ui.theme.SoupAppTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            SoupAppTheme {
                SoupApp()
            }
        }
    }
}
