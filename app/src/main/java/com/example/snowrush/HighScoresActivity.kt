package com.example.snowrush

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.snowrush.ui.theme.SnowRushTheme

// High scores screen - a list of the best runs, highest first
class HighScoresActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            SnowRushTheme {
                HighScoresScreen()
            }
        }
    }
}

// opt in is needed for TopAppBar
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HighScoresScreen() {
    // sample runs for now (score and date) - these get replaced with the saved runs
    // once saving is added, they're already in order from highest to lowest
    val runs = listOf(
        Pair(4820, "18 Oct 2026"),
        Pair(3990, "17 Oct 2026"),
        Pair(2315, "16 Oct 2026"),
        Pair(1240, "14 Oct 2026"),
        Pair(860, "12 Oct 2026")
    )

    // same layout as the home screen, title goes in the top bar
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(title = { Text(stringResource(R.string.title_high_scores)) })
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(innerPadding).padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // LazyColumn only draws the rows that are on screen, so it's fine with lots of runs
            // weight(1f) makes it take up the space above the hint text
            LazyColumn(modifier = Modifier.weight(1f)) {
                // itemsIndexed gives us the position too, so we can show 1st, 2nd, 3rd...
                itemsIndexed(runs) { index, run ->
                    HighScoreRow(index + 1, run.first, run.second)
                }
            }

            Text(
                text = stringResource(R.string.high_scores_hint),
                fontSize = 12.sp,
                color = Color.Gray
            )
        }
    }
}

// one run in the list - the rank, then the score with the date under it
@Composable
fun HighScoreRow(rank: Int, score: Int, date: String) {
    // turns 1 into "1st", 2 into "2nd" and so on
    val rankText = when (rank) {
        1 -> "1st"
        2 -> "2nd"
        3 -> "3rd"
        else -> rank.toString() + "th"
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .border(1.dp, MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(12.dp))
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // fixed width so the scores all line up, "2nd" is wider than "1st"
        Text(
            text = rankText,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            modifier = Modifier.width(56.dp)
        )

        Column {
            // %,d adds the comma, so 4820 shows as 4,820
            Text(text = "%,d".format(score), fontWeight = FontWeight.Bold, fontSize = 20.sp)
            Text(text = date, fontSize = 12.sp, color = Color.Gray)
        }
    }
}
