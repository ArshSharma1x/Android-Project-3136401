package com.example.snowrush.data

import androidx.room.Entity
import androidx.room.PrimaryKey

// one finished run - each run is a row in the "run" table of the database
@Entity(tableName = "run")
data class Run(
    // room gives every run its own id, so a single run can be found and deleted
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    // when the run happened, in milliseconds like System.currentTimeMillis()
    val date: Long,
    val score: Int,
    // metres travelled down the slope
    val distance: Int
)
