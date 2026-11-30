package com.guildhub.app

import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase

object Db {
    /**
     * Leave empty to use the URL from google-services.json.
     * If orders never save, paste the URL shown at the top of
     * Firebase Console > Realtime Database > Data, e.g.
     * "https://guildhub-xxxx-default-rtdb.asia-southeast1.firebasedatabase.app"
     */
    private const val DB_URL = ""

    fun ordersRef(uid: String): DatabaseReference {
        val db = if (DB_URL.isBlank()) FirebaseDatabase.getInstance() else FirebaseDatabase.getInstance(DB_URL)
        return db.getReference("users").child(uid).child("orders")
    }
}
