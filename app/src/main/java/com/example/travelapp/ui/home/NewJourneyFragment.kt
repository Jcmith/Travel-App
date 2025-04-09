package com.example.travelapp.ui.home

import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.navigation.findNavController
import com.example.travelapp.R
import com.example.travelapp.databinding.FragmentNewJourneyBinding
import com.example.travelapp.ui.utils.JourneyData
import com.example.travelapp.ui.utils.UploadedFileData
import com.example.travelapp.ui.utils.UploadedFileAdapter
import com.example.travelapp.ui.utils.FirebaseUtils
import com.google.firebase.storage.FirebaseStorage

class NewJourneyFragment : Fragment() {

    private lateinit var binding: FragmentNewJourneyBinding
    // Temporary id used for initial file selection; files will be uploaded under journey title later.
    private var tempJourneyId = "creatingJourney"

    // Hold the selected file information (URI and generated file name) for later upload.
    private val selectedTicketFiles = mutableListOf<Pair<Uri, String>>()
    private val selectedPhotoFiles = mutableListOf<Pair<Uri, String>>()

    // Preview lists (showing only the file name)
    private val ticketPreviewList = mutableListOf<UploadedFileData>()
    private lateinit var ticketAdapter: UploadedFileAdapter

    private val photoPreviewList = mutableListOf<UploadedFileData>()
    private lateinit var photoAdapter: UploadedFileAdapter

    // File pickers
    private val selectTicketLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let {
            val fileName = "${System.currentTimeMillis()}_${it.lastPathSegment ?: "file"}"
            selectedTicketFiles.add(it to fileName)
            ticketPreviewList.add(UploadedFileData(fileName = fileName, downloadUrl = ""))
            ticketAdapter.notifyItemInserted(ticketPreviewList.size - 1)
        }
    }

    private val selectPhotoLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let {
            val fileName = "${System.currentTimeMillis()}_${it.lastPathSegment ?: "file"}"
            selectedPhotoFiles.add(it to fileName)
            photoPreviewList.add(UploadedFileData(fileName = fileName, downloadUrl = ""))
            photoAdapter.notifyItemInserted(photoPreviewList.size - 1)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        binding = FragmentNewJourneyBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Set layout managers and adapters for RecyclerViews
        binding.ticketsRecyclerView.layoutManager = androidx.recyclerview.widget.LinearLayoutManager(requireContext())
        ticketAdapter = UploadedFileAdapter(ticketPreviewList)
        binding.ticketsRecyclerView.adapter = ticketAdapter

        binding.photosRecyclerView.layoutManager = androidx.recyclerview.widget.LinearLayoutManager(requireContext())
        photoAdapter = UploadedFileAdapter(photoPreviewList)
        binding.photosRecyclerView.adapter = photoAdapter

        // Optional: set up remove actions for previews
        ticketAdapter.onRemoveClicked = { file, position ->
            ticketPreviewList.removeAt(position)
            ticketAdapter.notifyItemRemoved(position)
            selectedTicketFiles.removeAt(position)
            Toast.makeText(requireContext(), "Ticket removed", Toast.LENGTH_SHORT).show()
        }
        photoAdapter.onRemoveClicked = { file, position ->
            photoPreviewList.removeAt(position)
            photoAdapter.notifyItemRemoved(position)
            selectedPhotoFiles.removeAt(position)
            Toast.makeText(requireContext(), "Photo removed", Toast.LENGTH_SHORT).show()
        }

        // Back button navigation
        binding.backBtn.setOnClickListener {
            view.findNavController().navigateUp()
        }
        // Launch file pickers
        binding.uploadTicketsBtn.setOnClickListener {
            selectTicketLauncher.launch("*/*")
        }
        binding.uploadPhotosBtn.setOnClickListener {
            selectPhotoLauncher.launch("image/*")
        }

        // Create Journey button: save journey and then upload files.
        binding.createJourneyBtn.setOnClickListener {
            val journeyTitle = binding.journeyTitleEditText.text.toString().trim()
            if (journeyTitle.isEmpty()) {
                Toast.makeText(requireContext(), "Please enter a Journey Title", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            // Use journey title as the journeyId (you might enforce uniqueness in production)
            val journeyId = journeyTitle

            val departureLocation = binding.departureLocationEditText.text.toString().trim()
            val destination = binding.destinationLocationEditText.text.toString().trim()
            val departureDate = binding.departureDateEditText.text.toString().trim()
            val returnDate = binding.returnDateEditText.text.toString().trim()
            val notes = binding.notesEditText.text.toString().trim()

            val journey = JourneyData(
                journeyTitle = journeyTitle,
                departureLocation = departureLocation,
                destination = destination,
                departureDate = departureDate,
                returnDate = returnDate,
                notes = notes
            )

            // Save the main journey data.
            FirebaseUtils.getJourneyReference().child(journeyId).setValue(journey)
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        // After saving the journey, upload the selected files.
                        uploadSelectedFiles(journeyId)
                        Toast.makeText(requireContext(), "Journey Created", Toast.LENGTH_SHORT).show()
                        view.findNavController().navigate(R.id.journeysFragment)
                    } else {
                        Toast.makeText(requireContext(), "Error: ${task.exception?.message}", Toast.LENGTH_SHORT).show()
                    }
                }
        }
    }

    /**
     * Upload all selected files under the given journeyId.
     * Ticket file downloads are stored under journey/{journeyId}/ticketDownloadUrls
     * and photo file downloads under journey/{journeyId}/photoDownloadUrls.
     */
    private fun uploadSelectedFiles(journeyId: String) {
        // Upload ticket files.
        selectedTicketFiles.forEach { pair ->
            val uri = pair.first
            val fileName = pair.second
            val storageRef = FirebaseStorage.getInstance().reference
                .child("journeyTickets")
                .child(journeyId)
                .child(fileName)
            storageRef.putFile(uri)
                .continueWithTask { task ->
                    if (!task.isSuccessful) {
                        task.exception?.let { throw it }
                    }
                    storageRef.downloadUrl
                }
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        val downloadUrl = task.result.toString()
                        FirebaseUtils.getJourneyReference().child(journeyId)
                            .child("ticketDownloadUrls")
                            .push()
                            .setValue(downloadUrl)
                    } else {
                        Log.e("UploadTicket", "Upload failed: ${task.exception?.message}")
                    }
                }
        }
        // Upload photo files.
        selectedPhotoFiles.forEach { pair ->
            val uri = pair.first
            val fileName = pair.second
            val storageRef = FirebaseStorage.getInstance().reference
                .child("journeyPhotos")
                .child(journeyId)
                .child(fileName)
            storageRef.putFile(uri)
                .continueWithTask { task ->
                    if (!task.isSuccessful) {
                        task.exception?.let { throw it }
                    }
                    storageRef.downloadUrl
                }
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        val downloadUrl = task.result.toString()
                        FirebaseUtils.getJourneyReference().child(journeyId)
                            .child("photoDownloadUrls")
                            .push()
                            .setValue(downloadUrl)
                    } else {
                        Log.e("UploadPhoto", "Upload failed: ${task.exception?.message}")
                    }
                }
        }
    }
}
