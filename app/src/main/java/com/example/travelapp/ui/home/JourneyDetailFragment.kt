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
import com.example.travelapp.databinding.FragmentJourneyDetailBinding
import com.example.travelapp.ui.utils.FirebaseUtils
import com.example.travelapp.ui.utils.JourneyData
import com.example.travelapp.ui.utils.UploadedFileData
import com.example.travelapp.ui.utils.DisplayImageAdapter
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.ValueEventListener

class JourneyDetailFragment : Fragment() {

    private lateinit var binding: FragmentJourneyDetailBinding
    private lateinit var journeyId: String

    // Lists for images.
    private val ticketImages = mutableListOf<UploadedFileData>()
    private lateinit var ticketImageAdapter: DisplayImageAdapter
    private lateinit var journeyKey: String

    private val photoImages = mutableListOf<UploadedFileData>()
    private lateinit var photoImageAdapter: DisplayImageAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        binding = FragmentJourneyDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        // Retrieve journeyId via Safe Args.
        journeyId = JourneyDetailFragmentArgs.fromBundle(requireArguments()).journeyId
        Log.d("JourneyDetail", "Received journeyId: $journeyId")

        // Set layout managers for image RecyclerViews.
        binding.detailTicketsRecyclerView.layoutManager = LinearLayoutManager(requireContext())
        ticketImageAdapter = DisplayImageAdapter(ticketImages)
        binding.detailTicketsRecyclerView.adapter = ticketImageAdapter

        binding.detailPhotosRecyclerView.layoutManager = LinearLayoutManager(requireContext())
        photoImageAdapter = DisplayImageAdapter(photoImages)
        binding.detailPhotosRecyclerView.adapter = photoImageAdapter


        // Retrieve the journeyId from Safe Args.
        journeyKey = EditJourneyFragmentArgs.fromBundle(requireArguments()).journeyId
        Log.d("EditJourneyFragment", "Received journeyKey: $journeyKey")

        // Fetch journey data.
        val journeyRef = FirebaseUtils.getJourneyReference().child(journeyKey)
        journeyRef.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if (!snapshot.exists()) {
                    Log.e("EditJourneyFragment", "Snapshot does not exist for key: $journeyKey")
                    return
                }
                val journey = snapshot.getValue(JourneyData::class.java)
                Log.d("EditJourneyFragment", "Fetched journey: $journey")
                journey?.let {
                    binding.detailTitleTextView.text = it.journeyTitle
                    binding.detailDepartureTextView.text = it.departureLocation
                    binding.detailDestinationTextView.text = it.destination
                    binding.detailDepartureDateTextView.text = it.departureDate
                    binding.detailReturnDateTextView.text = it.returnDate
                    binding.detailNotesTextView.text = it.notes
                }
            }
            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(context, error.message, Toast.LENGTH_SHORT).show()
            }
        })

        // Retrieve ticket file URLs and update ticketImages list.
        journeyRef.child("ticketDownloadUrls").addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val retrievedTickets = mutableListOf<UploadedFileData>()
                for (child in snapshot.children) {
                    val url = child.getValue(String::class.java)
                    if (!url.isNullOrEmpty()) {
                        // Here, we assume the fileName is extracted from the URL.
                        val fileName = extractFileName(url)
                        retrievedTickets.add(UploadedFileData(fileName = fileName, downloadUrl = url))
                    }
                }
                ticketImages.clear()
                ticketImages.addAll(retrievedTickets)
                ticketImageAdapter.notifyDataSetChanged()
            }
            override fun onCancelled(error: DatabaseError) {}
        })

        // Retrieve photo file URLs and update photoImages list.
        journeyRef.child("photoDownloadUrls").addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val retrievedPhotos = mutableListOf<UploadedFileData>()
                for (child in snapshot.children) {
                    val url = child.getValue(String::class.java)
                    if (!url.isNullOrEmpty()) {
                        val fileName = extractFileName(url)
                        retrievedPhotos.add(UploadedFileData(fileName = fileName, downloadUrl = url))
                    }
                }
                photoImages.clear()
                photoImages.addAll(retrievedPhotos)
                photoImageAdapter.notifyDataSetChanged()
            }
            override fun onCancelled(error: DatabaseError) {}
        })

        // Back button: navigate back to the journeys list.
        binding.detailBackBtn.setOnClickListener {
            view.findNavController().navigate(R.id.action_journeyDetailFragment_to_journeysFragment)
        }
    }
}

// Utility function to extract a short file name from a URL.
fun extractFileName(url: String): String {
    return url.substringAfterLast("/").substringBefore("?")
}
