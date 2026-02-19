package com.aktech.skillverify.activities


import android.content.Context
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.aktech.skillverify.databinding.ActivityEditProfileBottomSheetBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.database.FirebaseDatabase
import java.io.File
import java.io.FileOutputStream

class EditProfileBottomSheet : AppCompatActivity() {

    private lateinit var binding: ActivityEditProfileBottomSheetBinding

    private val auth by lazy { FirebaseAuth.getInstance() }
    private val dbRef by lazy { FirebaseDatabase.getInstance().reference }

    private var imageBitmap: Bitmap? = null

    companion object {
        private const val IMAGE_FILE_NAME = "profile_image.jpg"
    }

    // ====================================================
    // 🔥 MODERN IMAGE PICKER (NO DEPRECATED CODE)
    // ====================================================
    private val galleryLauncher =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
            uri?.let {
                imageBitmap = getBitmapFromUri(it)
                binding.profileIv.setImageBitmap(imageBitmap)
            }
        }

    private val cameraLauncher =
        registerForActivityResult(ActivityResultContracts.TakePicturePreview()) { bitmap ->
            bitmap?.let {
                imageBitmap = it
                binding.profileIv.setImageBitmap(it)
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityEditProfileBottomSheetBinding.inflate(layoutInflater)
        setContentView(binding.root)

        loadUserData()
        loadSavedImage()
        setupClicks()
    }

    // ====================================================
    // LOAD USER DATA
    // ====================================================
    private fun loadUserData() {
        val user = auth.currentUser ?: return
        binding.nameEt.setText(user.displayName ?: "")
    }

    // ====================================================
    // CLICK HANDLING
    // ====================================================
    private fun setupClicks() {

        binding.backBtn.setOnClickListener { finish() }

        binding.profileIv.setOnClickListener {
            openGallery()
        }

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
                if (which == 0) openCamera() else openGallery()
            }
            .show()
    }

    private fun openGallery() {
        galleryLauncher.launch("image/*")
    }

    private fun openCamera() {
        cameraLauncher.launch(null)
    }

    // ====================================================
    // SAVE PROFILE (🔥 MAIN FIX HERE)
    // ====================================================
    private fun saveProfile() {

        val name = binding.nameEt.text.toString().trim()
        val user = auth.currentUser ?: return

        if (name.isEmpty()) {
            binding.nameTil.error = "Name required"
            return
        } else {
            binding.nameTil.error = null
        }

        // =========================
        // 🔥 1. UPDATE AUTH PROFILE
        // =========================
        val profileUpdates = UserProfileChangeRequest.Builder()
            .setDisplayName(name)
            .build()

        user.updateProfile(profileUpdates)

        // =========================
        // 🔥 2. UPDATE DATABASE (IMPORTANT)
        // =========================
        val uid = user.uid

        dbRef.child("users")
            .child(uid)
            .child("name")
            .setValue(name)

        // =========================
        // 🔥 3. SAVE IMAGE LOCALLY
        // =========================
        imageBitmap?.let {
            saveImageToInternalStorage(it)
        }

        Toast.makeText(this, "Profile Updated", Toast.LENGTH_SHORT).show()
        finish()
    }

    // ====================================================
    // IMAGE SAVE
    // ====================================================
    private fun saveImageToInternalStorage(bitmap: Bitmap) {

        val file = File(filesDir, IMAGE_FILE_NAME)

        FileOutputStream(file).use { fos ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, 80, fos)
        }

        getSharedPreferences("profile_prefs", Context.MODE_PRIVATE)
            .edit()
            .putString("image_path", file.absolutePath)
            .apply()
    }

    // ====================================================
    // LOAD IMAGE
    // ====================================================
    private fun loadSavedImage() {

        val path = getSharedPreferences("profile_prefs", Context.MODE_PRIVATE)
            .getString("image_path", null)

        path?.let {
            val file = File(it)
            if (file.exists()) {
                binding.profileIv.setImageURI(Uri.fromFile(file))
            }
        }
    }

    // ====================================================
    // BITMAP OPTIMIZATION
    // ====================================================
    private fun getBitmapFromUri(uri: Uri): Bitmap {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val source = ImageDecoder.createSource(contentResolver, uri)
            ImageDecoder.decodeBitmap(source)
        } else {
            MediaStore.Images.Media.getBitmap(contentResolver, uri)
        }
    }
}
