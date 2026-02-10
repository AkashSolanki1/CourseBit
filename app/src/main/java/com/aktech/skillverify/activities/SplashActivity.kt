package com.aktech.skillverify.activities

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.animation.AccelerateDecelerateInterpolator
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import com.aktech.skillverify.R
import com.aktech.skillverify.models.SessionManager
import com.aktech.skillverify.models.UserMode
import com.google.firebase.auth.FirebaseAuth

class SplashActivity : AppCompatActivity() {

    private lateinit var appLogo: ImageView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        appLogo = findViewById(R.id.appLogo)

        startLogoAnimation()

        Handler(Looper.getMainLooper()).postDelayed({
            navigateNext()
        }, 1800)
    }

    private fun startLogoAnimation() {
        appLogo.scaleX = 0.8f
        appLogo.scaleY = 0.8f

        appLogo.animate()
            .scaleX(1f)
            .scaleY(1f)
            .setDuration(800)
            .setInterpolator(AccelerateDecelerateInterpolator())
            .start()
    }

    private fun navigateNext() {
        val user = FirebaseAuth.getInstance().currentUser

        if (user != null) {
            SessionManager.userMode = UserMode.LOGGED_IN
            startActivity(Intent(this, MainActivity::class.java))
        } else {
            startActivity(Intent(this, AuthActivity::class.java))
        }
        finish()
    }
}
