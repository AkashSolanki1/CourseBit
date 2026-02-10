package com.aktech.skillverify.activities

import android.app.Activity
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.aktech.skillverify.databinding.ActivityEditProfileBottomSheetBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.UserProfileChangeRequest

class EditProfileBottomSheet : AppCompatActivity() {

    private lateinit var binding: ActivityEditProfileBottomSheetBinding
    private val auth by lazy { FirebaseAuth.getInstance() }

    private var imageUri: Uri? = null

    companion object {
        private const val REQ_GALLERY = 101
        private const val REQ_CAMERA = 102
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEditProfileBottomSheetBinding.inflate(layoutInflater)
        setContentView(binding.root)

        loadUserData()
        setupClicks()
    }

    private fun loadUserData() {
        val user = auth.currentUser ?: return
        binding.nameEt.setText(user.displayName ?: "")
        user.photoUrl?.let {
            binding.profileIv.setImageURI(it)
        }
    }

    private fun setupClicks() {

        binding.backBtn.setOnClickListener { finish() }

        // Tap = Gallery
        binding.profileIv.setOnClickListener {
            openGallery()
        }

        // Long press = Camera / Gallery chooser
        binding.profileIv.setOnLongClickListener {
            showImageOptions()
            true
        }

        binding.saveBtn.setOnClickListener {
            saveProfile()
        }
    }

    private fun showImageOptions() {
        AlertDialog.Builder(this)
            .setTitle("Change Profile Photo")
            .setItems(arrayOf("Camera", "Gallery")) { _, which ->
                when (which) {
                    0 -> openCamera()
                    1 -> openGallery()
                }
            }
            .show()
    }

    private fun openGallery() {
        val intent = Intent(Intent.ACTION_PICK).apply {
            type = "image/*"
        }
        startActivityForResult(intent, REQ_GALLERY)
    }

    private fun openCamera() {
        val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
        startActivityForResult(intent, REQ_CAMERA)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (resultCode != Activity.RESULT_OK) return

        when (requestCode) {
            REQ_GALLERY -> {
                imageUri = data?.data
                binding.profileIv.setImageURI(imageUri)
            }

            REQ_CAMERA -> {
                val bitmap = data?.extras?.get("data") as? Bitmap
                bitmap?.let {
                    binding.profileIv.setImageBitmap(it)
                }
            }
        }
    }

    private fun saveProfile() {
        val name = binding.nameEt.text.toString().trim()
        val user = auth.currentUser ?: return

        if (name.isEmpty()) {
            binding.nameTil.error = "Name required"
            return
        } else {
            binding.nameTil.error = null
        }

        val updates = UserProfileChangeRequest.Builder()
            .setDisplayName(name)
            .apply {
                imageUri?.let { setPhotoUri(it) }
            }
            .build()

        user.updateProfile(updates).addOnSuccessListener {
            finish()
        }
    }
}
