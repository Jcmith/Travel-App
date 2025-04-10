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
import com.example.travelapp.ui.utils.FirebaseUtils
import com.example.travelapp.ui.utils.JourneyData
import com.example.travelapp.ui.utils.UploadedFileAdapter
import com.example.travelapp.ui.utils.UploadedFileData
import com.google.firebase.storage.FirebaseStorage

class NewJourneyFragment : Fragment() {

    private lateinit var binding: FragmentNewJourneyBinding

    // Lists to hold selected file info (URI and generated fileName)
    private val selectedTicketFiles = mutableListOf<Pair<Uri, String>>()
    private val selectedPhotoFiles = mutableListOf<Pair<Uri, String>>()

    // Preview lists that are shown in the RecyclerViews
    private val ticketPreviewList = mutableListOf<UploadedFileData>()
    private lateinit var ticketAdapter: UploadedFileAdapter

    private val photoPreviewList = mutableListOf<UploadedFileData>()
    private lateinit var photoAdapter: UploadedFileAdapter

    // File picker launchers for tickets and photos
    private val selectTicketLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let {
            val fileName = "${System.currentTimeMillis()}_${it.lastPathSegment ?: "file"}"
            Log.d("SelectTicket", "File selected: $fileName, URI: $it")
            selectedTicketFiles.add(it to fileName)
            ticketPreviewList.add(UploadedFileData(fileName = fileName, downloadUrl = ""))
            ticketAdapter.notifyItemInserted(ticketPreviewList.size - 1)
        } ?: Log.d("SelectTicket", "No file was selected.")
    }


    private val selectPhotoLauncher =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
            uri?.let {
                val fileName = "${System.currentTimeMillis()}_${it.lastPathSegment ?: "file"}"
                selectedPhotoFiles.add(it to fileName)
                photoPreviewList.add(UploadedFileData(fileName = fileName, downloadUrl = ""))
                photoAdapter.notifyItemInserted(photoPreviewList.size - 1)
            }
        }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        binding = FragmentNewJourneyBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Set up RecyclerViews for file previews.
        binding.ticketsRecyclerView.layoutManager =
            androidx.recyclerview.widget.LinearLayoutManager(requireContext())
        ticketAdapter = UploadedFileAdapter(ticketPreviewList)
        binding.ticketsRecyclerView.adapter = ticketAdapter

        binding.photosRecyclerView.layoutManager =
            androidx.recyclerview.widget.LinearLayoutManager(requireContext())
        photoAdapter = UploadedFileAdapter(photoPreviewList)
        binding.photosRecyclerView.adapter = photoAdapter

        // Set up remove actions.
        ticketAdapter.onRemoveClicked = { fileData, position ->
            ticketPreviewList.removeAt(position)
            ticketAdapter.notifyItemRemoved(position)
            val index = selectedTicketFiles.indexOfFirst { it.second == fileData.fileName }
            if (index != -1) {
                selectedTicketFiles.removeAt(index)
            }
            Toast.makeText(requireContext(), "Ticket removed", Toast.LENGTH_SHORT).show()
        }
        photoAdapter.onRemoveClicked = { fileData, position ->
            photoPreviewList.removeAt(position)
            photoAdapter.notifyItemRemoved(position)
            val index = selectedPhotoFiles.indexOfFirst { it.second == fileData.fileName }
            if (index != -1) {
                selectedPhotoFiles.removeAt(index)
            }
            Toast.makeText(requireContext(), "Photo removed", Toast.LENGTH_SHORT).show()
        }

        // Back button navigation.
        binding.backBtn.setOnClickListener {
            view.findNavController().navigateUp()
        }

        // File picker buttons.
        binding.uploadTicketsBtn.setOnClickListener {
            selectTicketLauncher.launch("*/*")
        }
        binding.uploadPhotosBtn.setOnClickListener {
            selectPhotoLauncher.launch("image/*")
        }

        // Create Journey button: collect input, save journey, then upload selected files.
        binding.createJourneyBtn.setOnClickListener {
            val journeyTitle = binding.journeyTitleEditText.text.toString().trim()
            if (journeyTitle.isEmpty()) {
                Toast.makeText(requireContext(), "Please enter a Journey Title", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val departureLocation = binding.departureLocationEditText.text.toString().trim()
            val destination = binding.destinationLocationEditText.text.toString().trim()
            val departureDate = binding.departureDateEditText.text.toString().trim()
            val returnDate = binding.returnDateEditText.text.toString().trim()
            val notes = binding.notesEditText.text.toString().trim()

            // Create a new node with a generated key.
            val journeyRef = FirebaseUtils.getJourneyReference().push()
            val journeyId = journeyRef.key ?: return@setOnClickListener

            val journey = JourneyData(
                journeyId = journeyId,
                journeyTitle = journeyTitle,
                departureLocation = departureLocation,
                destination = destination,
                departureDate = departureDate,
                returnDate = returnDate,
                notes = notes
            )

            journeyRef.setValue(journey).addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    uploadSelectedFiles(journeyId)
                    Toast.makeText(requireContext(), "Journey Created", Toast.LENGTH_SHORT).show()
                    view.findNavController().navigate(R.id.journeysFragment)
                } else {
                    Toast.makeText(requireContext(), "Error: ${task.exception?.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun uploadSelectedFiles(journeyId: String) {
        // Upload ticket files.
        selectedTicketFiles.forEach { (uri, fileName) ->
            val storageRef = FirebaseUtils.getJourneyTicketStorageReference(journeyId, fileName)
            storageRef.putFile(uri)
                .continueWithTask { task ->
                    if (!task.isSuccessful) task.exception?.let { throw it }
                    storageRef.downloadUrl
                }
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        val downloadUrl = task.result.toString()
                        FirebaseUtils.getJourneyReference().child(journeyId)
                            .child("ticketDownloadUrls")
                            .push().setValue(downloadUrl)
                        // Update the preview item with the download URL, if not already set.
                        val index = ticketPreviewList.indexOfFirst { it.fileName == fileName && it.downloadUrl.isEmpty() }
                        if (index != -1) {
                            ticketPreviewList[index] = ticketPreviewList[index].copy(downloadUrl = downloadUrl)
                            ticketAdapter.notifyItemChanged(index)
                        }
                    } else {
                        Toast.makeText(requireContext(), "Ticket upload failed", Toast.LENGTH_SHORT).show()
                    }
                }
        }
        // Upload photo files.
        selectedPhotoFiles.forEach { (uri, fileName) ->
            val storageRef = FirebaseUtils.getJourneyPhotoStorageReference(journeyId, fileName)
            storageRef.putFile(uri)
                .continueWithTask { task ->
                    if (!task.isSuccessful) task.exception?.let { throw it }
                    storageRef.downloadUrl
                }
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        val downloadUrl = task.result.toString()
                        FirebaseUtils.getJourneyReference().child(journeyId)
                            .child("photoDownloadUrls")
                            .push().setValue(downloadUrl)
                        // Update the preview item with the download URL.
                        val index = photoPreviewList.indexOfFirst { it.fileName == fileName && it.downloadUrl.isEmpty() }
                        if (index != -1) {
                            photoPreviewList[index] = photoPreviewList[index].copy(downloadUrl = downloadUrl)
                            photoAdapter.notifyItemChanged(index)
                        }
                    } else {
                        Toast.makeText(requireContext(), "Photo upload failed", Toast.LENGTH_SHORT).show()
                    }
                }
        }
    }
}
