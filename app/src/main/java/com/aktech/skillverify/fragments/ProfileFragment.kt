package com.aktech.skillverify.fragments

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.PopupMenu
import androidx.fragment.app.Fragment
import com.aktech.skillverify.R
import com.aktech.skillverify.activities.AuthActivity
import com.aktech.skillverify.activities.EditProfileBottomSheet
import com.aktech.skillverify.databinding.FragmentProfileBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.MobileAds


class ProfileFragment : Fragment() {

    private lateinit var binding: FragmentProfileBinding
    private val auth by lazy { FirebaseAuth.getInstance() }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentProfileBinding.inflate(inflater, container, false)
        MobileAds.initialize(requireContext())
        binding.adView.loadAd(AdRequest.Builder().build())
        setupClicks()
        setupMenuClick()
        loadUserData()

        return binding.root
    }

    override fun onResume() {
        super.onResume()
        loadUserData() // 🔥 refresh after edit
    }

    private fun loadUserData() {
        val user = auth.currentUser ?: return
        binding.fullnametv.text = user.displayName ?: "User"
        binding.emailtv.text = user.email ?: ""
        // photo handled later if you add Glide/Picasso
    }

    private fun setupClicks() {
        binding.logoutCv.setOnClickListener { logout() }

        binding.editProfileCv.setOnClickListener {
            openEditProfile()
        }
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
                    R.id.bottompremium -> {
                        // TODO: open premium screen later
                        true
                    }
                    R.id.bottomrefer -> {
                        shareApp()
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

    private fun shareApp() {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(
                Intent.EXTRA_TEXT,
                "Check out SkillVerify app 🚀"
            )
        }
        startActivity(Intent.createChooser(intent, "Share via"))
    }

    private fun logout() {
        auth.signOut()
        startActivity(
            Intent(requireContext(), AuthActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            }
        )
    }
}
