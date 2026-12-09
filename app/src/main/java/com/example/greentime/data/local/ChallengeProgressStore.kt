package com.example.greentime.data.local

import android.content.Context
import androidx.core.content.edit
import dagger.hilt.android.qualifiers.ApplicationContext
import jakarta.inject.Inject
import jakarta.inject.Singleton

@Singleton
class ChallengeProgressStore @Inject constructor(
    @ApplicationContext context: Context
) {
    private val preferences = context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)

    fun completedDays(): Set<String> =
        preferences.getStringSet(COMPLETED_DAYS_KEY, emptySet()).orEmpty().toSet()

    fun setDayCompleted(dayKey: String, completed: Boolean) {
        val days = completedDays().toMutableSet()
        if (completed) days.add(dayKey) else days.remove(dayKey)

        preferences.edit {
            putStringSet(COMPLETED_DAYS_KEY, days)
        }
    }

    private companion object {
        const val PREFERENCES_NAME = "challenge_progress"
        const val COMPLETED_DAYS_KEY = "completed_days"
    }
}
