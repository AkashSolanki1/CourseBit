package com.aktech.skillverify.activities

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.aktech.skillverify.R
import com.aktech.skillverify.adapters.CertificateAdapter
import com.aktech.skillverify.models.CertificateModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

class HistoryCert : AppCompatActivity() {

    private val certList = mutableListOf<CertificateModel>()
    private lateinit var adapter: CertificateAdapter
    private lateinit var certRecycler: RecyclerView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_history_cert)

        certRecycler = findViewById(R.id.certRecycler)

        adapter = CertificateAdapter(certList) { model ->
            openCertificate(model)
        }

        certRecycler.layoutManager = LinearLayoutManager(this)
        certRecycler.adapter = adapter

        loadCertificates()
    }

    private fun loadCertificates() {

        val currentUid = FirebaseAuth.getInstance().uid ?: return

        FirebaseDatabase.getInstance().reference
            .child("certificates")
            .get()
            .addOnSuccessListener { snapshot ->

                certList.clear()

                for (certSnap in snapshot.children) {

                    val cert = certSnap.getValue(CertificateModel::class.java)

                    if (cert != null && cert.uid == currentUid) {

                        certList.add(
                            cert.copy(
                                certificateKey = certSnap.key ?: ""
                            )
                        )
                    }
                }

                certList.sortByDescending { it.issuedAt }

                if (certList.isEmpty()) {
                    Toast.makeText(
                        this,
                        "No certificates found",
                        Toast.LENGTH_SHORT
                    ).show()
                }

                adapter.notifyDataSetChanged()
            }
            .addOnFailureListener {
                Toast.makeText(
                    this,
                    "Failed to load certificates",
                    Toast.LENGTH_SHORT
                ).show()
            }
    }

    private fun openCertificate(model: CertificateModel) {

        val intent = Intent(this, QuizResultActivity::class.java)

        intent.putExtra("FROM_HISTORY", true)
        intent.putExtra("CERT_KEY", model.certificateKey)
        intent.putExtra("COURSE_NAME", model.name)      // using name
        intent.putExtra("PERCENTAGE", model.percentage)
        intent.putExtra("STUDENT_NAME", model.name)    // adjust if needed

        startActivity(intent)
    }
}
