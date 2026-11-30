package com.guildhub.app

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.util.Patterns
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.guildhub.app.databinding.ActivityLoginBinding

class LoginActivity : AppCompatActivity() {
    private lateinit var b: ActivityLoginBinding
    private val auth = FirebaseAuth.getInstance()
    private val tag = "LoginLifecycle"

    private val googleLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { r ->
        try {
            val acct = GoogleSignIn.getSignedInAccountFromIntent(r.data).getResult(ApiException::class.java)
            auth.signInWithCredential(GoogleAuthProvider.getCredential(acct.idToken, null))
                .addOnCompleteListener { if (it.isSuccessful) goMain() else toast(it.exception?.message) }
        } catch (e: ApiException) { toast("Google sign-in failed: ${e.statusCode}") }
    }

    override fun onCreate(s: Bundle?) {
        super.onCreate(s); Log.d(tag, "onCreate")
        b = ActivityLoginBinding.inflate(layoutInflater); setContentView(b.root)

        b.btnLogin.setOnClickListener {
            val (e, p) = input() ?: return@setOnClickListener
            auth.signInWithEmailAndPassword(e, p).addOnCompleteListener {
                if (it.isSuccessful) goMain() else toast(it.exception?.message)
            }
        }
        b.btnRegister.setOnClickListener {
            val (e, p) = input() ?: return@setOnClickListener
            auth.createUserWithEmailAndPassword(e, p).addOnCompleteListener {
                if (it.isSuccessful) goMain() else toast(it.exception?.message)
            }
        }
        b.btnGoogle.setOnClickListener {
            val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestIdToken(getString(resources.getIdentifier("default_web_client_id", "string", packageName)))
                .requestEmail().build()
            val client = GoogleSignIn.getClient(this, gso)
            client.signOut().addOnCompleteListener { googleLauncher.launch(client.signInIntent) }
        }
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
    private fun toast(m: String?) = Toast.makeText(this, m ?: "Error", Toast.LENGTH_LONG).show()

    override fun onStart() {
        super.onStart(); Log.d(tag, "onStart")
        if (auth.currentUser != null) goMain()   // session persists across app restarts
    }
    override fun onResume() { super.onResume(); Log.d(tag, "onResume") }
    override fun onPause() { super.onPause(); Log.d(tag, "onPause") }
    override fun onStop() { super.onStop(); Log.d(tag, "onStop") }
    override fun onDestroy() { super.onDestroy(); Log.d(tag, "onDestroy") }
}
