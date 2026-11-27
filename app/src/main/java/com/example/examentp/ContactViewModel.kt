package com.example.examentp

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

class ContactViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = ContactDao(application)

    private val _contacts = MutableLiveData<List<Contact>>()
    val contacts: LiveData<List<Contact>> get() = _contacts

    private val _selectedContact = MutableLiveData<Contact?>()
    val selectedContact: LiveData<Contact?> get() = _selectedContact

    fun loadContacts() {
        viewModelScope.launch {
            _contacts.postValue(dao.getAll())
        }
    }

    fun searchContacts(query: String) {
        viewModelScope.launch {
            _contacts.postValue(dao.search(query))
        }
    }

    fun loadContact(id: Long) {
        viewModelScope.launch {
            _selectedContact.postValue(dao.getById(id))
        }
    }

    fun saveContact(contact: Contact) {
        viewModelScope.launch {
            if (contact.id == 0L) {
                dao.insert(contact)
            } else {
                dao.update(contact)
            }
            loadContacts() // refresh list
        }
    }

    fun deleteContact(id: Long) {
        viewModelScope.launch {
            dao.delete(id)
            loadContacts()
        }
    }

    fun clearSelectedContact() {
        _selectedContact.value = null
    }
}
