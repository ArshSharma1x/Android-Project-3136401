package com.example.snowrush.screens

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.lifecycleScope
import com.example.snowrush.R
import com.example.snowrush.data.RunDatabase
import com.example.snowrush.ui.theme.SnowRushTheme
import kotlinx.coroutines.launch

// Results screen - shown after a run ends
class ResultsActivity : ComponentActivity() {
    // the best score from the database, null until it has loaded
    val best = mutableStateOf<Int?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // get the score the game screen sent over
        // 0 is used if nothing was sent
        val score = intent.getIntExtra("score", 0)

        // the run has already been saved by the game screen, so the best includes this run
        lifecycleScope.launch {
            best.value = RunDatabase.getDatabase(this@ResultsActivity).runDao().getBest()
        }

        setContent {
            SnowRushTheme {
                ResultsScreen(score, best.value)
            }
        }
    }
}

@Composable
fun ResultsScreen(score: Int, best: Int?) {
    val context = LocalContext.current

    // no top bar, same layout as the home screen with the mountains behind
    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            // the same mountains as the home screen
            HomeMountains()

            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(100.dp))

                Text(
                    text = stringResource(R.string.title_results),
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(24.dp))

                // big score in the middle, the same style as on the game screen
                Text(
                    text = score.toString(),
                    fontSize = 72.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = stringResource(R.string.score_label),
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(12.dp))

                // if this run is the best one, say so, otherwise show the best to beat
                if (best != null) {
                    if (score > 0 && score >= best) {
                        Text(
                            text = stringResource(R.string.new_best),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    } else {
                        Text(
                            text = stringResource(R.string.best_score, best),
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(modifier = Modifier.height(40.dp))

                // play again is the main button so it's filled in like Play on the home screen
                Button(
                    onClick = {
                        val intent = Intent(context, GameActivity::class.java)
                        context.startActivity(intent)
                        // close the results screen as well, otherwise back would bring us here again
                        (context as Activity).finish()
                    },
                    modifier = Modifier.width(240.dp).height(50.dp)
                ) {
                    Text(stringResource(R.string.button_play_again), fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(10.dp))

                // the outlined button from the home screen, takes the user back to the menu
                HomeButton(stringResource(R.string.button_back_to_menu)) {
                    (context as Activity).finish()
                }
            }
        }
    }
}
