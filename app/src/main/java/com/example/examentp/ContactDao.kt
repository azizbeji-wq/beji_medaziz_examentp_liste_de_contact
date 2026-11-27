package com.example.examentp

import android.content.ContentValues
import android.content.Context
import android.provider.BaseColumns
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class ContactDao(context: Context) {
    private val dbHelper = ContactDbHelper(context)

    suspend fun insert(contact: Contact): Long = withContext(Dispatchers.IO) {
        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put(ContactContract.ContactEntry.COLUMN_NAME_NOM, contact.nom)
            put(ContactContract.ContactEntry.COLUMN_NAME_PRENOM, contact.prenom)
            put(ContactContract.ContactEntry.COLUMN_NAME_TELEPHONE, contact.telephone)
            put(ContactContract.ContactEntry.COLUMN_NAME_EMAIL, contact.email)
            put(ContactContract.ContactEntry.COLUMN_NAME_PHOTO_URI, contact.photoUri)
            put(ContactContract.ContactEntry.COLUMN_NAME_LATITUDE, contact.latitude)
            put(ContactContract.ContactEntry.COLUMN_NAME_LONGITUDE, contact.longitude)
        }
        db.insert(ContactContract.ContactEntry.TABLE_NAME, null, values)
    }

    suspend fun update(contact: Contact): Int = withContext(Dispatchers.IO) {
        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put(ContactContract.ContactEntry.COLUMN_NAME_NOM, contact.nom)
            put(ContactContract.ContactEntry.COLUMN_NAME_PRENOM, contact.prenom)
            put(ContactContract.ContactEntry.COLUMN_NAME_TELEPHONE, contact.telephone)
            put(ContactContract.ContactEntry.COLUMN_NAME_EMAIL, contact.email)
            put(ContactContract.ContactEntry.COLUMN_NAME_PHOTO_URI, contact.photoUri)
            put(ContactContract.ContactEntry.COLUMN_NAME_LATITUDE, contact.latitude)
            put(ContactContract.ContactEntry.COLUMN_NAME_LONGITUDE, contact.longitude)
        }
        val selection = "${BaseColumns._ID} = ?"
        val selectionArgs = arrayOf(contact.id.toString())
        db.update(ContactContract.ContactEntry.TABLE_NAME, values, selection, selectionArgs)
    }

    suspend fun delete(id: Long): Int = withContext(Dispatchers.IO) {
        val db = dbHelper.writableDatabase
        val selection = "${BaseColumns._ID} = ?"
        val selectionArgs = arrayOf(id.toString())
        db.delete(ContactContract.ContactEntry.TABLE_NAME, selection, selectionArgs)
    }

    suspend fun getAll(): List<Contact> = withContext(Dispatchers.IO) {
        val db = dbHelper.readableDatabase
        val projection = null // All columns
        val sortOrder = "${ContactContract.ContactEntry.COLUMN_NAME_NOM} COLLATE NOCASE ASC, ${ContactContract.ContactEntry.COLUMN_NAME_PRENOM} COLLATE NOCASE ASC"

        val cursor = db.query(
            ContactContract.ContactEntry.TABLE_NAME,
            projection,
            null,
            null,
            null,
            null,
            sortOrder
        )

        val contacts = mutableListOf<Contact>()
        with(cursor) {
            while (moveToNext()) {
                contacts.add(parseContact(this))
            }
            close()
        }
        contacts
    }

    suspend fun search(query: String): List<Contact> = withContext(Dispatchers.IO) {
        val db = dbHelper.readableDatabase
        val projection = null
        val selection = "${ContactContract.ContactEntry.COLUMN_NAME_NOM} LIKE ? OR ${ContactContract.ContactEntry.COLUMN_NAME_PRENOM} LIKE ? OR ${ContactContract.ContactEntry.COLUMN_NAME_TELEPHONE} LIKE ?"
        val selectionArgs = arrayOf("%$query%", "%$query%", "%$query%")
        val sortOrder = "${ContactContract.ContactEntry.COLUMN_NAME_NOM} COLLATE NOCASE ASC, ${ContactContract.ContactEntry.COLUMN_NAME_PRENOM} COLLATE NOCASE ASC"

        val cursor = db.query(
            ContactContract.ContactEntry.TABLE_NAME,
            projection,
            selection,
            selectionArgs,
            null,
            null,
            sortOrder
        )

        val contacts = mutableListOf<Contact>()
        with(cursor) {
            while (moveToNext()) {
                contacts.add(parseContact(this))
            }
            close()
        }
        contacts
    }

    suspend fun getById(id: Long): Contact? = withContext(Dispatchers.IO) {
        val db = dbHelper.readableDatabase
        val selection = "${BaseColumns._ID} = ?"
        val selectionArgs = arrayOf(id.toString())

        val cursor = db.query(
            ContactContract.ContactEntry.TABLE_NAME,
            null,
            selection,
            selectionArgs,
            null,
            null,
            null
        )

        var contact: Contact? = null
        with(cursor) {
            if (moveToFirst()) {
                contact = parseContact(this)
            }
            close()
        }
        contact
    }

    private fun parseContact(cursor: android.database.Cursor): Contact {
        val id = cursor.getLong(cursor.getColumnIndexOrThrow(BaseColumns._ID))
        val nom = cursor.getString(cursor.getColumnIndexOrThrow(ContactContract.ContactEntry.COLUMN_NAME_NOM))
        val prenom = cursor.getString(cursor.getColumnIndexOrThrow(ContactContract.ContactEntry.COLUMN_NAME_PRENOM))
        val telephone = cursor.getString(cursor.getColumnIndexOrThrow(ContactContract.ContactEntry.COLUMN_NAME_TELEPHONE))

        val emailIndex = cursor.getColumnIndexOrThrow(ContactContract.ContactEntry.COLUMN_NAME_EMAIL)
        val email = if (cursor.isNull(emailIndex)) null else cursor.getString(emailIndex)

        val photoUriIndex = cursor.getColumnIndexOrThrow(ContactContract.ContactEntry.COLUMN_NAME_PHOTO_URI)
        val photoUri = if (cursor.isNull(photoUriIndex)) null else cursor.getString(photoUriIndex)

        val latIndex = cursor.getColumnIndexOrThrow(ContactContract.ContactEntry.COLUMN_NAME_LATITUDE)
        val latitude = if (cursor.isNull(latIndex)) null else cursor.getDouble(latIndex)

        val lonIndex = cursor.getColumnIndexOrThrow(ContactContract.ContactEntry.COLUMN_NAME_LONGITUDE)
        val longitude = if (cursor.isNull(lonIndex)) null else cursor.getDouble(lonIndex)

        return Contact(id, nom, prenom, telephone, email, photoUri, latitude, longitude)
    }
}
