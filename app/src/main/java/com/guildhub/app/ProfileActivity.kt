package com.guildhub.app

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.firebase.auth.FirebaseAuth
import com.guildhub.app.databinding.ActivityProfileBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Shows the guild name and email; Logout lives here. */
class ProfileActivity : AppCompatActivity() {
    private lateinit var b: ActivityProfileBinding
    private val tag = "ProfileLifecycle"

    override fun onCreate(s: Bundle?) {
        super.onCreate(s); Log.d(tag, "onCreate")
        val user = FirebaseAuth.getInstance().currentUser
        if (user == null) { finish(); return }
        b = ActivityProfileBinding.inflate(layoutInflater); setContentView(b.root)
        b.card.capWidth(480)

        val name = user.displayName?.takeIf { it.isNotBlank() } ?: "Guildmaster"
        b.tvInitial.text = name.first().uppercase()
        b.tvName.text = name
        b.tvEmail.text = user.email ?: "No email"
        val created = user.metadata?.creationTimestamp
        b.tvSince.text = if (created != null)
            "Member since " + SimpleDateFormat("MMM d, yyyy", Locale.getDefault()).format(Date(created)) else ""

        b.btnBack.setOnClickListener { finish() }
        b.btnLogout.setOnClickListener {
            MaterialAlertDialogBuilder(this).setTitle("Leave the guild?").setMessage("You will be logged out.")
                .setPositiveButton("Log out") { _, _ ->
                    FirebaseAuth.getInstance().signOut()
                    startActivity(Intent(this, LoginActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK))
                }
                .setNegativeButton("Cancel", null).show()
        }
    }

    override fun onStart() { super.onStart(); Log.d(tag, "onStart") }
    override fun onResume() { super.onResume(); Log.d(tag, "onResume") }
    override fun onPause() { super.onPause(); Log.d(tag, "onPause") }
    override fun onStop() { super.onStop(); Log.d(tag, "onStop") }
    override fun onDestroy() { super.onDestroy(); Log.d(tag, "onDestroy") }
}
