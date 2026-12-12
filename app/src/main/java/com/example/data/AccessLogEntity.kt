package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "access_logs")
data class AccessLogEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val sensorType: String,
  val packageName: String,
  val appName: String,
  val startedAtMillis: Long,
  val durationMillis: Long,
  val isSelfTest: Boolean = false,
)
