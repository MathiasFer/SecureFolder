package com.example.securefolder.utils

import android.content.Context

object PrefsHelper {

    private const val PREFS_NAME = "secure_prefs"
    private const val KEY_SELECTED_APPS = "selected_apps"

    fun saveSelectedApps(context: Context, packageNames: Set<String>) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putStringSet(KEY_SELECTED_APPS, packageNames).apply()
    }

    fun getSelectedApps(context: Context): Set<String> {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getStringSet(KEY_SELECTED_APPS, emptySet()) ?: emptySet()
    }
}