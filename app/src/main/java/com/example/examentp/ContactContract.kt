package com.example.examentp

import android.provider.BaseColumns

object ContactContract {
    object ContactEntry : BaseColumns {
        const val TABLE_NAME = "contacts"
        const val COLUMN_NAME_NOM = "nom"
        const val COLUMN_NAME_PRENOM = "prenom"
        const val COLUMN_NAME_TELEPHONE = "telephone"
        const val COLUMN_NAME_EMAIL = "email"
        const val COLUMN_NAME_PHOTO_URI = "photo_uri"
        const val COLUMN_NAME_LATITUDE = "latitude"
        const val COLUMN_NAME_LONGITUDE = "longitude"
    }
}
