package com.example.examentp

import android.content.Context
import android.graphics.Color
import androidx.preference.PreferenceManager

class PreferencesManager(context: Context) {
    private val prefs = PreferenceManager.getDefaultSharedPreferences(context)

    fun getTaillePolice(): Float {
        return prefs.getString("taille_police", "16")?.toFloat() ?: 16f
    }

    fun getCouleurPreferee(): Int {
        val colorHex = prefs.getString("couleur_preferee", "#000000") ?: "#000000"
        return try {
            Color.parseColor(colorHex)
        } catch (e: Exception) {
            Color.BLACK
        }
    }

    fun isAppelDepuisListeActif(): Boolean {
        return prefs.getBoolean("appel_depuis_liste", false)
    }
}
