package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface AccessLogDao {
  @Query("SELECT * FROM access_logs ORDER BY startedAtMillis DESC LIMIT 200")
  fun getAllLogs(): Flow<List<AccessLogEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertLog(log: AccessLogEntity): Long

  @Query("DELETE FROM access_logs WHERE id = :id")
  suspend fun deleteLogById(id: Long)

  @Query("DELETE FROM access_logs WHERE startedAtMillis < :cutoffMillis")
  suspend fun deleteOlderThan(cutoffMillis: Long): Int

  @Query("DELETE FROM access_logs")
  suspend fun clearAllLogs()
}
