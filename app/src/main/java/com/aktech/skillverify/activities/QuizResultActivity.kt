package com.aktech.skillverify.activities

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Color
import android.net.Uri
import android.os.*
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.FileProvider
import com.aktech.skillverify.R
import com.aktech.skillverify.utils.CertificateUtils
import com.google.android.material.progressindicator.CircularProgressIndicator
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import java.io.File
import java.util.concurrent.Executors

class QuizResultActivity : AppCompatActivity() {

    private var studentName = ""
    private var courseName = ""
    private var percentage = 0
    private var certKey = ""
    private var previewBitmap: Bitmap? = null
    private var fromHistory = false

    private val executor = Executors.newSingleThreadExecutor()
    private val handler = Handler(Looper.getMainLooper())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_quiz_result)

        // 🔥 Check source
        fromHistory = intent.getBooleanExtra("FROM_HISTORY", false)

        courseName = intent.getStringExtra("COURSE_NAME") ?: "Course"
        percentage = intent.getIntExtra("PERCENTAGE", 0)
        studentName = intent.getStringExtra("STUDENT_NAME") ?: ""
        certKey = intent.getStringExtra("CERT_KEY") ?: ""

        val score = intent.getIntExtra("SCORE", 0)
        val total = intent.getIntExtra("TOTAL", 0)

        val scoreTitle = findViewById<TextView>(R.id.score_title)
        val scoreSubtitle = findViewById<TextView>(R.id.score_subtitle)
        val progress = findViewById<CircularProgressIndicator>(R.id.score_progress_indicator)
        val progressText = findViewById<TextView>(R.id.score_progress_text)

        val certificatePreview = findViewById<ImageView>(R.id.certificate_preview)
        val certificateActions = findViewById<LinearLayout>(R.id.certificate_actions)
        val downloadBtn = findViewById<Button>(R.id.download_certificate_btn)
        val shareBtn = findViewById<Button>(R.id.share_whatsapp_btn)
        val retryBtn = findViewById<Button>(R.id.try_again_btn)

        progress.progress = percentage
        progressText.text = "$percentage%"

        if (!fromHistory) {
            scoreSubtitle.text = "$score out of $total questions are correct"
        } else {
            scoreSubtitle.text = "Certificate History"
        }

        if (percentage >= 60) {

            scoreTitle.text = "Congratulations! 🎉"
            scoreTitle.setTextColor(Color.parseColor("#2E7D32"))

            certificatePreview.visibility = View.VISIBLE
            certificateActions.visibility = View.VISIBLE
            retryBtn.visibility = View.GONE

            if (fromHistory) {
                // 🔥 Just generate bitmap (NO SAVE)
                generatePreviewOnly(certificatePreview)
            } else {
                // 🔥 Generate + Save
                fetchStudentName { name ->
                    studentName = name
                    generatePreviewAndSave(certificatePreview)
                }
            }

            downloadBtn.setOnClickListener { downloadImage() }
            shareBtn.setOnClickListener { shareImage() }

        } else {
            scoreTitle.text = "Try Again 😕"
            scoreTitle.setTextColor(Color.RED)

            certificatePreview.visibility = View.GONE
            certificateActions.visibility = View.GONE
            retryBtn.visibility = View.VISIBLE

            retryBtn.setOnClickListener { finish() }
        }
    }

    // =====================================================
    // 🔥 GENERATE + SAVE (ONLY WHEN QUIZ FINISHED)
    // =====================================================
    private fun generatePreviewAndSave(imageView: ImageView) {
        executor.execute {

            certKey = CertificateUtils.generateCertificateKey()

            val qr = CertificateUtils.generateQrBitmap(
                CertificateUtils.getVerifyUrl(certKey)
            )

            previewBitmap = CertificateUtils.generateCertificateBitmap(
                this,
                studentName,
                courseName,
                certKey,
                qr
            )

            val user = FirebaseAuth.getInstance().currentUser
            if (user != null) {
                CertificateUtils.saveCertificate(
                    user.uid,
                    studentName,
                    percentage,
                    certKey
                )
            }

            handler.post {
                imageView.setImageBitmap(previewBitmap)
            }
        }
    }

    // =====================================================
    // 🔥 GENERATE ONLY (FROM HISTORY)
    // =====================================================
    private fun generatePreviewOnly(imageView: ImageView) {
        executor.execute {

            val qr = CertificateUtils.generateQrBitmap(
                CertificateUtils.getVerifyUrl(certKey)
            )

            previewBitmap = CertificateUtils.generateCertificateBitmap(
                this,
                studentName,
                courseName,
                certKey,
                qr
            )

            handler.post {
                imageView.setImageBitmap(previewBitmap)
            }
        }
    }

    // =====================================================
    // DOWNLOAD
    // =====================================================
    private fun downloadImage() {
        if (previewBitmap == null) return

        executor.execute {

            val file = CertificateUtils.generateCertificateImage(
                previewBitmap!!,
                certKey
            )

            handler.post {
                notifyDownload(file)
                Toast.makeText(
                    this,
                    "Certificate saved in Downloads/SkillVerify",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    // =====================================================
    // SHARE
    // =====================================================
    private fun shareImage() {
        if (previewBitmap == null) return

        executor.execute {

            val file = CertificateUtils.generateCertificateImage(
                previewBitmap!!,
                certKey
            )

            handler.post {
                notifyDownload(file)
                shareOnWhatsApp(file)
            }
        }
    }

    private fun shareOnWhatsApp(file: File) {
        val uri = FileProvider.getUriForFile(
            this,
            "$packageName.provider",
            file
        )

        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            setPackage("com.whatsapp")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        startActivity(intent)
    }

    private fun notifyDownload(file: File) {
        sendBroadcast(
            Intent(Intent.ACTION_MEDIA_SCANNER_SCAN_FILE).apply {
                data = Uri.fromFile(file)
            }
        )
    }

    private fun fetchStudentName(onResult: (String) -> Unit) {
        val uid = FirebaseAuth.getInstance().uid ?: return
        FirebaseDatabase.getInstance().reference
            .child("users")
            .child(uid)
            .child("name")
            .get()
            .addOnSuccessListener {
                onResult(it.value?.toString() ?: "")
            }
    }
}
