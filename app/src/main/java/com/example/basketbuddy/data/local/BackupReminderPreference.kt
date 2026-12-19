package com.example.basketbuddy.data.local

import android.content.Context

// Manages account-specific backup reminder preferences
class BackupReminderPreferences(context: Context) {

    companion object {

        // Name of the backup reminder preferences file
        private const val PREFERENCES_NAME =
            "basket_buddy_backup_reminders"

        // Number of inventory changes before displaying a reminder
        private const val CHANGE_THRESHOLD = 5L

        // Application usage time before displaying a reminder
        private const val TIME_THRESHOLD = 15 * 60 * 1000L

        // Time before displaying a postponed reminder
        private const val REMINDER_DELAY = 15 * 60 * 1000L
    }

    // Retrieve persistent application preferences
    private val preferences =
        context.applicationContext.getSharedPreferences(
            PREFERENCES_NAME,
            Context.MODE_PRIVATE
        )

    // Generate an account-specific preference key
    private fun getKey(
        userId: String,
        preference: String
    ): String {

        return "${userId}_$preference"
    }

    // Retrieve the current inventory revision
    fun getCurrentRevision(userId: String): Long {

        return preferences.getLong(
            getKey(userId, "current_revision"),
            0L
        )
    }

    // Record a successful inventory change
    fun recordChange(userId: String) {

        val currentRevision =
            getCurrentRevision(userId)

        preferences.edit()
            .putLong(
                getKey(userId, "current_revision"),
                currentRevision + 1
            )
            .apply()
    }

    // Retrieve the number of changes since the last backup
    fun getUnbackedChanges(userId: String): Long {

        val currentRevision =
            getCurrentRevision(userId)

        val backupRevision =
            preferences.getLong(
                getKey(userId, "backup_revision"),
                0L
            )

        return (currentRevision - backupRevision)
            .coerceAtLeast(0L)
    }

    // Determine whether the account contains unbacked changes
    fun hasUnbackedChanges(userId: String): Boolean {

        return getUnbackedChanges(userId) > 0
    }

    // Retrieve accumulated application usage time
    fun getActiveTime(userId: String): Long {

        return preferences.getLong(
            getKey(userId, "active_time"),
            0L
        )
    }

    // Record application usage while unbacked changes exist
    fun recordActiveTime(
        userId: String,
        elapsedTime: Long
    ) {

        if (elapsedTime <= 0) return

        if (!hasUnbackedChanges(userId)) return

        val activeTime =
            getActiveTime(userId)

        preferences.edit()
            .putLong(
                getKey(userId, "active_time"),
                activeTime + elapsedTime
            )
            .apply()
    }

    // Determine whether a backup reminder should be displayed
    fun shouldShowReminder(userId: String): Boolean {

        // Prevent reminders when no changes require a backup
        if (!hasUnbackedChanges(userId)) return false

        // Retrieve the postponed reminder time
        val postponedUntil =
            preferences.getLong(
                getKey(userId, "postponed_until"),
                0L
            )

        // Prevent reminders before the postponement expires
        if (System.currentTimeMillis() < postponedUntil) {

            return false
        }

        // Check whether either reminder threshold has been reached
        return getUnbackedChanges(userId) >= CHANGE_THRESHOLD ||
                getActiveTime(userId) >= TIME_THRESHOLD
    }

    // Postpone the backup reminder
    fun postponeReminder(userId: String) {

        preferences.edit()
            .putLong(
                getKey(userId, "postponed_until"),
                System.currentTimeMillis() + REMINDER_DELAY
            )
            .apply()
    }

    // Record a successful account backup
    fun markBackupSuccessful(
        userId: String,
        backedUpRevision: Long
    ) {

        preferences.edit()
            .putLong(
                getKey(userId, "backup_revision"),
                backedUpRevision
            )
            .putLong(
                getKey(userId, "active_time"),
                0L
            )
            .putLong(
                getKey(userId, "postponed_until"),
                0L
            )
            .putLong(
                getKey(userId, "last_backup"),
                System.currentTimeMillis()
            )
            .apply()
    }

    // Retrieve the date and time of the last successful backup
    fun getLastBackupTime(userId: String): Long {

        return preferences.getLong(
            getKey(userId, "last_backup"),
            0L
        )
    }

    // Clear unbacked changes after a successful cloud restoration
    fun markInventoryRestored(userId: String) {

        preferences.edit()
            .putLong(
                getKey(userId, "backup_revision"),
                getCurrentRevision(userId)
            )
            .putLong(
                getKey(userId, "active_time"),
                0L
            )
            .putLong(
                getKey(userId, "postponed_until"),
                0L
            )
            .apply()
    }
}