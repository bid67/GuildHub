package com.guildhub.app

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.guildhub.app.databinding.ActivityMainBinding

/** Store home: pick a game, open order history, logout. */
class MainActivity : AppCompatActivity() {
    private lateinit var b: ActivityMainBinding
    private val tag = "MainLifecycle"

    override fun onCreate(s: Bundle?) {
        super.onCreate(s); Log.d(tag, "onCreate")
        val user = FirebaseAuth.getInstance().currentUser
        if (user == null) { goLogin(); return }          // auth guard
        b = ActivityMainBinding.inflate(layoutInflater); setContentView(b.root)
        val name = user.displayName?.takeIf { it.isNotBlank() } ?: user.email?.takeIf { it.isNotBlank() } ?: "Guildmaster"
        b.tvWelcome.text = "Welcome, $name"
        b.cardMlbb.setOnClickListener { openGame("mlbb") }
        b.cardValorant.setOnClickListener { openGame("valorant") }
        b.btnOrders.setOnClickListener { startActivity(Intent(this, OrdersActivity::class.java)) }
        b.btnLogout.setOnClickListener { FirebaseAuth.getInstance().signOut(); goLogin() }
    }
    private fun openGame(id: String) =
        startActivity(Intent(this, TopUpActivity::class.java).putExtra("game", id))
    private fun goLogin() { startActivity(Intent(this, LoginActivity::class.java)); finish() }

    override fun onStart() { super.onStart(); Log.d(tag, "onStart") }
    override fun onResume() { super.onResume(); Log.d(tag, "onResume") }
    override fun onPause() { super.onPause(); Log.d(tag, "onPause") }
    override fun onStop() { super.onStop(); Log.d(tag, "onStop") }
    override fun onDestroy() { super.onDestroy(); Log.d(tag, "onDestroy") }
}
