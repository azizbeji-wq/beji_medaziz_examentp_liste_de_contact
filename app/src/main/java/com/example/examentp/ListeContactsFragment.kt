package com.example.examentp

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton

class ListeContactsFragment : Fragment() {

    private val viewModel: ContactViewModel by activityViewModels()
    private lateinit var adapter: ContactAdapter
    private lateinit var prefsManager: PreferencesManager

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        prefsManager = PreferencesManager(requireContext())
        return inflater.inflate(R.layout.fragment_liste_contacts, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val rvContacts: RecyclerView = view.findViewById(R.id.recyclerViewContacts)
        val etSearch: EditText = view.findViewById(R.id.etSearch)
        val fabAdd: FloatingActionButton = view.findViewById(R.id.fabAdd)

        adapter = ContactAdapter(
            onItemClick = { contact ->
                viewModel.loadContact(contact.id)
                parentFragmentManager.beginTransaction()
                    .replace(R.id.fragment_container, DetailContactFragment())
                    .addToBackStack(null)
                    .commit()
            },
            onCallClick = { contact ->
                if (contact.telephone.isNotEmpty()) {
                    val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${contact.telephone}"))
                    if (intent.resolveActivity(requireActivity().packageManager) != null) {
                        startActivity(intent)
                    } else {
                        android.widget.Toast.makeText(requireContext(), getString(R.string.erreur_pas_app), android.widget.Toast.LENGTH_SHORT).show()
                    }
                } else {
                    android.widget.Toast.makeText(requireContext(), getString(R.string.erreur_numero_vide), android.widget.Toast.LENGTH_SHORT).show()
                }
            }
        )

        rvContacts.layoutManager = LinearLayoutManager(requireContext())
        rvContacts.adapter = adapter

        viewModel.contacts.observe(viewLifecycleOwner) { contacts ->
            adapter.setContacts(contacts)
        }

        viewModel.loadContacts()

        etSearch.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {}
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                viewModel.searchContacts(s.toString())
            }
        })

        fabAdd.setOnClickListener {
            viewModel.clearSelectedContact()
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, DetailContactFragment())
                .addToBackStack(null)
                .commit()
        }
    }

    override fun onResume() {
        super.onResume()
        // Rafraîchir pour appliquer les préférences éventuelles
        val taille = prefsManager.getTaillePolice()
        val couleur = prefsManager.getCouleurPreferee()
        val showCall = prefsManager.isAppelDepuisListeActif()
        adapter.applyPreferences(taille, couleur, showCall)
    }
}
