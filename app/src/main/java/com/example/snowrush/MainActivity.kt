package com.example.snowrush

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.snowrush.ui.theme.SnowRushTheme

// Home screen
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            SnowRushTheme {
                HomeScreen()
            }
        }
    }
}

// TopAppBar is still marked as experimental, so we have to opt in to use it
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen() {
    // context is needed to make the intents
    val context = LocalContext.current

    // Scaffold for the top bar with the title
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(title = { Text(stringResource(R.string.title_home)) })
        }
    ) { innerPadding ->
        // innerPadding to stop our content going underneath the top bar
        Column(
            modifier = Modifier.fillMaxSize().padding(innerPadding),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // added a small gap between the top bar and the first button
            Spacer(modifier = Modifier.height(20.dp))

            Button(onClick = {
                val intent = Intent(context, GameActivity::class.java)
                context.startActivity(intent)
            }) {
                Text(stringResource(R.string.button_play))
            }
            Spacer(modifier = Modifier.height(10.dp))

            Button(onClick = {
                val intent = Intent(context, HighScoresActivity::class.java)
                context.startActivity(intent)
            }) {
                Text(stringResource(R.string.button_high_scores))
            }
            Spacer(modifier = Modifier.height(10.dp))

            Button(onClick = {
                val intent = Intent(context, SettingsActivity::class.java)
                context.startActivity(intent)
            }) {
                Text(stringResource(R.string.button_settings))
            }
            Spacer(modifier = Modifier.height(10.dp))

            Button(onClick = {
                val intent = Intent(context, HowToPlayActivity::class.java)
                context.startActivity(intent)
            }) {
                Text(stringResource(R.string.button_how_to_play))
            }
        }
    }
}
