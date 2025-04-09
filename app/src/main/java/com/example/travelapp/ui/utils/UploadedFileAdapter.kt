package com.example.travelapp.ui.utils

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.travelapp.databinding.PhotoUploadedFileBinding



class UploadedFileAdapter(
    private val files: MutableList<UploadedFileData>
) : RecyclerView.Adapter<UploadedFileAdapter.ViewHolder>() {

    // A lambda that will be called when the remove button is clicked
    var onRemoveClicked: ((UploadedFileData, Int) -> Unit)? = null

    inner class ViewHolder(val binding: PhotoUploadedFileBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(file: UploadedFileData) {
            binding.fileNameTextView.text = file.fileName
            binding.removeButton.setOnClickListener {
                onRemoveClicked?.invoke(file, adapterPosition)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = PhotoUploadedFileBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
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
