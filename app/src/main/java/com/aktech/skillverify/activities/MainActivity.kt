package com.aktech.skillverify.activities

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import com.aktech.skillverify.R
import com.aktech.skillverify.databinding.ActivityMainBinding
import com.aktech.skillverify.fragments.HomeFragment
import com.aktech.skillverify.fragments.SearchFragment
import com.aktech.skillverify.fragments.ProfileFragment
import com.aktech.skillverify.models.SessionManager

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private val homeFragment = HomeFragment()
    private val searchFragment = SearchFragment()
    private val profileFragment = ProfileFragment()

    private var activeFragment: Fragment = homeFragment

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        setToolbarVisibility(false)

        supportFragmentManager.beginTransaction()
            .add(binding.framelayoutfl.id, profileFragment, "Profile").hide(profileFragment)
            .add(binding.framelayoutfl.id, searchFragment, "Search").hide(searchFragment)
            .add(binding.framelayoutfl.id, homeFragment, "Home")
            .commit()

        activeFragment = homeFragment

        binding.bottomviewnavigation.setOnItemSelectedListener { menuItem ->

            if (SessionManager.isGuest &&
                (
                        menuItem.itemId == R.id.bottomprofile)
            ) {
                startActivity(Intent(this, AuthActivity::class.java))
                return@setOnItemSelectedListener false
            }

            when (menuItem.itemId) {

                R.id.bottomhome -> {
                    setToolbarVisibility(false)
                    binding.toolbartitletv.text = "Home"
                    switchFragment(homeFragment)
                }

                R.id.bottomsearch -> {
                    setToolbarVisibility(false)
                    binding.toolbartitletv.text = "Search"
                    switchFragment(searchFragment)
                }

                R.id.bottomprofile -> {
                    setToolbarVisibility(true)
                    binding.toolbarrl.setBackgroundResource(R.drawable.toolbar_bg01)
                    binding.toolbartitletv.text = "Profile"
                    switchFragment(profileFragment)
                }
            }
            true
        }
    }

    private fun switchFragment(targetFragment: Fragment) {
        if (activeFragment == targetFragment) return

        supportFragmentManager.beginTransaction()
            .hide(activeFragment)
            .show(targetFragment)
            .commit()

        activeFragment = targetFragment
    }

    private fun setToolbarVisibility(visible: Boolean) {
        binding.toolbarrl.visibility = if (visible) View.VISIBLE else View.GONE
    }
}
