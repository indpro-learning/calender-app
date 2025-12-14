package com.indpro.calendarapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.core.view.WindowCompat
import com.indpro.calendarapp.ui.navigation.AppNavHost
import com.indpro.calendarapp.ui.theme.CalendarAppTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Enable edge-to-edge and set status bar color
        enableEdgeToEdge()
        WindowCompat.setDecorFitsSystemWindows(window, false)
        window.statusBarColor = android.graphics.Color.parseColor("#0D1238")
        window.navigationBarColor = android.graphics.Color.parseColor("#0D1238")
        
        setContent {
            CalendarAppTheme {
                Surface(modifier = Modifier) {
                    AppNavHost()
                }
            }
        }
    }
}
