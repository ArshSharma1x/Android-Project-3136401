package com.example.snowrush.screens

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.lifecycleScope
import com.example.snowrush.R
import com.example.snowrush.data.RunDatabase
import com.example.snowrush.ui.theme.SnowRushTheme
import kotlinx.coroutines.launch

// Home screen
class MainActivity : ComponentActivity() {
    // the best score from the database, null until a run has been saved
    val best = mutableStateOf<Int?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            SnowRushTheme {
                HomeScreen(best.value)
            }
        }
    }

    // onResume runs every time the home screen comes back, so the best score updates after a run
    override fun onResume() {
        super.onResume()
        lifecycleScope.launch {
            best.value = RunDatabase.getDatabase(this@MainActivity).runDao().getBest()
        }
    }
}

@Composable
fun HomeScreen(best: Int?) {
    // context is needed to make the intents
    val context = LocalContext.current

    // no top bar on this screen, the big title takes its place like in the design
    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
        // Box lets the mountains sit behind the title and buttons
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            HomeMountains()

            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(100.dp))

                // the game name on two lines, the second line in blue like the design
                Text(
                    text = stringResource(R.string.title_snow),
                    fontSize = 40.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = stringResource(R.string.title_rush),
                    fontSize = 40.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                // only show the best score once there is a run saved
                if (best != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = stringResource(R.string.best_score, best),
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.height(48.dp))

                // play is the main button so it's filled in, the others just have an outline
                Button(
                    onClick = {
                        val intent = Intent(context, GameActivity::class.java)
                        context.startActivity(intent)
                    },
                    modifier = Modifier.width(240.dp).height(50.dp)
                ) {
                    Text(stringResource(R.string.button_play), fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(10.dp))

                HomeButton(stringResource(R.string.button_high_scores)) {
                    val intent = Intent(context, HighScoresActivity::class.java)
                    context.startActivity(intent)
                }
                HomeButton(stringResource(R.string.button_settings)) {
                    val intent = Intent(context, SettingsActivity::class.java)
                    context.startActivity(intent)
                }
                HomeButton(stringResource(R.string.button_how_to_play)) {
                    val intent = Intent(context, HowToPlayActivity::class.java)
                    context.startActivity(intent)
                }
            }
        }
    }
}

// the outlined buttons all look the same, so one composable is reused for each of them
@Composable
fun HomeButton(text: String, onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick,
        border = BorderStroke(2.dp, MaterialTheme.colorScheme.primary),
        modifier = Modifier.width(240.dp).height(50.dp)
    ) {
        // blue text to match the blue outline
        Text(text, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
    }
    Spacer(modifier = Modifier.height(10.dp))
}

// big bold title at the top of the other screens, so they match the home screen
@Composable
fun ScreenTitle(text: String) {
    Text(
        text = text,
        fontSize = 32.sp,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onBackground,
        // full width and centred so it sits in the middle on every screen
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth()
    )
    Spacer(modifier = Modifier.height(16.dp))
}

// two snowy mountains along the bottom of the screen, drawn on a canvas from the design
@Composable
fun HomeMountains() {
    val mountainColour = MaterialTheme.colorScheme.surfaceVariant

    Canvas(modifier = Modifier.fillMaxSize()) {
        // the mountains take up the bottom third of the screen
        val top = size.height * 2f / 3f
        val mountainHeight = size.height - top

        // the points are fractions of the width and height so it fits any phone
        val mountains = Path()
        mountains.moveTo(0f, top + mountainHeight * 0.3f)                         // left edge
        mountains.lineTo(size.width * 0.3f, top)                                  // first peak
        mountains.lineTo(size.width * 0.53f, top + mountainHeight * 0.23f)        // dip between them
        mountains.lineTo(size.width * 0.72f, top + mountainHeight * 0.04f)        // second peak
        mountains.lineTo(size.width, top + mountainHeight * 0.3f)                 // right edge
        mountains.lineTo(size.width, size.height)                                 // bottom right
        mountains.lineTo(0f, size.height)                                         // bottom left
        mountains.close()
        drawPath(path = mountains, color = mountainColour)
    }
}
