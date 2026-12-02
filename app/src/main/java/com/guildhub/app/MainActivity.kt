package com.guildhub.app

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.auth.FirebaseAuth
import com.guildhub.app.databinding.ActivityMainBinding

/** Store home: pick a game, open order history or profile. */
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

        b.rvGames.layoutManager = LinearLayoutManager(this)
        b.rvGames.adapter = GameAdapter(Catalog.games) { g ->
            startActivity(Intent(this, TopUpActivity::class.java).putExtra("game", g.id))
        }
        b.btnOrders.setOnClickListener { startActivity(Intent(this, OrdersActivity::class.java)) }
        b.btnProfile.setOnClickListener { startActivity(Intent(this, ProfileActivity::class.java)) }
    }
    private fun goLogin() { startActivity(Intent(this, LoginActivity::class.java)); finish() }

    override fun onStart() { super.onStart(); Log.d(tag, "onStart") }
    override fun onResume() { super.onResume(); Log.d(tag, "onResume") }
    override fun onPause() { super.onPause(); Log.d(tag, "onPause") }
    override fun onStop() { super.onStop(); Log.d(tag, "onStop") }
    override fun onDestroy() { super.onDestroy(); Log.d(tag, "onDestroy") }
}
