package com.aktech.skillverify.fragments

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.EditText
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.aktech.skillverify.R
import com.aktech.skillverify.activities.MainActivity
import com.aktech.skillverify.models.AuthViewModel
import com.google.android.material.button.MaterialButton

class NameFragment : Fragment(R.layout.fragment_name) {

    private lateinit var viewModel: AuthViewModel

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel = ViewModelProvider(requireActivity())[AuthViewModel::class.java]

        val etInput = view.findViewById<EditText>(R.id.etInput)
        val btnContinue = view.findViewById<MaterialButton>(R.id.btnContinue)

        btnContinue.setOnClickListener {
            val name = etInput.text.toString().trim()

            if (name.length < 2) {
                etInput.error = "Enter your name"
                return@setOnClickListener
            }

            viewModel.name = name
            startActivity(Intent(requireContext(), MainActivity::class.java))
            requireActivity().finish()
        }
    }
}
