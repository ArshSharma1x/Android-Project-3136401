package com.example.snowrush.screens

import android.app.Activity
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
import com.example.snowrush.R
import com.example.snowrush.ui.theme.SnowRushTheme

// Results screen - shown after a run ends
class ResultsActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // get the score the game screen sent over
        // 0 is used if nothing was sent
        val score = intent.getIntExtra("score", 0)

        setContent {
            SnowRushTheme {
                ResultsScreen(score)
            }
        }
    }
}

// opt in is needed for TopAppBar
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResultsScreen(score: Int) {
    val context = LocalContext.current

    // same layout as the home screen, title goes in the top bar
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(title = { Text(stringResource(R.string.title_results)) })
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(innerPadding),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(20.dp))

            // how the run went
            Text(stringResource(R.string.score, score))
            Spacer(modifier = Modifier.height(20.dp))

            // button to start a new run
            Button(onClick = {
                val intent = Intent(context, GameActivity::class.java)
                context.startActivity(intent)
                // close the results screen as well, otherwise back would bring us here again
                (context as Activity).finish()
            }) {
                Text(stringResource(R.string.button_play_again))
            }
            Spacer(modifier = Modifier.height(10.dp))

            // to take the user back to the menu
            Button(onClick = {
                (context as Activity).finish()
            }) {
                Text(stringResource(R.string.button_back_to_menu))
            }
        }
    }
}
