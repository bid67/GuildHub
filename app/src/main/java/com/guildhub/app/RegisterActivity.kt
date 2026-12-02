package com.guildhub.app

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.util.Patterns
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.UserProfileChangeRequest
import com.guildhub.app.databinding.ActivityRegisterBinding

/** Separate sign-up screen: guild name, email, password, confirm password. */
class RegisterActivity : AppCompatActivity() {
    private lateinit var b: ActivityRegisterBinding
    private val auth = FirebaseAuth.getInstance()
    private val tag = "RegisterLifecycle"

    override fun onCreate(s: Bundle?) {
        super.onCreate(s); Log.d(tag, "onCreate")
        b = ActivityRegisterBinding.inflate(layoutInflater); setContentView(b.root)
        b.card.capWidth(480)

        b.btnBackLogin.setOnClickListener { finish() }
        b.btnRegister.setOnClickListener {
            val name = b.etName.text.toString().trim()
            val email = b.etEmail.text.toString().trim()
            val pass = b.etPassword.text.toString()
            val confirm = b.etConfirm.text.toString()
            if (name.length < 2) { b.etName.error = "Enter your guild name (2+ characters)"; return@setOnClickListener }
            if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) { b.etEmail.error = "Invalid email"; return@setOnClickListener }
            if (pass.length < 6) { b.etPassword.error = "Min. 6 characters"; return@setOnClickListener }
            if (pass != confirm) { b.etConfirm.error = "Passwords do not match"; return@setOnClickListener }

            setLoading(true)
            auth.createUserWithEmailAndPassword(email, pass).addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val req = UserProfileChangeRequest.Builder().setDisplayName(name).build()
                    val user = task.result?.user
                    if (user != null) user.updateProfile(req).addOnCompleteListener { goMain() } else goMain()
                } else {
                    setLoading(false)
                    Toast.makeText(this, AuthErrors.message(task.exception), Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun setLoading(on: Boolean) {
        b.progress.visibility = if (on) View.VISIBLE else View.GONE
        b.btnRegister.isEnabled = !on; b.btnBackLogin.isEnabled = !on
    }

    private fun goMain() {
        startActivity(Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK))
    }

    override fun onStart() { super.onStart(); Log.d(tag, "onStart") }
    override fun onResume() { super.onResume(); Log.d(tag, "onResume") }
    override fun onPause() { super.onPause(); Log.d(tag, "onPause") }
    override fun onStop() { super.onStop(); Log.d(tag, "onStop") }
    override fun onDestroy() { super.onDestroy(); Log.d(tag, "onDestroy") }
}
