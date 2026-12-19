package com.example.data

import kotlinx.coroutines.flow.Flow

class AccessLogRepository(private val dao: AccessLogDao) {
  val allLogs: Flow<List<AccessLogEntity>> = dao.getAllLogs()

  suspend fun insert(log: AccessLogEntity): Long = dao.insertLog(log)

  suspend fun deleteById(id: Long) = dao.deleteLogById(id)

  suspend fun deleteOlderThan(cutoffMillis: Long): Int = dao.deleteOlderThan(cutoffMillis)

  suspend fun clearAll() = dao.clearAllLogs()
}
