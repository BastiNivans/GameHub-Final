package com.example.myapplicationplay

import android.content.Context
import android.content.SharedPreferences

class UserSession(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("app_juegos_prefs", Context.MODE_PRIVATE)

    fun guardarSesion() {
        val editor = prefs.edit()
        editor.putBoolean("is_logged_in", true)
        editor.apply() // Guarda los cambios
    }

    fun estaLogueado(): Boolean {
        return prefs.getBoolean("is_logged_in", false)
    }

    fun cerrarSesion() {
        val editor = prefs.edit()
        editor.clear()
        editor.apply()
    }
}