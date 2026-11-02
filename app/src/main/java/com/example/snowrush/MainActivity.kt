package com.example.snowrush

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.ui.res.stringResource
import com.example.snowrush.ui.BlankScreen
import com.example.snowrush.ui.theme.SnowRushTheme

// Home (menu) screen, the app's launch screen
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SnowRushTheme {
                BlankScreen(stringResource(R.string.title_home))
            }
        }
    }
}
