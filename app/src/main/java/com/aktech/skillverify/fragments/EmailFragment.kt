package com.aktech.skillverify.fragments

import android.os.Bundle
import android.text.InputType
import android.util.Patterns
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.aktech.skillverify.R
import com.aktech.skillverify.models.AuthViewModel
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import com.google.firebase.auth.FirebaseAuth

class EmailFragment : Fragment(R.layout.fragment_email) {

    private lateinit var viewModel: AuthViewModel
    private val auth = FirebaseAuth.getInstance()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel = ViewModelProvider(requireActivity())[AuthViewModel::class.java]

        val tvTitle = view.findViewById<TextView>(R.id.tvTitle)
        val tilInput = view.findViewById<TextInputLayout>(R.id.tilInput)
        val etInput = view.findViewById<TextInputEditText>(R.id.etInput)
        val btnContinue = view.findViewById<MaterialButton>(R.id.btnContinue)
        val backbutton=view.findViewById<Button>(R.id.btnBack)
        backbutton.setOnClickListener {
            findNavController().popBackStack()
        }
        tvTitle.text = "Enter your email"
        tilInput.hint = "Email address"
        tilInput.endIconMode = TextInputLayout.END_ICON_NONE

        etInput.inputType =
            InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS

        btnContinue.setOnClickListener {
            val email = etInput.text?.toString()?.trim().orEmpty()

            if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                tilInput.error = "Enter a valid email"
                return@setOnClickListener
            }

            tilInput.error = null
            viewModel.email = email

            // 🔥 Check account type
            auth.fetchSignInMethodsForEmail(email)
                .addOnSuccessListener { result ->
                    val methods = result.signInMethods ?: emptyList()

                    when {
                        methods.contains("password") -> {
                            findNavController()
                                .navigate(R.id.action_email_to_login)
                        }

                        methods.contains("google.com") -> {
                            Toast.makeText(
                                requireContext(),
                                "This email is linked with Google. Please login with Google.",
                                Toast.LENGTH_LONG
                            ).show()
                        }

                        else -> {
                            findNavController()
                                .navigate(R.id.action_email_to_createPassword)
                        }
                    }
                }
                .addOnFailureListener {
                    Toast.makeText(
                        requireContext(),
                        it.message ?: "Something went wrong",
                        Toast.LENGTH_SHORT
                    ).show()
                }
        }
    }
}
