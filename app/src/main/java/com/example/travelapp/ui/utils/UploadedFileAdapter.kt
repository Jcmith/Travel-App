package com.example.travelapp.ui.utils

import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.travelapp.databinding.UploadedFileBinding



class UploadedFileAdapter(
    private val files: MutableList<UploadedFileData>
) : RecyclerView.Adapter<UploadedFileAdapter.ViewHolder>() {

    var onRemoveClicked: ((UploadedFileData, Int) -> Unit)? = null

    inner class ViewHolder(val binding: UploadedFileBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(file: UploadedFileData) {
            // Use fileName if downloadUrl is empty.
            val displayText = if (file.downloadUrl.isNotEmpty()) {
                extractFileName(file.downloadUrl)
            } else {
                file.fileName
            }
            binding.fileNameTextView.text = displayText
            Log.d("UploadedFileAdapter", "Binding file: '$displayText', downloadUrl: '${file.downloadUrl}'")
            binding.removeButton.setOnClickListener {
                onRemoveClicked?.invoke(file, adapterPosition)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = UploadedFileBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(files[position])
    }

    override fun getItemCount(): Int = files.size

    fun removeAt(position: Int) {
        files.removeAt(position)
        notifyItemRemoved(position)
    }

    fun addFile(file: UploadedFileData) {
        files.add(file)
        notifyItemInserted(files.size - 1)
    }
}
