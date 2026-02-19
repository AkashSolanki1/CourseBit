package com.aktech.skillverify.fragments

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.*
import android.widget.PopupMenu
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.aktech.skillverify.R
import com.aktech.skillverify.activities.AuthActivity
import com.aktech.skillverify.activities.EditProfileBottomSheet
import com.aktech.skillverify.activities.HistoryCert
import com.aktech.skillverify.databinding.FragmentProfileBinding
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.MobileAds
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*

import java.io.File

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    private val auth by lazy { FirebaseAuth.getInstance() }
    private val dbRef by lazy { FirebaseDatabase.getInstance().reference }

    private var userListener: ValueEventListener? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        _binding = FragmentProfileBinding.inflate(inflater, container, false)

        MobileAds.initialize(requireContext())
        binding.adView.loadAd(AdRequest.Builder().build())

        setupClicks()
        setupMenuClick()
        observeUserData()

        return binding.root
    }

    // ====================================================
    // 🔥 REAL-TIME USER DATA (OPTIMIZED)
    // ====================================================
    private fun observeUserData() {

        val uid = auth.currentUser?.uid
        if (uid == null) {
            Toast.makeText(requireContext(), "User not logged in", Toast.LENGTH_SHORT).show()
            return
        }

        val userRef = dbRef.child("users").child(uid)

        userListener = object : ValueEventListener {

            override fun onDataChange(snapshot: DataSnapshot) {

                val name = snapshot.child("name").value?.toString()
                val email = snapshot.child("email").value?.toString()

                binding.fullnametv.text = name ?: "User"
                binding.emailtv.text = email ?: ""
            }

            override fun onCancelled(error: DatabaseError) {
                binding.fullnametv.text = "User"
            }
        }

        userRef.addValueEventListener(userListener!!)
    }

    // ====================================================
    // 🔥 LOCAL IMAGE (OPTIMIZED)
    // ====================================================
    private fun loadLocalImage() {

        val path = requireContext()
            .getSharedPreferences("profile_prefs", Context.MODE_PRIVATE)
            .getString("image_path", null)

        if (path != null) {
            val file = File(path)
            if (file.exists()) {
                binding.profileIv.setImageURI(android.net.Uri.fromFile(file))
            }
        }
    }

    override fun onResume() {
        super.onResume()
        loadLocalImage()
    }

    // ====================================================
    // CLICK HANDLING
    // ====================================================
    private fun setupClicks() {
        binding.logoutCv.setOnClickListener { logout() }
        binding.editProfileCv.setOnClickListener { openEditProfile() }
    }

    private fun setupMenuClick() {
        binding.ivMenu.setOnClickListener { showPopupMenu() }
    }

    private fun showPopupMenu() {
        PopupMenu(requireContext(), binding.ivMenu).apply {

            menuInflater.inflate(R.menu.menu_top, menu)

            setOnMenuItemClickListener {
                when (it.itemId) {

                    R.id.bottomeditprofile -> {
                        openEditProfile()
                        true
                    }

                    R.id.certificates -> {
                        startActivity(
                            Intent(requireContext(), HistoryCert::class.java)
                        )
                        true
                    }

                    else -> false
                }
            }
            show()
        }
    }

    private fun openEditProfile() {
        startActivity(
            Intent(requireContext(), EditProfileBottomSheet::class.java)
        )
    }

    private fun logout() {
        auth.signOut()

        startActivity(
            Intent(requireContext(), AuthActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            }
        )
    }

    // ====================================================
    // 🔥 CLEANUP (IMPORTANT)
    // ====================================================
    override fun onDestroyView() {
        super.onDestroyView()

        // Remove Firebase listener
        val uid = auth.currentUser?.uid
        if (uid != null && userListener != null) {
            dbRef.child("users").child(uid)
                .removeEventListener(userListener!!)
        }

        // Destroy AdView
        binding.adView.destroy()

        _binding = null
    }
}
