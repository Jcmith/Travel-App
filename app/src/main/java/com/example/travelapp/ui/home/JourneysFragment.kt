package com.example.travelapp.ui.home

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.NavController
import androidx.navigation.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.travelapp.R
import com.example.travelapp.databinding.FragmentJourneysBinding
import com.example.travelapp.ui.utils.FirebaseUtils
import com.example.travelapp.ui.utils.JourneyData
import com.example.travelapp.ui.utils.JourneyAdaptor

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

        // Retrieve journeys from Firebase.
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

    // Implementation of JourneyAdaptorInteraction:
    override fun onItemClick(journeyData: JourneyData) {
        // For instance, navigate to the JourneyDetailFragment using Safe Args.
        // Note: Ensure your navigation graph action takes a journeyId argument.
        val action = JourneysFragmentDirections.actionJourneysFragmentToJourneyDetailFragment(journeyData.journeyId)
        view?.findNavController()?.navigate(action)
    }

    override fun onDeleteJourneyBtnClicked(journeyData: JourneyData) {
        FirebaseUtils.getJourneyReference().child(journeyData.journeyId).removeValue().addOnCompleteListener {
            if (it.isSuccessful) {
                Toast.makeText(context, "Journey deleted", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(context, "Delete failed: ${it.exception?.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onEditJourneyBtnClicked(journeyData: JourneyData) {
        // Navigate to an Edit Journey screen.
        val action = JourneysFragmentDirections.actionJourneysFragmentToEditJourneyFragment(journeyData.journeyId)
        view?.findNavController()?.navigate(action)
    }
}
