package com.example.travelapp.ui.utils
// FirebaseUtils.kt

import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.DatabaseReference

object FirebaseUtils {

    private const val DATABASE_URL = "https://my-travel-app-db-default-rtdb.europe-west1.firebasedatabase.app"

    val database: FirebaseDatabase by lazy {
        FirebaseDatabase.getInstance(DATABASE_URL)
    }

    fun getWardrobeReference(): DatabaseReference {
        return database.reference.child("wardrobe")
    }

}

