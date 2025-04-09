package com.example.travelapp.ui.home

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.travelapp.R
import com.example.travelapp.databinding.FragmentJourneysBinding
import com.example.travelapp.ui.utils.JourneyData
import com.example.travelapp.ui.utils.FirebaseUtils
import com.example.travelapp.ui.utils.JourneyAdaptor
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.ValueEventListener
import com.google.firebase.storage.FirebaseStorage

class JourneysFragment : Fragment(), JourneyAdaptor.JourneyAdaptorInteraction {

    private lateinit var binding: FragmentJourneysBinding
    private lateinit var databaseReference: com.google.firebase.database.DatabaseReference
    private lateinit var adapter: JourneyAdaptor
    private lateinit var journeysList: MutableList<JourneyData>
    private lateinit var auth: FirebaseAuth

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentJourneysBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Initialize Firebase auth if needed and get reference to the "journey" node.
        auth = FirebaseAuth.getInstance()
        databaseReference = FirebaseUtils.getJourneyReference()

        binding.newJourneyBtn.setOnClickListener {
            view.findNavController().navigate(R.id.action_journeysFragment_to_newJourneyFragment)
        }

        // Set up the RecyclerView
        binding.journeysRecyclerView.setHasFixedSize(true)
        binding.journeysRecyclerView.layoutManager = LinearLayoutManager(context)
        journeysList = mutableListOf()
        adapter = JourneyAdaptor(journeysList)
        adapter.setListener(this)
        binding.journeysRecyclerView.adapter = adapter

        // Set up a back button (assumes you have backBtn in your binding)
        binding.backBtn.setOnClickListener {
            view.findNavController().navigate(R.id.homeFragment)
        }

        // Fetch journey data from Firebase.
        getDataFromFirebase()
    }

    private fun getDataFromFirebase() {
        binding.progressBar.visibility = View.VISIBLE
        databaseReference.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                journeysList.clear()
                for (child in snapshot.children) {
                    // Assuming each journey is stored under a key (we use journeyTitle as key)
                    val journey = child.getValue(JourneyData::class.java)
                    if (journey != null) {
                        journeysList.add(journey)
                    }
                }
                adapter.notifyDataSetChanged()
                binding.progressBar.visibility = View.GONE
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(context, error.message, Toast.LENGTH_SHORT).show()
            }
        })
    }

    override fun onDeleteJourneyBtnClicked(journeyData: JourneyData) {
        // Here, we assume the journey ID or key is stored as journeyData.journeyTitle
        val journeyKey = journeyData.journeyTitle

        // First, attach a one-time listener to get the file download URLs.
        databaseReference.child(journeyKey).addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                // Delete ticket files if they exist.
                val ticketUrlsSnapshot = snapshot.child("ticketDownloadUrls")
                ticketUrlsSnapshot.children.forEach { child ->
                    val url = child.getValue(String::class.java)
                    if (!url.isNullOrEmpty()) {
                        FirebaseStorage.getInstance().getReferenceFromUrl(url).delete()
                            .addOnSuccessListener {
                                // You can log the deletion or notify the user.
                                Log.d("DeleteJourney", "Deleted ticket file: $url")
                            }
                            .addOnFailureListener { exception ->
                                Log.e("DeleteJourney", "Failed to delete ticket file: ${exception.message}")
                            }
                    }
                }
                // Delete photo files if they exist.
                val photoUrlsSnapshot = snapshot.child("photoDownloadUrls")
                photoUrlsSnapshot.children.forEach { child ->
                    val url = child.getValue(String::class.java)
                    if (!url.isNullOrEmpty()) {
                        FirebaseStorage.getInstance().getReferenceFromUrl(url).delete()
                            .addOnSuccessListener {
                                Log.d("DeleteJourney", "Deleted photo file: $url")
                            }
                            .addOnFailureListener { exception ->
                                Log.e("DeleteJourney", "Failed to delete photo file: ${exception.message}")
                            }
                    }
                }
                // Finally, remove the journey node from the Realtime Database.
                databaseReference.child(journeyKey).removeValue().addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        Toast.makeText(context, "Journey Deleted Successfully.", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(context, task.exception?.message, Toast.LENGTH_SHORT).show()
                    }
                }
            }
            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(context, error.message, Toast.LENGTH_SHORT).show()
            }
        })
    }

    //override fun onEditJourneyBtnClicked(journeyData: JourneyData) {
    // Instead of a popup, we navigate to a new page (EditJourneyFragment) that will display the journey's data prefilled.
    // Using Safe Args: Ensure you have set up an action in your navigation graph, for example:
    // <action android:id="@+id/action_journeysFragment_to_editJourneyFragment"
    //         app:destination="@id/editJourneyFragment" />
    // and that EditJourneyFragment accepts a JourneyData argument.
    // val action = JourneysFragmentDirections.actionJourneysFragmentToEditJourneyFragment(journeyData)
    //view?.findNavController()?.navigate(action)
    //}
}
