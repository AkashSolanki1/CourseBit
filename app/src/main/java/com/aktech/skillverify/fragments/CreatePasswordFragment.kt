package com.aktech.skillverify.fragments

import android.content.Intent
import android.os.Bundle
import android.text.InputType
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.aktech.skillverify.R
import com.aktech.skillverify.activities.DetailsActivity
import com.aktech.skillverify.activities.MainActivity
import com.aktech.skillverify.models.AuthViewModel
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import com.google.firebase.auth.FirebaseAuth

class CreatePasswordFragment : Fragment(R.layout.fragment_create_password) {

    private lateinit var viewModel: AuthViewModel
    private val auth = FirebaseAuth.getInstance()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel = ViewModelProvider(requireActivity())[AuthViewModel::class.java]

        val tvTitle = view.findViewById<TextView>(R.id.tvTitle)
        val tilInput = view.findViewById<TextInputLayout>(R.id.tilInput)
        val etInput = view.findViewById<TextInputEditText>(R.id.etInput)
        val btnContinue = view.findViewById<MaterialButton>(R.id.btnContinue)

// 🔐 Password UI setup
        val backbutton=view.findViewById<Button>(R.id.btnBack)
        backbutton.setOnClickListener {
            findNavController().popBackStack()
        }
        tvTitle.text = "Enter Password"

        tilInput.hint = "Password"
        tilInput.endIconMode = TextInputLayout.END_ICON_PASSWORD_TOGGLE
        tilInput.setEndIconTintList(
            ContextCompat.getColorStateList(requireContext(), R.color.primary) // optional
        )

        etInput.inputType =
            InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
        btnContinue.setOnClickListener {

            val password = etInput.text.toString().trim()
            val email = viewModel.email

            if (password.length < 6) {
                etInput.error = "Minimum 6 characters"
                return@setOnClickListener
            }

            auth.createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener {
                    // ✅ Go to details screen (not MainActivity)
                    startActivity(Intent(requireContext(), DetailsActivity::class.java))
                    requireActivity().finish()
                }

                .addOnFailureListener { exception ->

                    if (exception.message?.contains("email address is already in use") == true) {
                        // 👤 User already exists → send reset password email
                        auth.sendPasswordResetEmail(email)
                            .addOnSuccessListener {
                                Toast.makeText(
                                    requireContext(),
                                    "Account already exists. Password reset email sent.",
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                            .addOnFailureListener {
                                Toast.makeText(
                                    requireContext(),
                                    it.message,
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                    } else {
                        Toast.makeText(requireContext(), exception.message, Toast.LENGTH_SHORT).show()
                    }
                }
        }
    }
}
