package com.example.snowrush

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.snowrush.ui.theme.SnowRushTheme
import kotlinx.coroutines.delay
import kotlin.math.sqrt
import kotlin.random.Random

// Game screen - the slope, trees and rider get drawn here
class GameActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            SnowRushTheme {
                GameScreen()
            }
        }
    }
}

// opt in is needed for TopAppBar
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameScreen() {
    val context = LocalContext.current

    // where each tree is, as a fraction of the canvas (0 to 1) so it fits any phone size
    // x goes across the screen and y goes down it
    // they're kept in state so the canvas redraws every time they move
    val trees = remember {
        mutableStateOf(
            listOf(
                Offset(0.2f, 0.15f),
                Offset(0.75f, 0.3f),
                Offset(0.35f, 0.5f),
                Offset(0.8f, 0.65f)
            )
        )
    }

    // how far down the slope we've gone, in metres
    val distance = remember { mutableStateOf(0f) }

    // score is 1 point per metre for now
    val score = distance.value.toInt()

    // size of the canvas in pixels, the game loop needs it to check for crashes
    // it gets filled in once the canvas is drawn
    val canvasSize = remember { mutableStateOf(Size.Zero) }

    // game loop - runs about 60 times a second while this screen is open
    // LaunchedEffect lets us run a loop with delay() inside a composable
    LaunchedEffect(Unit) {
        while (true) {
            delay(16)

            // move every tree down a little so it looks like the rider is moving forward
            val newTrees = mutableListOf<Offset>()
            for (tree in trees.value) {
                var x = tree.x
                var y = tree.y + 0.005f

                // once a tree goes off the bottom, bring it back in at the top
                // at a random spot across the slope
                if (y > 1.1f) {
                    y = -0.1f
                    x = Random.nextFloat() * 0.8f + 0.1f
                }
                newTrees.add(Offset(x, y))
            }
            trees.value = newTrees

            // each frame counts as 0.1 metres travelled
            distance.value = distance.value + 0.1f

            // check if the rider has hit any of the trees
            // the rider is at the same spot that gets drawn on the canvas
            val width = canvasSize.value.width
            val height = canvasSize.value.height
            val riderX = width / 2
            val riderY = height * 0.85f

            var crashed = false
            for (tree in newTrees) {
                // roughly the middle of the leaves
                val treeX = tree.x * width
                val treeY = tree.y * height + 20f

                // straight line distance between the rider and the tree
                val dx = treeX - riderX
                val dy = treeY - riderY
                val gap = sqrt(dx * dx + dy * dy)

                // 30 is the rider's radius and 35 is about how wide the tree is
                if (gap < 30f + 35f) {
                    crashed = true
                }
            }

            // the width is 0 until the canvas has been drawn, so skip until then
            if (crashed && width > 0f) {
                // same as pressing End Run - go to the results and close the game
                val intent = Intent(context, ResultsActivity::class.java)
                // send the score over to the results screen
                // distance.value is used here because the score val above doesn't update inside the loop
                intent.putExtra("score", distance.value.toInt())
                context.startActivity(intent)
                (context as Activity).finish()
                // stop the game loop
                break
            }
        }
    }

    // same layout as the home screen, title goes in the top bar
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(title = { Text(stringResource(R.string.title_game)) })
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(innerPadding),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // temporary button to act like the player crashed
            Button(onClick = {
                val intent = Intent(context, ResultsActivity::class.java)
                // send the score over to the results screen
                intent.putExtra("score", score)
                context.startActivity(intent)
                // close this screen so back goes to the menu not the game
                (context as Activity).finish()
            }) {
                Text(stringResource(R.string.button_end_run))
            }
            Spacer(modifier = Modifier.height(10.dp))

            // score shown above the game
            Text(stringResource(R.string.score, score))

            // the game itself is drawn on this canvas like advised, it fills the rest of the screen
            // clipToBounds stops trees being drawn over the score when they come in at the top
            Canvas(modifier = Modifier.fillMaxSize().clipToBounds()) {
                // save the canvas size so the game loop can use it
                canvasSize.value = size

                // draw every tree
                for (tree in trees.value) {
                    // turn the fractions into real pixel positions on the canvas
                    val x = tree.x * size.width
                    val y = tree.y * size.height

                    // brown trunk under the leaves
                    drawRect(
                        color = Color(0xFF795548),
                        topLeft = Offset(x - 8f, y + 50f),
                        size = Size(16f, 30f)
                    )

                    // green triangle for the leaves, made with a path
                    val leaves = Path()
                    leaves.moveTo(x, y - 50f)        // top point
                    leaves.lineTo(x - 45f, y + 50f)  // bottom left
                    leaves.lineTo(x + 45f, y + 50f)  // bottom right
                    leaves.close()
                    drawPath(path = leaves, color = Color(0xFF2E7D32))
                }

                // the rider sits in the middle near the bottom of the canvas
                val riderX = size.width / 2
                val riderY = size.height * 0.85f

                // blue snowboard under the rider
                drawRect(
                    color = Color.Blue,
                    topLeft = Offset(riderX - 45f, riderY + 30f),
                    size = Size(90f, 14f)
                )

                // the rider is just a circle for now, probably will be in the final iteration too
                drawCircle(
                    color = Color.Black,
                    radius = 30f,
                    center = Offset(riderX, riderY)
                )
            }
        }
    }
}
