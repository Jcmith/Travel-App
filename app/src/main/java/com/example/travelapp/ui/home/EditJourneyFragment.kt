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
import com.example.travelapp.databinding.FragmentEditJourneyBinding
import com.example.travelapp.ui.utils.FirebaseUtils
import com.example.travelapp.ui.utils.JourneyData
import com.example.travelapp.ui.utils.UploadedFileAdapter
import com.example.travelapp.ui.utils.UploadedFileData
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.ValueEventListener
import com.google.firebase.storage.FirebaseStorage

class EditJourneyFragment : Fragment() {

    private lateinit var binding: FragmentEditJourneyBinding
    private lateinit var journeyKey: String


    private val selectedTicketFiles = mutableListOf<Pair<Uri, String>>()
    private val selectedPhotoFiles = mutableListOf<Pair<Uri, String>>()


    private val ticketPreviewList = mutableListOf<UploadedFileData>()
    private lateinit var ticketAdapter: UploadedFileAdapter

    private val photoPreviewList = mutableListOf<UploadedFileData>()
    private lateinit var photoAdapter: UploadedFileAdapter


    private val selectTicketLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let {
            val computedFileName = "${System.currentTimeMillis()}_${it.lastPathSegment ?: "file"}"

            Log.d("NewJourneyFragment", "Ticket file selected: $computedFileName, URI: $it")

            val fileName = computedFileName
            selectedTicketFiles.add(it to fileName)
            ticketPreviewList.add(UploadedFileData(fileName = fileName, downloadUrl = ""))
            ticketAdapter.notifyItemInserted(ticketPreviewList.size - 1)
        } ?: Log.d("NewJourneyFragment", "No ticket file selected.")
    }


    private val selectPhotoLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let {
            val computedFileName = "${System.currentTimeMillis()}_${it.lastPathSegment ?: "file"}"
            Log.d("NewJourneyFragment", "Photo file selected: $computedFileName, URI: $it")
            val fileName = computedFileName
            selectedPhotoFiles.add(it to fileName)
            photoPreviewList.add(UploadedFileData(fileName = fileName, downloadUrl = ""))
            photoAdapter.notifyItemInserted(photoPreviewList.size - 1)
        } ?: Log.d("NewJourneyFragment", "No photo file selected.")
    }


    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        binding = FragmentEditJourneyBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)


        binding.ticketsRecyclerView.layoutManager = androidx.recyclerview.widget.LinearLayoutManager(requireContext())
        ticketAdapter = UploadedFileAdapter(ticketPreviewList)
        binding.ticketsRecyclerView.adapter = ticketAdapter

        binding.photosRecyclerView.layoutManager = androidx.recyclerview.widget.LinearLayoutManager(requireContext())
        photoAdapter = UploadedFileAdapter(photoPreviewList)
        binding.photosRecyclerView.adapter = photoAdapter


        ticketAdapter.onRemoveClicked = { fileData, position ->
            if (fileData.downloadUrl.isEmpty()) {

                ticketPreviewList.removeAt(position)
                ticketAdapter.notifyItemRemoved(position)
                val index = selectedTicketFiles.indexOfFirst { it.second == fileData.fileName }
                if (index != -1) {
                    selectedTicketFiles.removeAt(index)
                }
                Toast.makeText(requireContext(), "Ticket removed", Toast.LENGTH_SHORT).show()
            } else {

                FirebaseStorage.getInstance().getReferenceFromUrl(fileData.downloadUrl).delete()
                    .addOnSuccessListener {
                        FirebaseUtils.getJourneyReference().child(journeyKey)
                            .child("ticketDownloadUrls")
                            .child(fileData.key).removeValue()
                            .addOnSuccessListener {
                                ticketPreviewList.removeAt(position)
                                ticketAdapter.notifyItemRemoved(position)
                                val shortName = extractFileName(fileData.downloadUrl)
                                Toast.makeText(requireContext(), "Ticket deleted: $shortName", Toast.LENGTH_SHORT).show()
                            }
                            .addOnFailureListener {
                                Toast.makeText(requireContext(), "Failed to delete ticket DB entry", Toast.LENGTH_SHORT).show()
                            }
                    }
                    .addOnFailureListener {
                        Toast.makeText(requireContext(), "Failed to delete ticket from storage", Toast.LENGTH_SHORT).show()
                    }
            }
        }

        photoAdapter.onRemoveClicked = { fileData, position ->
            if (fileData.downloadUrl.isEmpty()) {
                photoPreviewList.removeAt(position)
                photoAdapter.notifyItemRemoved(position)
                val index = selectedPhotoFiles.indexOfFirst { it.second == fileData.fileName }
                if (index != -1) {
                    selectedPhotoFiles.removeAt(index)
                }
                Toast.makeText(requireContext(), "Photo removed", Toast.LENGTH_SHORT).show()
            } else {
                FirebaseStorage.getInstance().getReferenceFromUrl(fileData.downloadUrl).delete()
                    .addOnSuccessListener {
                        FirebaseUtils.getJourneyReference().child(journeyKey)
                            .child("photoDownloadUrls")
                            .child(fileData.key).removeValue()
                            .addOnSuccessListener {
                                photoPreviewList.removeAt(position)
                                photoAdapter.notifyItemRemoved(position)
                                val shortName = extractFileName(fileData.downloadUrl)
                                Toast.makeText(requireContext(), "Photo deleted: $shortName", Toast.LENGTH_SHORT).show()
                            }
                            .addOnFailureListener {
                                Toast.makeText(requireContext(), "Failed to delete photo DB entry", Toast.LENGTH_SHORT).show()
                            }
                    }
                    .addOnFailureListener {
                        Toast.makeText(requireContext(), "Failed to delete photo from storage", Toast.LENGTH_SHORT).show()
                    }
            }
        }


        binding.backBtn.setOnClickListener {
            view.findNavController().navigate(R.id.action_editJourneyFragment_to_journeysFragment)
        }


        binding.uploadTicketsBtn.setOnClickListener {
            selectTicketLauncher.launch("*/*")
        }
        binding.uploadPhotosBtn.setOnClickListener {
            selectPhotoLauncher.launch("image/*")
        }


        journeyKey = EditJourneyFragmentArgs.fromBundle(requireArguments()).journeyId
        Log.d("EditJourneyFragment", "Received journeyKey: $journeyKey")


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
                    binding.journeyTitleEditText.setText(it.journeyTitle)
                    binding.departureLocationEditText.setText(it.departureLocation)
                    binding.destinationLocationEditText.setText(it.destination)
                    binding.departureDateEditText.setText(it.departureDate)
                    binding.returnDateEditText.setText(it.returnDate)
                    binding.notesEditText.setText(it.notes)
                }
            }
            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(context, error.message, Toast.LENGTH_SHORT).show()
            }
        })


        journeyRef.child("ticketDownloadUrls").addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                ticketPreviewList.clear()
                for (child in snapshot.children) {
                    val url = child.getValue(String::class.java)
                    if (!url.isNullOrEmpty()) {
                        val fileName = extractFileName(url)

                        val key = child.key ?: ""
                        ticketPreviewList.add(UploadedFileData(fileName = fileName, downloadUrl = ""))
                    }
                }
                ticketAdapter.notifyDataSetChanged()
            }
            override fun onCancelled(error: DatabaseError) {}
        })


        journeyRef.child("photoDownloadUrls").addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                photoPreviewList.clear()
                for (child in snapshot.children) {
                    val url = child.getValue(String::class.java)
                    if (!url.isNullOrEmpty()) {
                        val fileName = extractFileName(url)
                        val key = child.key ?: ""
                        photoPreviewList.add(UploadedFileData(fileName = fileName, downloadUrl = ""))
                    }
                }
                photoAdapter.notifyDataSetChanged()
            }
            override fun onCancelled(error: DatabaseError) {}
        })


        binding.updateJourneyBtn.setOnClickListener {
            val newJourneyTitle = binding.journeyTitleEditText.text.toString().trim()
            if (newJourneyTitle.isEmpty()) {
                Toast.makeText(requireContext(), "Please enter a Journey Title", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val newDepartureLocation = binding.departureLocationEditText.text.toString().trim()
            val newDestination = binding.destinationLocationEditText.text.toString().trim()
            val newDepartureDate = binding.departureDateEditText.text.toString().trim()
            val newReturnDate = binding.returnDateEditText.text.toString().trim()
            val newNotes = binding.notesEditText.text.toString().trim()

            val updatedJourney = JourneyData(
                journeyId = journeyKey,
                journeyTitle = newJourneyTitle,
                departureLocation = newDepartureLocation,
                destination = newDestination,
                departureDate = newDepartureDate,
                returnDate = newReturnDate,
                notes = newNotes
            )

            journeyRef.updateChildren(
                mapOf(
                    "journeyTitle" to newJourneyTitle,
                    "departureLocation" to newDepartureLocation,
                    "destination" to newDestination,
                    "departureDate" to newDepartureDate,
                    "returnDate" to newReturnDate,
                    "notes" to newNotes
                )
            ).addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    uploadSelectedFiles(journeyKey)
                    Toast.makeText(requireContext(), "Journey Updated", Toast.LENGTH_SHORT).show()
                    view.findNavController().navigate(R.id.journeysFragment)
                } else {
                    Toast.makeText(requireContext(), "Error: ${task.exception?.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun uploadSelectedFiles(journeyId: String) {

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
                        // Update the preview list item with the download URL.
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

    private fun extractFileName(url: String): String {
        return url.substringAfterLast("/").substringBefore("?")
    }
}
