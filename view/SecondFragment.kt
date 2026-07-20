package com.example.mobileplaner.view

import android.app.AlertDialog
import android.net.Uri
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatDelegate
import com.example.mobileplaner.database.ProfilePrefs
import com.example.mobileplaner.R
import com.example.mobileplaner.databinding.FragmentSecondBinding
import java.io.File
import java.io.FileOutputStream
import android.content.Context
import androidx.navigation.fragment.findNavController
import com.google.firebase.auth.FirebaseAuth

class SecondFragment : Fragment() {

    private var _binding: FragmentSecondBinding? = null
    private val binding get() = _binding!!
    private lateinit var profilePrefs: ProfilePrefs

    private var tempSelectedImageUri: Uri? = null
    private var dialogImageViewRef: ImageView? = null

    //Galeri'den Görsel Seçme İşlemi
    private val pickImageLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            tempSelectedImageUri = uri
            dialogImageViewRef?.setImageURI(uri)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSecondBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentSecondBinding.bind(view)
        profilePrefs = ProfilePrefs(requireContext())

        loadSavedProfile()

        binding.btnEditProfile.setOnClickListener {
            showEditProfileDialog()
        }

        binding.iconSettings.setOnClickListener {
            showThemeSelectionDialog()
        }

        binding.btnLogout.setOnClickListener {
            performLogout()
        }
    }

    //Profil Bilgilerini Ekrana Yükleme
    private fun loadSavedProfile() {
        binding.textUsername.text = profilePrefs.getKullaniciAdi()

        // Handle letter placeholder vs profile image
        val photoPath = profilePrefs.getProfilePhoto()
        if (photoPath.isNotEmpty()) {
            val file = File(photoPath)
            if (file.exists()) {
                binding.imageAvatar.setImageURI(null) // reset to clear cache
                binding.imageAvatar.setImageURI(Uri.fromFile(file))
                binding.imageAvatar.visibility = View.VISIBLE
                binding.textAvatarLetter.visibility = View.GONE
            } else {
                binding.imageAvatar.visibility = View.GONE
                binding.textAvatarLetter.visibility = View.VISIBLE
            }
        } else {
            binding.imageAvatar.visibility = View.GONE
            binding.textAvatarLetter.visibility = View.VISIBLE
        }
    }

    //Görseli Cihaz Hafızasına Kaydetme
    private fun saveImageToInternalStorage(uri: Uri): String? {
        return try {
            val inputStream = requireContext().contentResolver.openInputStream(uri) ?: return null

            // Delete old profile image if it exists
            val oldPhotoPath = profilePrefs.getProfilePhoto()
            if (oldPhotoPath.isNotEmpty()) {
                val oldFile = File(oldPhotoPath)
                if (oldFile.exists()) {
                    oldFile.delete()
                }
            }

            // Create a new unique file name to avoid image caching issues
            val fileName = "profile_image_${System.currentTimeMillis()}.jpg"
            val file = File(requireContext().filesDir, fileName)
            val outputStream = FileOutputStream(file)

            inputStream.use { input ->
                outputStream.use { output ->
                    input.copyTo(output)
                }
            }
            file.absolutePath
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    private fun showEditProfileDialog() {
        val dialogView = LayoutInflater.from(requireContext())
            .inflate(R.layout.dialog_edit_profile, null)

        val dialogImageView = dialogView.findViewById<ImageView>(R.id.dialogImageView)
        val dialogEditTextKullaniciAdi = dialogView.findViewById<EditText>(R.id.dialogEditTextKullaniciAdi)
        val btnDialogIptal = dialogView.findViewById<Button>(R.id.btnDialogIptal)
        val btnDialogKaydet = dialogView.findViewById<Button>(R.id.btnDialogKaydet)

        // Set current username
        dialogEditTextKullaniciAdi.setText(profilePrefs.getKullaniciAdi())

        // Set current photo if exists
        val currentPhotoPath = profilePrefs.getProfilePhoto()
        if (currentPhotoPath.isNotEmpty()) {
            val file = File(currentPhotoPath)
            if (file.exists()) {
                dialogImageView.setImageURI(Uri.fromFile(file))
            }
        }

        // Reset temporary uri for this editing session
        tempSelectedImageUri = null
        dialogImageViewRef = dialogImageView

        val dialog = AlertDialog.Builder(requireContext())
            .setView(dialogView)
            .create()

        dialogImageView.setOnClickListener {
            pickImageLauncher.launch("image/*")
        }

        btnDialogIptal.setOnClickListener {
            dialog.dismiss()
        }

        btnDialogKaydet.setOnClickListener {
            val newUsername = dialogEditTextKullaniciAdi.text.toString().trim()
            if (newUsername.isNotEmpty()) {
                profilePrefs.saveProfile(newUsername)

                // If user selected a new photo, copy it and save path
                tempSelectedImageUri?.let { uri ->
                    val savedPath = saveImageToInternalStorage(uri)
                    if (savedPath != null) {
                        profilePrefs.saveProfilePhoto(savedPath)
                    }
                }

                loadSavedProfile()
                dialog.dismiss()
            } else {
                Toast.makeText(requireContext(), "Kullanıcı adı boş olamaz", Toast.LENGTH_SHORT).show()
            }
        }

        dialog.setOnDismissListener {
            dialogImageViewRef = null
        }

        dialog.show()
    }

    private fun showThemeSelectionDialog() {
        val themes = arrayOf("Açık Tema", "Koyu Tema", "Sistem Varsayılanı")
        val currentMode = profilePrefs.getThemeMode()
        val checkedItem = when (currentMode) {
            AppCompatDelegate.MODE_NIGHT_NO -> 0
            AppCompatDelegate.MODE_NIGHT_YES -> 1
            else -> 2
        }

        AlertDialog.Builder(requireContext())
            .setTitle("Tema Seçin")
            .setSingleChoiceItems(themes, checkedItem) { dialog, which ->
                val selectedMode = when (which) {
                    0 -> AppCompatDelegate.MODE_NIGHT_NO
                    1 -> AppCompatDelegate.MODE_NIGHT_YES
                    else -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
                }
                profilePrefs.saveThemeMode(selectedMode)
                AppCompatDelegate.setDefaultNightMode(selectedMode)
                dialog.dismiss()
            }
            .setNegativeButton("İptal", null)
            .show()
    }

    private fun performLogout() {
        FirebaseAuth.getInstance().signOut()
        val sharedPref = requireActivity().getSharedPreferences("login_prefs", Context.MODE_PRIVATE)
        sharedPref.edit().clear().apply()
        profilePrefs.clearProfile()
        Toast.makeText(requireContext(), "Başarıyla çıkış yapıldı", Toast.LENGTH_SHORT).show()
        findNavController().navigate(R.id.action_SecondFragment_to_loginFragment)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        dialogImageViewRef = null
        _binding = null
    }
}