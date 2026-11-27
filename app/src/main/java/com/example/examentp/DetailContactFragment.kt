package com.example.examentp

import android.app.AlertDialog
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.FileProvider
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.google.android.material.textfield.TextInputEditText
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

class DetailContactFragment : Fragment() {

    private val viewModel: ContactViewModel by activityViewModels()

    private lateinit var etNom: TextInputEditText
    private lateinit var etPrenom: TextInputEditText
    private lateinit var etTelephone: TextInputEditText
    private lateinit var etEmail: TextInputEditText
    private lateinit var etLatitude: TextInputEditText
    private lateinit var etLongitude: TextInputEditText
    private lateinit var imgDetailPhoto: ImageView

    private var currentContact: Contact? = null
    private var currentPhotoUri: String? = null

    // Pour la caméra
    private var tempImageUri: Uri? = null

    private val takePictureLauncher = registerForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        if (success) {
            currentPhotoUri = tempImageUri.toString()
            imgDetailPhoto.setImageURI(tempImageUri)
        }
    }

    private val pickGalleryLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let {
            // Copier dans le stockage interne (filesDir)
            val inputStream = requireContext().contentResolver.openInputStream(it)
            val file = File(requireContext().filesDir, "${UUID.randomUUID()}.jpg")
            val outputStream = FileOutputStream(file)
            inputStream?.copyTo(outputStream)
            inputStream?.close()
            outputStream.close()

            val savedUri = Uri.fromFile(file)
            currentPhotoUri = savedUri.toString()
            imgDetailPhoto.setImageURI(savedUri)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_detail_contact, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        etNom = view.findViewById(R.id.etNom)
        etPrenom = view.findViewById(R.id.etPrenom)
        etTelephone = view.findViewById(R.id.etTelephone)
        etEmail = view.findViewById(R.id.etEmail)
        etLatitude = view.findViewById(R.id.etLatitude)
        etLongitude = view.findViewById(R.id.etLongitude)
        imgDetailPhoto = view.findViewById(R.id.imgDetailPhoto)

        // Appliquer les préférences à l'écran de détail
        val prefsManager = PreferencesManager(requireContext())
        val taille = prefsManager.getTaillePolice()
        val couleur = prefsManager.getCouleurPreferee()

        etNom.textSize = taille
        etPrenom.textSize = taille
        etTelephone.textSize = taille
        
        etNom.setTextColor(couleur)
        etPrenom.setTextColor(couleur)

        val btnSave = view.findViewById<Button>(R.id.btnSave)
        val btnCancel = view.findViewById<Button>(R.id.btnCancel)
        val btnDelete = view.findViewById<Button>(R.id.btnDelete)
        val btnAppeler = view.findViewById<Button>(R.id.btnAppeler)
        val btnEmail = view.findViewById<Button>(R.id.btnEmail)
        val btnVoirCarte = view.findViewById<Button>(R.id.btnVoirCarte)
        val btnCamera = view.findViewById<Button>(R.id.btnCamera)
        val btnGallery = view.findViewById<Button>(R.id.btnGallery)

        viewModel.selectedContact.observe(viewLifecycleOwner) { contact ->
            currentContact = contact
            if (contact != null) {
                etNom.setText(contact.nom)
                etPrenom.setText(contact.prenom)
                etTelephone.setText(contact.telephone)
                etEmail.setText(contact.email)
                etLatitude.setText(contact.latitude?.toString() ?: "")
                etLongitude.setText(contact.longitude?.toString() ?: "")
                currentPhotoUri = contact.photoUri

                if (!currentPhotoUri.isNullOrEmpty()) {
                    imgDetailPhoto.setImageURI(Uri.parse(currentPhotoUri))
                }
                btnDelete.visibility = View.VISIBLE
            } else {
                btnDelete.visibility = View.GONE
            }
        }

        btnSave.setOnClickListener {
            val nom = etNom.text.toString().trim()
            val prenom = etPrenom.text.toString().trim()
            val telephone = etTelephone.text.toString().trim()
            val email = etEmail.text.toString().trim()
            val latStr = etLatitude.text.toString().trim()
            val lonStr = etLongitude.text.toString().trim()

            if (nom.isEmpty() || prenom.isEmpty() || telephone.isEmpty()) {
                Toast.makeText(requireContext(), getString(R.string.erreur_saisie_obligatoire), Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val newContact = Contact(
                id = currentContact?.id ?: 0,
                nom = nom,
                prenom = prenom,
                telephone = telephone,
                email = email.ifEmpty { null },
                photoUri = currentPhotoUri,
                latitude = latStr.toDoubleOrNull(),
                longitude = lonStr.toDoubleOrNull()
            )

            viewModel.saveContact(newContact)
            parentFragmentManager.popBackStack()
        }

        btnCancel.setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        btnDelete.setOnClickListener {
            currentContact?.let {
                AlertDialog.Builder(requireContext())
                    .setTitle(getString(R.string.confirmer_suppression_titre))
                    .setMessage(getString(R.string.confirmer_suppression_msg))
                    .setPositiveButton(getString(R.string.oui)) { _, _ ->
                        viewModel.deleteContact(it.id)
                        parentFragmentManager.popBackStack()
                    }
                    .setNegativeButton(getString(R.string.non), null)
                    .show()
            }
        }

        btnAppeler.setOnClickListener {
            val tel = etTelephone.text.toString().trim()
            if (tel.isNotEmpty()) {
                val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$tel"))
                if (intent.resolveActivity(requireActivity().packageManager) != null) {
                    startActivity(intent)
                } else {
                    Toast.makeText(requireContext(), getString(R.string.erreur_pas_app), Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(requireContext(), getString(R.string.erreur_numero_vide), Toast.LENGTH_SHORT).show()
            }
        }

        btnEmail.setOnClickListener {
            val email = etEmail.text.toString().trim()
            if (email.isNotEmpty()) {
                val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:$email"))
                if (intent.resolveActivity(requireActivity().packageManager) != null) {
                    startActivity(intent)
                } else {
                    Toast.makeText(requireContext(), getString(R.string.erreur_pas_app), Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(requireContext(), getString(R.string.erreur_email_vide), Toast.LENGTH_SHORT).show()
            }
        }

        btnVoirCarte.setOnClickListener {
            val lat = etLatitude.text.toString().toDoubleOrNull()
            val lon = etLongitude.text.toString().toDoubleOrNull()
            if (lat != null && lon != null) {
                val carteFragment = CarteContactFragment()
                val args = Bundle().apply {
                    putDouble("lat", lat)
                    putDouble("lon", lon)
                    putString("nom", etNom.text.toString())
                }
                carteFragment.arguments = args

                parentFragmentManager.beginTransaction()
                    .replace(R.id.fragment_container, carteFragment)
                    .addToBackStack(null)
                    .commit()
            } else {
                Toast.makeText(requireContext(), getString(R.string.erreur_coordonnees), Toast.LENGTH_SHORT).show()
            }
        }

        btnCamera.setOnClickListener {
            val photoFile = File(requireContext().filesDir, "${UUID.randomUUID()}.jpg")
            tempImageUri = FileProvider.getUriForFile(
                requireContext(),
                "${requireContext().packageName}.fileprovider",
                photoFile
            )
            takePictureLauncher.launch(tempImageUri)
        }

        btnGallery.setOnClickListener {
            pickGalleryLauncher.launch("image/*")
        }
    }
}
