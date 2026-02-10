package com.aktech.skillverify.utils

import android.content.Context
import android.graphics.*
import android.os.Environment
import androidx.core.content.res.ResourcesCompat
import com.aktech.skillverify.R
import com.google.firebase.database.FirebaseDatabase
import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.*

object CertificateUtils {

    fun generateCertificateKey(): String =
        "${(1000..9999).random()}-${(1000..9999).random()}-${(1000..9999).random()}-${(1000..9999).random()}"

    fun getVerifyUrl(certKey: String): String =
        "https://coursbit.com/verify?key=$certKey"

    fun generateQrBitmap(text: String): Bitmap {
        val size = 300
        val matrix = QRCodeWriter().encode(text, BarcodeFormat.QR_CODE, size, size)
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.RGB_565)

        for (x in 0 until size)
            for (y in 0 until size)
                bitmap.setPixel(x, y, if (matrix[x, y]) Color.BLACK else Color.WHITE)

        return bitmap
    }

    // ---------- CERTIFICATE BITMAP ----------

    fun generateCertificateBitmap(
        context: Context,
        studentName: String,
        courseName: String,
        certKey: String,
        qrBitmap: Bitmap
    ): Bitmap {

        val template = BitmapFactory.decodeResource(
            context.resources,
            R.drawable.certificate
        ).copy(Bitmap.Config.ARGB_8888, true)

        val w = template.width.toFloat()
        val h = template.height.toFloat()

        val canvas = Canvas(template)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        paint.color = Color.BLACK

        // Student Name
        paint.textAlign = Paint.Align.CENTER
        paint.textSize = h * 0.059f
        paint.typeface = Typeface.DEFAULT_BOLD
        canvas.drawText(studentName, w * 0.5f, h * 0.35f, paint)

        // Course Name
        paint.textSize = h * 0.045f
        canvas.drawText(courseName, w * 0.5f, h * 0.51f, paint)

        // Signature
        paint.textAlign = Paint.Align.LEFT
        paint.textSize = h * 0.05f
        paint.typeface = ResourcesCompat.getFont(context, R.font.signature)
        canvas.drawText(studentName, w * 0.22f, h * 0.75f, paint)

        // QR Code
        val qrSize = w * 0.14f
        val qrX = w * 0.06f
        val qrY = h * 0.68f

        val qrScaled = Bitmap.createScaledBitmap(
            qrBitmap,
            qrSize.toInt(),
            qrSize.toInt(),
            false
        )
        canvas.drawBitmap(qrScaled, qrX, qrY, null)

        // Certificate Key
        paint.typeface = Typeface.DEFAULT
        paint.textSize = h * 0.022f
        canvas.drawText(certKey, qrX, qrY + qrSize + (h * 0.03f), paint)

        // Date
        val date = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date())
        paint.textAlign = Paint.Align.CENTER
        canvas.drawText("Date of Issue: $date", w * 0.5f, h * 0.92f, paint)

        return template
    }

    // ---------- SAVE IMAGE ----------

    fun generateCertificateImage(
        bitmap: Bitmap,
        certKey: String
    ): File {

        val folder = File(
            Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS),
            "SkillVerify"
        )
        if (!folder.exists()) folder.mkdirs()

        val file = File(folder, "Coursbit_Certificate_$certKey.png")

        FileOutputStream(file).use {
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)
        }

        return file
    }

    // ---------- FIREBASE ----------

    fun saveCertificate(uid: String, name: String, percentage: Int, certKey: String) {
        FirebaseDatabase.getInstance().reference
            .child("certificates")
            .child(certKey)
            .setValue(
                mapOf(
                    "uid" to uid,
                    "name" to name,
                    "percentage" to percentage,
                    "issuedAt" to System.currentTimeMillis()
                )
            )
    }
}
