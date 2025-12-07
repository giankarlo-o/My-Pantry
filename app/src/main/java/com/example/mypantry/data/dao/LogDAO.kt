package com.example.mypantry.data.dao

import androidx.room.*
import com.example.mypantry.data.model.Log
import kotlinx.coroutines.flow.Flow

@Dao
interface LogDao {
    // insert a new log. if the log already exists, replace it
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(log: Log)

    // update an existing log
    @Update
    suspend fun update(log: Log)

    // delete a log
    @Delete
    suspend fun delete(log: Log)

    // get all log entries, ordered by date
    @Query("SELECT * from log ORDER BY dateLogged DESC")
    fun getAllLogEntries(): Flow<List<Log>>

    // get a single log entry by its ID
    @Query("SELECT * from log WHERE id = :id")
    fun getLogEntry(id: Int): Flow<Log>
}