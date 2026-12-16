package com.heartapp.messaging

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            HeartAppWelcome()
        }
    }
}

@Composable
private fun HeartAppWelcome() {

    // Obsidian Black background — subtle vertical gradient so the
    // welcome screen does not look flat on OLED screens.
    val backgroundBrush = Brush.verticalGradient(
        colors = listOf(
            Color(0xFF000000), // pure obsidian black
            Color(0xFF0A0A0A), // near black, gives a hint of depth
            Color(0xFF000000)
        )
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundBrush)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "HEARTAPP",
                color = Color(0xFFFFD700), // Metallic Gold
                fontSize = 44.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 6.sp
            )

            Text(
                text = "Secure messaging",
                color = Color(0xFF39FF14), // Neon Green
                fontSize = 14.sp,
                letterSpacing = 2.sp,
                modifier = Modifier.padding(top = 12.dp)
            )

            Text(
                text = "Welcome",
                color = Color.White,
                fontSize = 18.sp,
                modifier = Modifier.padding(top = 32.dp)
            )
        }
    }
}
