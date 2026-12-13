package com.example.snowrush.screens

import android.app.Activity
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.snowrush.R
import com.example.snowrush.ui.theme.DangerRed
import com.example.snowrush.ui.theme.Snow
import com.example.snowrush.ui.theme.SnowBlue
import com.example.snowrush.ui.theme.SnowRushTheme
import com.example.snowrush.ui.theme.TreeGreen

// How to play screen - a numbered list of the controls and what's on the slope
class HowToPlayActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            SnowRushTheme {
                HowToPlayScreen()
            }
        }
    }
}

@Composable
fun HowToPlayScreen() {
    val context = LocalContext.current

    // colours for the numbered circles, taken from the Figma design
    val blue = SnowBlue
    val green = TreeGreen
    val red = DangerRed

    // no top bar, a big title instead like the home and results screens
    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(innerPadding).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            ScreenTitle(stringResource(R.string.title_how_to_play))

            // one row for each step, the same composable is reused with different text
            HowToPlayStep(1, stringResource(R.string.step_steer_title), stringResource(R.string.step_steer_text), blue)
            HowToPlayStep(2, stringResource(R.string.step_trees_title), stringResource(R.string.step_trees_text), green)
            HowToPlayStep(3, stringResource(R.string.step_yeti_title), stringResource(R.string.step_yeti_text), red)

            // pushes the button down to the bottom of the screen
            Spacer(modifier = Modifier.weight(1f))

            // goes back to the menu
            Button(
                onClick = { (context as Activity).finish() },
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) {
                Text(stringResource(R.string.button_got_it), fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

// a single step - a coloured circle with the number, then the title and a short description
@Composable
fun HowToPlayStep(number: Int, title: String, description: String, colour: Color) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // the number sits in the middle of a coloured circle
        Box(
            modifier = Modifier.size(40.dp).background(colour, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            // white number so it shows up on all the circle colours
            Text(text = number.toString(), color = Snow, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.width(16.dp))

        Column {
            Text(text = title, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Text(text = description, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
