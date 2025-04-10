package com.example.travelapp.ui.utils

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.travelapp.databinding.ItemDisplayImageBinding

class DisplayImageAdapter(
    private val images: MutableList<UploadedFileData>
) : RecyclerView.Adapter<DisplayImageAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: ItemDisplayImageBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(imageData: UploadedFileData) {
            // Load the image from the downloadUrl into the ImageView using Glide.
            Glide.with(binding.root.context)
                .load(imageData.downloadUrl)
                .into(binding.imageView)
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemDisplayImageBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(images[position])
    }

    override fun getItemCount(): Int = images.size

    fun updateImages(newImages: List<UploadedFileData>) {
        images.clear()
        images.addAll(newImages)
        notifyDataSetChanged()
    }
}
