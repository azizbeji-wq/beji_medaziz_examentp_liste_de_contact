package com.example.examentp

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.provider.BaseColumns

class ContactDbHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(SQL_CREATE_ENTRIES)
        insertDummyData(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL(SQL_DELETE_ENTRIES)
        onCreate(db)
    }

    override fun onDowngrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        onUpgrade(db, oldVersion, newVersion)
    }

    private fun insertDummyData(db: SQLiteDatabase) {
        val insertQuery = """
            INSERT INTO ${ContactContract.ContactEntry.TABLE_NAME} (
                ${ContactContract.ContactEntry.COLUMN_NAME_NOM}, 
                ${ContactContract.ContactEntry.COLUMN_NAME_PRENOM}, 
                ${ContactContract.ContactEntry.COLUMN_NAME_TELEPHONE}
            ) VALUES (?, ?, ?)
        """.trimIndent()

        val statement = db.compileStatement(insertQuery)

        val dummies = listOf(
            Triple("Dupont", "Jean", "0102030405"),
            Triple("Martin", "Sophie", "0607080910"),
            Triple("Durand", "Pierre", "0706050403"),
            Triple("Lefebvre", "Marie", "0611223344"),
            Triple("Moreau", "Luc", "0699887766")
        )

        db.beginTransaction()
        try {
            for (dummy in dummies) {
                statement.clearBindings()
                statement.bindString(1, dummy.first)
                statement.bindString(2, dummy.second)
                statement.bindString(3, dummy.third)
                statement.executeInsert()
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    companion object {
        const val DATABASE_VERSION = 1
        const val DATABASE_NAME = "Contacts.db"

        private const val SQL_CREATE_ENTRIES =
            "CREATE TABLE ${ContactContract.ContactEntry.TABLE_NAME} (" +
                    "${BaseColumns._ID} INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "${ContactContract.ContactEntry.COLUMN_NAME_NOM} TEXT NOT NULL," +
                    "${ContactContract.ContactEntry.COLUMN_NAME_PRENOM} TEXT NOT NULL," +
                    "${ContactContract.ContactEntry.COLUMN_NAME_TELEPHONE} TEXT NOT NULL," +
                    "${ContactContract.ContactEntry.COLUMN_NAME_EMAIL} TEXT," +
                    "${ContactContract.ContactEntry.COLUMN_NAME_PHOTO_URI} TEXT," +
                    "${ContactContract.ContactEntry.COLUMN_NAME_LATITUDE} REAL," +
                    "${ContactContract.ContactEntry.COLUMN_NAME_LONGITUDE} REAL)"

        private const val SQL_DELETE_ENTRIES = "DROP TABLE IF EXISTS ${ContactContract.ContactEntry.TABLE_NAME}"
    }
}
