package com.example.basketbuddy.data.preferences

import android.content.Context

// Manages persistent application preferences
class BasketBuddyPreferences(context: Context) {

    // Retrieve the application preferences
    private val preferences =
        context.applicationContext.getSharedPreferences(
            "basket_buddy_preferences",
            Context.MODE_PRIVATE
        )

    companion object {

        // Preference key for dark mode
        private const val DARK_THEME_KEY = "dark_theme"
    }

    // Retrieve the saved application theme preference
    fun getDarkTheme(): Boolean {

        return preferences.getBoolean(
            DARK_THEME_KEY,
            false
        )
    }

    // Save the application theme preference
    fun setDarkTheme(enabled: Boolean) {

        preferences.edit()
            .putBoolean(DARK_THEME_KEY, enabled)
            .apply()
    }
}