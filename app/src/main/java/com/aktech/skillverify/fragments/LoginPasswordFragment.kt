package com.aktech.skillverify.fragments

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.aktech.skillverify.R
import com.aktech.skillverify.activities.MainActivity
import com.aktech.skillverify.models.SessionManager
import com.google.android.material.button.MaterialButton

class LoginPasswordFragment : Fragment(R.layout.fragment_login_password) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val btnGoogle = view.findViewById<MaterialButton>(R.id.btnGoogle)
        val tvEmail = view.findViewById<TextView>(R.id.tvEmailLogin)
        val tvGuest = view.findViewById<TextView>(R.id.tvGuest)
        val tvForgot = view.findViewById<TextView>(R.id.tvForgot)


        btnGoogle.setOnClickListener {
            // TODO: Google Sign-In
            SessionManager.isGuest = false
            startActivity(Intent(requireContext(), MainActivity::class.java))
            requireActivity().finish()
        }



        tvEmail.setOnClickListener {
            findNavController().navigate(R.id.action_login_to_email)
        }


        tvGuest.setOnClickListener {
            SessionManager.isGuest = true
            startActivity(Intent(requireContext(), MainActivity::class.java))
            requireActivity().finish()
        }


        tvForgot.setOnClickListener {
            findNavController().navigate(R.id.action_login_to_email)
        }
    }
}
