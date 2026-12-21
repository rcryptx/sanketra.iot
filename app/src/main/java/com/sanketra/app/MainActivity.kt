package com.sanketra.app

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.sanketra.app.navigation.SanketraNavHost
import com.sanketra.app.ui.theme.SanketraTheme

/**
 * Single-activity host for the Jetpack Compose UI.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Default dark theme uses light status/navigation bar icons for legibility.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )

        setContent {
            SanketraTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    SanketraNavHost()
                }
            }
        }
    }
}
