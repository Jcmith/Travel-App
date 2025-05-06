package com.example.travelapp.ui.utils

import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.storage.FirebaseStorage
import com.google.firebase.storage.StorageReference

object FirebaseUtils {

    private const val DATABASE_URL = "https://my-travel-app-db-default-rtdb.europe-west1.firebasedatabase.app"

    // Lazy-load the Realtime Database instance with our URL
    private val database: FirebaseDatabase by lazy {
        FirebaseDatabase.getInstance(DATABASE_URL)
    }


    private val storage = FirebaseStorage.getInstance()



    fun getWardrobeReference(): DatabaseReference {
        return database.reference.child("wardrobe")
    }

    fun getItemReference(wardrobeId: String): DatabaseReference {
        return database.reference.child("wardrobe").child(wardrobeId).child("items")
    }

    fun getJourneyReference(): DatabaseReference {
        return database.reference.child("journey")
    }
    fun getJourneyIdReference(): DatabaseReference {
        return database.reference.child("journey")
    }

    fun getJourneyTicketsReference(journeyId: String): DatabaseReference {
        return database.reference.child("journeyTickets").child(journeyId)
    }

    fun getJourneyPhotosReference(journeyId: String): DatabaseReference {
        return database.reference.child("journeyPhotos").child(journeyId)
    }

    fun getJourneyTicketStorageReference(journeyId: String, fileName: String): StorageReference {
        return storage.reference.child("journeyTickets").child(journeyId).child(fileName)
    }

    fun getJourneyPhotoStorageReference(journeyId: String, fileName: String): StorageReference {
        return storage.reference.child("journeyPhotos").child(journeyId).child(fileName)
    }
    fun getJourneyTicketFolderReference(journeyId: String): StorageReference =
        storage.reference.child("journeyTickets").child(journeyId)

    fun getJourneyPhotoFolderReference(journeyId: String): StorageReference =
        storage.reference.child("journeyPhotos").child(journeyId)

}

