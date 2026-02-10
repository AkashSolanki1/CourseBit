package com.aktech.skillverify.utils

import android.content.Context
import android.content.Intent
import android.widget.Toast
import com.aktech.skillverify.activities.AuthActivity
import com.aktech.skillverify.models.SessionManager

fun requireLogin(context: Context, action: () -> Unit) {
    if (SessionManager.isGuest) {
        Toast.makeText(
            context,
            "Please login to continue",
            Toast.LENGTH_SHORT
        ).show()

        context.startActivity(
            Intent(context, AuthActivity::class.java)
        )
    } else {
        action()
    }
}
