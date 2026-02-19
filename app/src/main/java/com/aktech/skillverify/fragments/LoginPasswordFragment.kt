package com.aktech.skillverify.fragments

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.aktech.skillverify.R
import com.aktech.skillverify.activities.MainActivity
import com.aktech.skillverify.activities.DetailsActivity
import com.aktech.skillverify.models.SessionManager
import com.google.android.gms.auth.api.signin.*
import com.google.android.gms.common.api.ApiException
import com.google.firebase.auth.*
import com.google.firebase.firestore.FirebaseFirestore
import com.google.android.material.button.MaterialButton

class LoginPasswordFragment : Fragment(R.layout.fragment_login_password) {

    private lateinit var auth: FirebaseAuth
    private lateinit var googleSignInClient: GoogleSignInClient
    private lateinit var firestore: FirebaseFirestore

    // New Activity Result API
    private val launcher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->

        if (result.resultCode == Activity.RESULT_OK) {
            val data = result.data

            val task = GoogleSignIn.getSignedInAccountFromIntent(data)

            try {
                val account = task.getResult(ApiException::class.java)
                firebaseAuthWithGoogle(account.idToken!!)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val btnGoogle = view.findViewById<MaterialButton>(R.id.btnGoogle)
        val btnEmail = view.findViewById<MaterialButton>(R.id.btnEmail)

        auth = FirebaseAuth.getInstance()
        firestore = FirebaseFirestore.getInstance()

        // Google config
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(getString(R.string.default_web_client_id))
            .requestEmail()
            .build()

        googleSignInClient = GoogleSignIn.getClient(requireActivity(), gso)

        btnGoogle.setOnClickListener {
            signInWithGoogle()
        }

        btnEmail.setOnClickListener {
            findNavController().navigate(R.id.action_login_to_email)
        }
    }

    private fun signInWithGoogle() {
        googleSignInClient.signOut() // optional
        val signInIntent = googleSignInClient.signInIntent
        launcher.launch(signInIntent)
    }

    private fun firebaseAuthWithGoogle(idToken: String) {
        val credential = GoogleAuthProvider.getCredential(idToken, null)

        auth.signInWithCredential(credential)
            .addOnCompleteListener(requireActivity()) { task ->
                if (task.isSuccessful) {

                    val user = auth.currentUser

                    if (user != null) {
                        checkUserInFirestore(user.uid)
                    }

                } else {
                    // Handle error
                }
            }
    }

    private fun checkUserInFirestore(uid: String) {

        firestore.collection("users")
            .document(uid)
            .get()
            .addOnSuccessListener { document ->

                if (document.exists()) {
                    // Existing user
                    SessionManager.isGuest = false

                    startActivity(Intent(requireContext(), MainActivity::class.java))
                    requireActivity().finish()

                } else {
                    // New user → go to details page
                    startActivity(Intent(requireContext(), DetailsActivity::class.java))
                    requireActivity().finish()
                }

            }
            .addOnFailureListener {
                // Handle error
            }
    }
}
