package com.example.tugas1_mokom

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.example.tugas1_mokom.ui.theme.Tugas1_MokomTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            Tugas1_MokomTheme {
                HomeScreen() // Memanggil HomeScreen Composable
            }
        }
    }
}
