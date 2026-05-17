package com.example.studysprint.data

import android.content.Context
import androidx.core.content.edit

object Prefs {
    private const val FILE = "studysprint_prefs"
    private const val KEY_MINUTES = "sprint_minutes"

    fun getSprintMinutes(context: Context): Int {
        val sp = context.getSharedPreferences(FILE, Context.MODE_PRIVATE)
        return sp.getInt(KEY_MINUTES, 25)
    }

    fun setSprintMinutes(context: Context, minutes: Int) {
        val sp = context.getSharedPreferences(FILE, Context.MODE_PRIVATE)
        sp.edit { putInt(KEY_MINUTES, minutes) }
    }
}