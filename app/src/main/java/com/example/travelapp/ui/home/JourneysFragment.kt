package com.example.travelapp.ui.home

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import android.widget.Toast.LENGTH_LONG
import android.widget.Toast.LENGTH_SHORT
import androidx.fragment.app.Fragment
import androidx.navigation.NavController
import androidx.navigation.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.travelapp.R
import com.example.travelapp.databinding.FragmentJourneysBinding
import com.example.travelapp.ui.utils.FirebaseUtils
import com.example.travelapp.ui.utils.JourneyData
import com.example.travelapp.ui.utils.JourneyAdaptor
import com.google.android.gms.tasks.Tasks
import com.google.firebase.storage.StorageReference

class JourneysFragment : Fragment(), JourneyAdaptor.JourneyAdaptorInteraction {

    private lateinit var binding: FragmentJourneysBinding
    private lateinit var journeyAdaptor: JourneyAdaptor
    private val journeysList: MutableList<JourneyData> = mutableListOf()
    private lateinit var navController: NavController

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentJourneysBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        navController = view.findNavController()

        binding.newJourneyBtn.setOnClickListener {
            val action = JourneysFragmentDirections.actionJourneysFragmentToNewJourneyFragment()
            navController.navigate(action)
        }

        binding.backBtn.setOnClickListener {
            val action = JourneysFragmentDirections.actionJourneysFragmentToHomeFragment()
            navController.navigate(action)
        }
        


        binding.journeysRecyclerView.layoutManager = LinearLayoutManager(context)
        journeyAdaptor = JourneyAdaptor(journeysList)
        journeyAdaptor.setListener(this)
        binding.journeysRecyclerView.adapter = journeyAdaptor


        FirebaseUtils.getJourneyReference().addValueEventListener(object :
            com.google.firebase.database.ValueEventListener {
            override fun onDataChange(snapshot: com.google.firebase.database.DataSnapshot) {
                journeysList.clear()
                for (child in snapshot.children) {
                    val journey = child.getValue(JourneyData::class.java)
                    if (journey != null) journeysList.add(journey)
                }
                journeyAdaptor.notifyDataSetChanged()
            }
            override fun onCancelled(error: com.google.firebase.database.DatabaseError) {
                Toast.makeText(context, error.message, Toast.LENGTH_SHORT).show()
            }
        })
    }

    override fun onItemClick(journeyData: JourneyData) {
        val action = JourneysFragmentDirections.actionJourneysFragmentToJourneyDetailFragment(journeyData.journeyId)
        view?.findNavController()?.navigate(action)
    }

    override fun onDeleteJourneyBtnClicked(journeyData: JourneyData) {
        val journeyId     = journeyData.journeyId
        val ticketsFolder = FirebaseUtils.getJourneyTicketFolderReference(journeyId)
        val photosFolder  = FirebaseUtils.getJourneyPhotoFolderReference(journeyId)

        // Helper to delete all files in a folder
        fun deleteAllFilesInFolder(folderRef: StorageReference, onComplete: () -> Unit) {
            folderRef.listAll()
                .addOnSuccessListener { listResult ->
                    val deletionTasks = listResult.items.map { it.delete() }
                    Tasks.whenAll(deletionTasks)
                        .addOnSuccessListener { onComplete() }
                        .addOnFailureListener { e ->
                            Toast.makeText(context,
                                "Error deleting files: ${e.message}",
                                Toast.LENGTH_LONG).show()
                        }
                }
                .addOnFailureListener { e ->
                    Toast.makeText(context,
                        "Error listing files: ${e.message}",
                        Toast.LENGTH_LONG).show()
                }
        }

        // Delete tickets → then photos → then DB entry
        deleteAllFilesInFolder(ticketsFolder) {
            deleteAllFilesInFolder(photosFolder) {
                FirebaseUtils.getJourneyReference()
                    .child(journeyId)
                    .removeValue()
                    .addOnCompleteListener { task ->
                        if (task.isSuccessful) {
                            Toast.makeText(context,
                                "Journey deleted successfully.",
                                Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(context,
                                "Failed to delete journey: ${task.exception?.message}",
                                Toast.LENGTH_LONG).show()
                        }
                    }
            }
        }
    }


    override fun onEditJourneyBtnClicked(journeyData: JourneyData) {

        val action = JourneysFragmentDirections.actionJourneysFragmentToEditJourneyFragment(journeyData.journeyId)
        view?.findNavController()?.navigate(action)
    }
}
