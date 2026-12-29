package com.ipv.pos.data.db

import android.content.Context
import java.io.File

object DatabaseBackupManager {
    private const val BACKUP_NAME = "ipv_pos_backup_hidden.db"

    fun createHiddenBackup(context: Context): Boolean {
        return try {
            val dbFile = context.getDatabasePath(IpvDatabase.NAME)
            if (!dbFile.exists()) return false
            val backupFile = context.getDatabasePath(BACKUP_NAME)
            dbFile.copyTo(backupFile, overwrite = true)

            val walFile = File(dbFile.path + "-wal")
            if (walFile.exists()) walFile.copyTo(File(backupFile.path + "-wal"), overwrite = true)

            val shmFile = File(dbFile.path + "-shm")
            if (shmFile.exists()) shmFile.copyTo(File(backupFile.path + "-shm"), overwrite = true)

            true
        } catch (e: Exception) {
            false
        }
    }

    fun restoreHiddenBackup(context: Context): Boolean {
        return try {
            val backupFile = context.getDatabasePath(BACKUP_NAME)
            if (!backupFile.exists()) return false
            val dbFile = context.getDatabasePath(IpvDatabase.NAME)
            backupFile.copyTo(dbFile, overwrite = true)

            val walBackup = File(backupFile.path + "-wal")
            if (walBackup.exists()) walBackup.copyTo(File(dbFile.path + "-wal"), overwrite = true)

            val shmBackup = File(backupFile.path + "-shm")
            if (shmBackup.exists()) shmBackup.copyTo(File(dbFile.path + "-shm"), overwrite = true)

            true
        } catch (e: Exception) {
            false
        }
    }

    fun hasHiddenBackup(context: Context): Boolean {
        return context.getDatabasePath(BACKUP_NAME).exists()
    }
}
