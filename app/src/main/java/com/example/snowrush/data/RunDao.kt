package com.example.snowrush.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query

// everything the app can do with the saved runs
// suspend means they run in a coroutine, so the database doesn't freeze the screen
@Dao
interface RunDao {
    // save a run when it ends
    @Insert
    suspend fun insert(run: Run)

    // every run, best score first, for the high scores screen
    @Query("SELECT * FROM run ORDER BY score DESC")
    suspend fun getAll(): List<Run>

    // the highest score saved, for the home screen, it's null when there are no runs yet
    @Query("SELECT MAX(score) FROM run")
    suspend fun getBest(): Int?

    // delete one run when it's swiped away
    @Delete
    suspend fun delete(run: Run)

    // delete every run for the clear high scores button
    @Query("DELETE FROM run")
    suspend fun deleteAll()
}
