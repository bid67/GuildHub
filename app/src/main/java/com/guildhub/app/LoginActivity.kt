package com.guildhub.app

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.util.Patterns
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.guildhub.app.databinding.ActivityLoginBinding

class LoginActivity : AppCompatActivity() {
    private lateinit var b: ActivityLoginBinding
    private val auth = FirebaseAuth.getInstance()
    private val tag = "LoginLifecycle"

    override fun onCreate(s: Bundle?) {
        super.onCreate(s); Log.d(tag, "onCreate")
        b = ActivityLoginBinding.inflate(layoutInflater); setContentView(b.root)
        b.card.capWidth(480)

        b.btnLogin.setOnClickListener {
            val (e, p) = input() ?: return@setOnClickListener
            setLoading(true)
            auth.signInWithEmailAndPassword(e, p).addOnCompleteListener {
                if (it.isSuccessful) goMain() else { setLoading(false); toast(AuthErrors.message(it.exception)) }
            }
        }
        b.btnRegister.setOnClickListener { startActivity(Intent(this, RegisterActivity::class.java)) }
    }

    private fun setLoading(on: Boolean) {
        b.progress.visibility = if (on) View.VISIBLE else View.GONE
        b.btnLogin.isEnabled = !on; b.btnRegister.isEnabled = !on
    }

    private fun input(): Pair<String, String>? {
        val e = b.etEmail.text.toString().trim(); val p = b.etPassword.text.toString()
        if (!Patterns.EMAIL_ADDRESS.matcher(e).matches()) { b.etEmail.error = "Invalid email"; return null }
        if (p.length < 6) { b.etPassword.error = "Min. 6 characters"; return null }
        return e to p
    }

    private fun goMain() {
        startActivity(Intent(this, MainActivity::class.java)); finish()
    }
    private fun toast(m: String) = Toast.makeText(this, m, Toast.LENGTH_LONG).show()

    override fun onStart() {
        super.onStart(); Log.d(tag, "onStart")
        if (auth.currentUser != null) goMain()   // session persists across app restarts
    }
    override fun onResume() { super.onResume(); Log.d(tag, "onResume") }
    override fun onPause() { super.onPause(); Log.d(tag, "onPause") }
    override fun onStop() { super.onStop(); Log.d(tag, "onStop") }
    override fun onDestroy() { super.onDestroy(); Log.d(tag, "onDestroy") }
}
