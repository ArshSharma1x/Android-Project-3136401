package com.example.snowrush.screens

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.snowrush.R
import com.example.snowrush.data.Run
import com.example.snowrush.data.RunDatabase
import com.example.snowrush.ui.theme.Snow
import com.example.snowrush.ui.theme.SnowRushTheme
import com.example.snowrush.ui.theme.TrackEdge
import com.example.snowrush.ui.theme.TreeGreen
import com.example.snowrush.ui.theme.TrunkBrown
import com.example.snowrush.ui.theme.YetiOutline
import com.example.snowrush.ui.theme.YetiOutlineDark
import com.example.snowrush.ui.theme.YetiRed
import com.example.snowrush.ui.theme.YetiYellow
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.sqrt
import kotlin.random.Random

// Game screen - the slope, trees and rider get drawn here
// it also listens to the accelerometer so the player can steer by tilting the phone
class GameActivity : ComponentActivity(), SensorEventListener {
    private lateinit var sensorManager: SensorManager
    private var accelerometer: Sensor? = null

    // how far the phone is tilted left or right, updated by the accelerometer
    // it's state so the game screen always has the latest value
    private val tilt = mutableStateOf(0f)

    // calibration - the level position saved from settings, or the tilt reading when the run starts
    // so the game works however the player is holding the phone, not just flat
    private var level = 0f
    private var calibrated = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // get the accelerometer from the sensor manager
        sensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager
        accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

        // read the tilt sensitivity the player set on the settings screen, 0.5 if they never changed it
        val prefs = getSharedPreferences("settings", Context.MODE_PRIVATE)
        val sensitivity = prefs.getFloat("sensitivity", 0.5f)

        // read the difficulty the player picked on the settings screen
        val difficulty = prefs.getString("difficulty", "Normal") ?: "Normal"

        // if the player pressed calibrate tilt in settings, use that level position
        // if they didn't, calibrated stays false and the first reading of the run is used instead
        level = prefs.getFloat("level", 0f)
        calibrated = prefs.getBoolean("calibrated", false)

        setContent {
            SnowRushTheme {
                GameScreen(tilt, sensitivity, difficulty)
            }
        }
    }

    // start listening to the accelerometer when the game is on screen
    override fun onResume() {
        super.onResume()
        if (accelerometer != null) {
            sensorManager.registerListener(this, accelerometer, SensorManager.SENSOR_DELAY_GAME)
        }
    }

    // stop listening when the game isn't on screen, so it doesn't waste battery
    override fun onPause() {
        super.onPause()
        sensorManager.unregisterListener(this)
    }

    // called every time the accelerometer has a new reading
    override fun onSensorChanged(event: SensorEvent?) {
        if (event != null) {
            // values[0] is the x axis - it goes up when the phone tilts left
            // and down when it tilts right
            // save the very first reading as level
            if (!calibrated) {
                level = event.values[0]
                calibrated = true
            }

            // how far the phone is tilted away from where it started
            val reading = event.values[0] - level

            // smoothing - only move 20% of the way towards the new reading each time
            // so small shakes of the hand don't make the rider jitter
            // a bigger number reacts faster but shakes more, a smaller one is smoother but slower
            tilt.value = tilt.value + 0.2f * (reading - tilt.value)
        }
    }

    // has to be here because of SensorEventListener, we don't need it
    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
    }
}

@Composable
fun GameScreen(tilt: MutableState<Float>, sensitivity: Float, difficulty: String) {
    val context = LocalContext.current

    // the database the finished runs get saved to
    val runDao = RunDatabase.getDatabase(context).runDao()
    // the end run button needs a coroutine to save the run, the game loop already has one
    val scope = rememberCoroutineScope()

    // where the rider is across the slope, as a fraction of the canvas width
    // starts in the middle
    val riderPosition = remember { mutableStateOf(0.5f) }

    // where each tree is, as a fraction of the canvas (0 to 1) so it fits any phone size
    // x goes across the screen and y goes down it
    // they're kept in state so the canvas redraws every time they move
    val trees = remember {
        val startTrees = mutableListOf(
            Offset(0.2f, 0.15f),
            Offset(0.75f, 0.3f),
            Offset(0.35f, 0.5f),
            Offset(0.8f, 0.65f)
        )
        // easy has one less tree, hard has two more
        if (difficulty == "Easy") {
            startTrees.removeAt(3)
        }
        if (difficulty == "Hard") {
            startTrees.add(Offset(0.6f, -0.05f))
            startTrees.add(Offset(0.1f, 0.4f))
        }
        mutableStateOf(startTrees.toList())
    }

    // where the yeti is, as a fraction of the canvas like the trees
    // it starts above the top of the slope so it can't be seen until it comes out
    val yeti = remember { mutableStateOf(Offset(0.5f, -0.2f)) }

    // how many metres before the yeti comes out - sooner on hard and later on easy
    var yetiStart = 50f
    if (difficulty == "Easy") {
        yetiStart = 75f
    }
    if (difficulty == "Hard") {
        yetiStart = 30f
    }

    // how far the trees move down each frame - easy is slower and hard is faster
    var speed = 0.005f
    if (difficulty == "Easy") {
        speed = 0.004f
    }
    if (difficulty == "Hard") {
        speed = 0.0065f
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
                var y = tree.y + speed

                // once a tree goes off the bottom, bring it back in at the top
                // at a random spot across the slope
                if (y > 1.1f) {
                    y = -0.1f
                    x = Random.nextFloat() * 0.8f + 0.1f
                }
                newTrees.add(Offset(x, y))
            }
            trees.value = newTrees

            // each frame counts as 0.1 metres on normal, more on hard and less on easy
            // so the faster the slope moves, the faster the score goes up
            distance.value = distance.value + speed * 20f

            // once the rider has gone far enough, the yeti comes down the slope like a tree
            if (distance.value >= yetiStart) {
                var yetiX = yeti.value.x
                var yetiY = yeti.value.y + speed

                // it slowly moves across towards the rider so it chases them down the slope
                // it's slower than the rider can steer, so the player can still get away
                if (yetiX < riderPosition.value) {
                    yetiX = yetiX + 0.003f
                }
                if (yetiX > riderPosition.value) {
                    yetiX = yetiX - 0.003f
                }

                // when it goes off the bottom it comes back at the top somewhere else
                if (yetiY > 1.2f) {
                    yetiY = -0.2f
                    yetiX = Random.nextFloat() * 0.8f + 0.1f
                }
                yeti.value = Offset(yetiX, yetiY)
            }

            // steer the rider - tilting left moves them left, tilting right moves them right
            // the more the phone is tilted, the faster they move
            // the sensitivity slider goes from 0 to 1, this turns it into 0.25x to 1.75x speed
            // so the middle of the slider (0.5) is the normal speed
            val steerSpeed = 0.25f + sensitivity * 1.5f
            var newPosition = riderPosition.value - tilt.value * 0.002f * steerSpeed

            // stop the rider going off the sides of the track
            // the track edges are at about 0.06 and 0.94 where the rider is, so this keeps the board inside them
            if (newPosition < 0.12f) {
                newPosition = 0.12f
            }
            if (newPosition > 0.88f) {
                newPosition = 0.88f
            }
            riderPosition.value = newPosition

            // check if the rider has hit any of the trees
            // the rider is at the same spot that gets drawn on the canvas
            val width = canvasSize.value.width
            val height = canvasSize.value.height
            val riderX = riderPosition.value * width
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

            // check the yeti the same way, using the middle of its body
            // only the body counts, so just touching a claw doesn't end the run
            val yetiBodyX = yeti.value.x * width
            val yetiBodyY = yeti.value.y * height
            val yetiDx = yetiBodyX - riderX
            val yetiDy = yetiBodyY - riderY
            val yetiGap = sqrt(yetiDx * yetiDx + yetiDy * yetiDy)

            // 30 is the rider's radius and 40 is about half the size of the yeti's body
            if (yetiGap < 30f + 40f) {
                crashed = true
            }

            // the width is 0 until the canvas has been drawn, so skip until then
            if (crashed && width > 0f) {
                // save the run to the database before leaving the game
                val finalScore = distance.value.toInt()
                runDao.insert(Run(date = System.currentTimeMillis(), score = finalScore, distance = finalScore))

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

    // the rider and board use the theme colours, so they change for dark mode by themselves
    // navy rider and blue board in light mode, white rider and light blue board in dark mode
    val riderColour = MaterialTheme.colorScheme.onBackground
    val boardColour = MaterialTheme.colorScheme.primary

    // in dark mode the background is dark navy, so the yeti's black lines can't be seen
    // switch them to light grey in dark mode, light mode stays the same
    var yetiLineColour = YetiOutline
    // the track is white snow with light blue edges like the design
    // in dark mode it's the dark navy background instead so it isn't too bright
    var trackColour = Snow
    var trackEdgeColour = TrackEdge
    if (isSystemInDarkTheme()) {
        yetiLineColour = YetiOutlineDark
        trackColour = MaterialTheme.colorScheme.background
        trackEdgeColour = MaterialTheme.colorScheme.primary
    }
    // outside the track is light ice, or the lighter navy in dark mode
    val outsideColour = MaterialTheme.colorScheme.surfaceVariant

    // no top bar on the game so the slope can fill the whole screen
    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
        // Box lets the score and the end run button sit on top of the game
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            // the game itself is drawn on this canvas like advised, it fills the whole screen
            // clipToBounds stops trees being drawn outside the canvas when they come in at the top
            Canvas(modifier = Modifier.fillMaxSize().clipToBounds()) {
                // save the canvas size so the game loop can use it
                canvasSize.value = size

                // fill the whole canvas with the colour outside the track first
                drawRect(color = outsideColour, size = size)

                // the track goes down the middle, a bit narrower at the top so it looks like it goes into the distance
                // the points are fractions of the width so it fits any phone
                val topLeft = Offset(size.width * 0.12f, 0f)
                val topRight = Offset(size.width * 0.88f, 0f)
                val bottomLeft = Offset(size.width * 0.05f, size.height)
                val bottomRight = Offset(size.width * 0.95f, size.height)
                val track = Path()
                track.moveTo(topLeft.x, topLeft.y)
                track.lineTo(topRight.x, topRight.y)
                track.lineTo(bottomRight.x, bottomRight.y)
                track.lineTo(bottomLeft.x, bottomLeft.y)
                track.close()
                drawPath(path = track, color = trackColour)

                // thin blue line down each side of the track
                drawLine(trackEdgeColour, topLeft, bottomLeft, 4f)
                drawLine(trackEdgeColour, topRight, bottomRight, 4f)

                // draw every tree
                for (tree in trees.value) {
                    // turn the fractions into real pixel positions on the canvas
                    val x = tree.x * size.width
                    val y = tree.y * size.height

                    // brown trunk under the leaves
                    drawRect(
                        color = TrunkBrown,
                        topLeft = Offset(x - 8f, y + 50f),
                        size = Size(16f, 30f)
                    )

                    // green triangle for the leaves, made with a path
                    val leaves = Path()
                    leaves.moveTo(x, y - 50f)        // top point
                    leaves.lineTo(x - 45f, y + 50f)  // bottom left
                    leaves.lineTo(x + 45f, y + 50f)  // bottom right
                    leaves.close()
                    drawPath(path = leaves, color = TreeGreen)
                }

                // draw the yeti from my design in figma
                // x and y are the middle of its body, everything else is measured from there
                val yetiX = yeti.value.x * size.width
                val yetiY = yeti.value.y * size.height
                val red = YetiRed
                val yellow = YetiYellow

                // legs with three claws on each foot
                drawLine(yetiLineColour, Offset(yetiX - 14f, yetiY + 38f), Offset(yetiX - 34f, yetiY + 77f), 4f, StrokeCap.Round)
                drawLine(yetiLineColour, Offset(yetiX + 14f, yetiY + 38f), Offset(yetiX + 34f, yetiY + 77f), 4f, StrokeCap.Round)
                drawLine(yetiLineColour, Offset(yetiX - 34f, yetiY + 77f), Offset(yetiX - 50f, yetiY + 73f), 4f, StrokeCap.Round)
                drawLine(yetiLineColour, Offset(yetiX - 34f, yetiY + 77f), Offset(yetiX - 46f, yetiY + 84f), 4f, StrokeCap.Round)
                drawLine(yetiLineColour, Offset(yetiX - 34f, yetiY + 77f), Offset(yetiX - 28f, yetiY + 84f), 4f, StrokeCap.Round)
                drawLine(yetiLineColour, Offset(yetiX + 34f, yetiY + 77f), Offset(yetiX + 50f, yetiY + 73f), 4f, StrokeCap.Round)
                drawLine(yetiLineColour, Offset(yetiX + 34f, yetiY + 77f), Offset(yetiX + 46f, yetiY + 84f), 4f, StrokeCap.Round)
                drawLine(yetiLineColour, Offset(yetiX + 34f, yetiY + 77f), Offset(yetiX + 28f, yetiY + 84f), 4f, StrokeCap.Round)

                // arms go out to the side then up, with three claws on each hand
                drawLine(yetiLineColour, Offset(yetiX - 28f, yetiY - 25f), Offset(yetiX - 60f, yetiY - 27f), 4f, StrokeCap.Round)
                drawLine(yetiLineColour, Offset(yetiX - 60f, yetiY - 27f), Offset(yetiX - 70f, yetiY - 65f), 4f, StrokeCap.Round)
                drawLine(yetiLineColour, Offset(yetiX + 28f, yetiY - 25f), Offset(yetiX + 60f, yetiY - 27f), 4f, StrokeCap.Round)
                drawLine(yetiLineColour, Offset(yetiX + 60f, yetiY - 27f), Offset(yetiX + 70f, yetiY - 65f), 4f, StrokeCap.Round)
                drawLine(yetiLineColour, Offset(yetiX - 70f, yetiY - 65f), Offset(yetiX - 80f, yetiY - 77f), 4f, StrokeCap.Round)
                drawLine(yetiLineColour, Offset(yetiX - 70f, yetiY - 65f), Offset(yetiX - 70f, yetiY - 81f), 4f, StrokeCap.Round)
                drawLine(yetiLineColour, Offset(yetiX - 70f, yetiY - 65f), Offset(yetiX - 60f, yetiY - 77f), 4f, StrokeCap.Round)
                drawLine(yetiLineColour, Offset(yetiX + 70f, yetiY - 65f), Offset(yetiX + 80f, yetiY - 77f), 4f, StrokeCap.Round)
                drawLine(yetiLineColour, Offset(yetiX + 70f, yetiY - 65f), Offset(yetiX + 70f, yetiY - 81f), 4f, StrokeCap.Round)
                drawLine(yetiLineColour, Offset(yetiX + 70f, yetiY - 65f), Offset(yetiX + 60f, yetiY - 77f), 4f, StrokeCap.Round)

                // body - filled white first so trees behind it don't show through, then the outline
                drawRoundRect(Snow, Offset(yetiX - 32f, yetiY - 42f), Size(64f, 85f), CornerRadius(18f))
                drawRoundRect(yetiLineColour, Offset(yetiX - 32f, yetiY - 42f), Size(64f, 85f), CornerRadius(18f), style = Stroke(3f))

                // square head on top of the body
                drawRoundRect(Snow, Offset(yetiX - 25f, yetiY - 87f), Size(50f, 48f), CornerRadius(6f))
                drawRoundRect(yetiLineColour, Offset(yetiX - 25f, yetiY - 87f), Size(50f, 48f), CornerRadius(6f), style = Stroke(3f))

                // angry eyebrows, a triangle each
                val leftBrow = Path()
                leftBrow.moveTo(yetiX - 32f, yetiY - 83f)
                leftBrow.lineTo(yetiX - 3f, yetiY - 73f)
                leftBrow.lineTo(yetiX - 24f, yetiY - 73f)
                leftBrow.close()
                drawPath(path = leftBrow, color = yetiLineColour)
                val rightBrow = Path()
                rightBrow.moveTo(yetiX + 32f, yetiY - 83f)
                rightBrow.lineTo(yetiX + 3f, yetiY - 73f)
                rightBrow.lineTo(yetiX + 24f, yetiY - 73f)
                rightBrow.close()
                drawPath(path = rightBrow, color = yetiLineColour)

                // red ring eyes
                drawCircle(red, radius = 5f, center = Offset(yetiX - 10f, yetiY - 64f), style = Stroke(2.5f))
                drawCircle(red, radius = 5f, center = Offset(yetiX + 10f, yetiY - 64f), style = Stroke(2.5f))

                // mouth - red lips with four yellow teeth on the top and four on the bottom
                drawOval(Snow, Offset(yetiX - 16f, yetiY - 57f), Size(32f, 16f))
                for (toothX in listOf(-11f, -5f, 1f, 7f)) {
                    val topTooth = Path()
                    topTooth.moveTo(yetiX + toothX - 2.5f, yetiY - 55f)
                    topTooth.lineTo(yetiX + toothX + 2.5f, yetiY - 55f)
                    topTooth.lineTo(yetiX + toothX, yetiY - 49f)
                    topTooth.close()
                    drawPath(path = topTooth, color = yellow)
                    val bottomTooth = Path()
                    bottomTooth.moveTo(yetiX + toothX - 2.5f, yetiY - 43f)
                    bottomTooth.lineTo(yetiX + toothX + 2.5f, yetiY - 43f)
                    bottomTooth.lineTo(yetiX + toothX, yetiY - 49f)
                    bottomTooth.close()
                    drawPath(path = bottomTooth, color = yellow)
                }
                drawOval(red, Offset(yetiX - 16f, yetiY - 57f), Size(32f, 16f), style = Stroke(2.5f))

                // the rider sits in the middle near the bottom of the canvas
                val riderX = riderPosition.value * size.width
                val riderY = size.height * 0.85f

                // blue snowboard under the rider with rounded ends like the design
                // there's a small gap between the rider and the board
                drawRoundRect(
                    color = boardColour,
                    topLeft = Offset(riderX - 60f, riderY + 40f),
                    size = Size(120f, 18f),
                    cornerRadius = CornerRadius(9f)
                )

                // the rider is a circle on top of the board, like in the design
                drawCircle(
                    color = riderColour,
                    radius = 30f,
                    center = Offset(riderX, riderY)
                )
            }

            // big score in the middle at the top of the slope, drawn after the canvas so it's on top
            Column(
                modifier = Modifier.align(Alignment.TopCenter).padding(top = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = score.toString(),
                    fontSize = 56.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = stringResource(R.string.score_label),
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            // temporary button to act like the player crashed, small and out of the way at the bottom
            OutlinedButton(
                onClick = {
                    scope.launch {
                        // save the run to the database first, the same as when the player crashes
                        runDao.insert(Run(date = System.currentTimeMillis(), score = score, distance = distance.value.toInt()))

                        val intent = Intent(context, ResultsActivity::class.java)
                        // send the score over to the results screen
                        intent.putExtra("score", score)
                        context.startActivity(intent)
                        // close this screen so back goes to the menu not the game
                        (context as Activity).finish()
                    }
                },
                border = BorderStroke(2.dp, MaterialTheme.colorScheme.primary),
                modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 16.dp)
            ) {
                Text(stringResource(R.string.button_end_run), color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}
