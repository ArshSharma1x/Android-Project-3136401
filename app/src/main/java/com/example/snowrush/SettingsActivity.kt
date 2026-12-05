package com.example.snowrush

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.snowrush.ui.theme.DangerRed
import com.example.snowrush.ui.theme.LightRed
import com.example.snowrush.ui.theme.SnowRushTheme

// Settings screen - sensitivity, calibration, difficulty, sound and clearing the high scores
// it listens to the accelerometer too, so the calibrate button knows how the phone is being held
class SettingsActivity : ComponentActivity(), SensorEventListener {
    private lateinit var sensorManager: SensorManager
    private var accelerometer: Sensor? = null

    // the current left/right tilt of the phone, smoothed the same way as in the game
    private val tilt = mutableStateOf(0f)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // get the accelerometer from the sensor manager
        sensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager
        accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

        setContent {
            SnowRushTheme {
                SettingsScreen(tilt)
            }
        }
    }

    // only listen to the sensor while the settings screen is open
    override fun onResume() {
        super.onResume()
        if (accelerometer != null) {
            sensorManager.registerListener(this, accelerometer, SensorManager.SENSOR_DELAY_GAME)
        }
    }

    override fun onPause() {
        super.onPause()
        sensorManager.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event != null) {
            // smoothing so the shake from pressing the button doesn't change the saved level much
            tilt.value = tilt.value + 0.2f * (event.values[0] - tilt.value)
        }
    }

    // has to be here because of SensorEventListener, we don't need it
    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
    }
}

// opt in is needed for TopAppBar
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(tilt: MutableState<Float>) {
    val context = LocalContext.current

    // SharedPreferences saves small values on the phone so they're still there after the app closes
    // "settings" is the name of the file they're saved in
    val prefs = context.getSharedPreferences("settings", Context.MODE_PRIVATE)

    // the state for each control so they react when tapped
    // sensitivity starts from the saved value, or 0.5 (the middle) if nothing has been saved yet
    val sensitivity = remember { mutableStateOf(prefs.getFloat("sensitivity", 0.5f)) }
    // difficulty starts from the saved choice, or Normal if nothing has been saved yet
    val difficulty = remember { mutableStateOf(prefs.getString("difficulty", "Normal") ?: "Normal") }
    val soundOn = remember { mutableStateOf(true) }

    // same layout as the home screen, title goes in the top bar
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(title = { Text(stringResource(R.string.title_settings)) })
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(innerPadding).padding(24.dp)
        ) {
            // tilt sensitivity - the slider goes from 0 to 1
            Text(stringResource(R.string.setting_sensitivity), fontWeight = FontWeight.Bold)
            Slider(
                value = sensitivity.value,
                onValueChange = {
                    sensitivity.value = it
                    // save the new value straight away
                    prefs.edit().putFloat("sensitivity", it).apply()
                },
                // light blue for the empty part of the track like the design, instead of the default purple
                colors = SliderDefaults.colors(inactiveTrackColor = MaterialTheme.colorScheme.surfaceVariant)
            )
            Spacer(modifier = Modifier.height(10.dp))

            // calibrate button - saves how the phone is being held right now as "level"
            // so the game steers from this position instead of from the start of each run
            OutlinedButton(
                onClick = {
                    prefs.edit().putFloat("level", tilt.value).putBoolean("calibrated", true).apply()
                    // a short message at the bottom so the player knows it worked
                    Toast.makeText(context, R.string.tilt_calibrated, Toast.LENGTH_SHORT).show()
                },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                // blue outline and text like the design
                border = BorderStroke(2.dp, MaterialTheme.colorScheme.primary),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.primary)
            ) {
                Text(stringResource(R.string.button_calibrate), fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(30.dp))

            // difficulty - three options in a row, the chosen one is filled in blue
            Text(stringResource(R.string.setting_difficulty), fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(50))
                    .padding(4.dp)
            ) {
                for (option in listOf("Easy", "Normal", "Hard")) {
                    // blue background and white text for the selected one only
                    var background = Color.Transparent
                    var textColour = MaterialTheme.colorScheme.onSurfaceVariant
                    if (difficulty.value == option) {
                        background = MaterialTheme.colorScheme.primary
                        textColour = MaterialTheme.colorScheme.onPrimary
                    }

                    // weight(1f) makes all three the same width
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .background(background, RoundedCornerShape(50))
                            .clickable {
                                difficulty.value = option
                                // save the choice so the game can use it
                                prefs.edit().putString("difficulty", option).apply()
                            }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(option, color = textColour, fontWeight = FontWeight.Bold)
                    }
                }
            }
            Spacer(modifier = Modifier.height(30.dp))

            // sound on or off - text on the left, switch pushed to the right
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(stringResource(R.string.setting_sound), fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.weight(1f))
                Switch(
                    checked = soundOn.value,
                    onCheckedChange = { soundOn.value = it }
                )
            }

            // pushes the clear button down to the bottom of the screen
            Spacer(modifier = Modifier.weight(1f))

            // clear high scores - red so it looks like it deletes something
            Button(
                onClick = { },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = LightRed, contentColor = DangerRed)
            ) {
                Text(stringResource(R.string.button_clear_high_scores), fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        }
    }
}
