package com.example.examentp

import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class ContactAdapter(
    private val onItemClick: (Contact) -> Unit,
    private val onCallClick: (Contact) -> Unit
) : RecyclerView.Adapter<ContactAdapter.ContactViewHolder>() {

    private var contacts = listOf<Contact>()

    // Valeurs par défaut
    private var taillePolice: Float = 16f
    private var couleurPreferee: Int = android.graphics.Color.BLACK
    private var showCallButton: Boolean = false

    fun setContacts(newContacts: List<Contact>) {
        contacts = newContacts
        notifyDataSetChanged()
    }

    fun applyPreferences(taille: Float, couleur: Int, showCall: Boolean) {
        taillePolice = taille
        couleurPreferee = couleur
        showCallButton = showCall
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ContactViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_contact, parent, false)
        return ContactViewHolder(view)
    }

    override fun onBindViewHolder(holder: ContactViewHolder, position: Int) {
        holder.bind(contacts[position])
    }

    override fun getItemCount(): Int = contacts.size

    inner class ContactViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvNomPrenom: TextView = itemView.findViewById(R.id.tvNomPrenom)
        private val tvTelephone: TextView = itemView.findViewById(R.id.tvTelephone)
        private val imgPhoto: ImageView = itemView.findViewById(R.id.imgPhoto)
        private val btnAppelerItem: ImageButton = itemView.findViewById(R.id.btnAppelerItem)

        fun bind(contact: Contact) {
            tvNomPrenom.text = "${contact.nom.uppercase()} ${contact.prenom}"
            tvTelephone.text = contact.telephone

            // Appliquer taille de police
            tvNomPrenom.textSize = taillePolice
            tvTelephone.textSize = taillePolice - 2f

            // Appliquer couleur préférée
            tvNomPrenom.setTextColor(couleurPreferee)

            // Bouton appeler
            btnAppelerItem.visibility = if (showCallButton) View.VISIBLE else View.GONE

            btnAppelerItem.setOnClickListener {
                onCallClick(contact)
            }

            // Photo
            if (!contact.photoUri.isNullOrEmpty()) {
                imgPhoto.setImageURI(Uri.parse(contact.photoUri))
            } else {
                imgPhoto.setImageResource(android.R.drawable.ic_menu_camera)
            }

            itemView.setOnClickListener {
                onItemClick(contact)
            }
        }
    }
}
