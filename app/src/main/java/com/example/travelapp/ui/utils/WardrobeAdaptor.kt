package com.example.travelapp.ui.utils

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.travelapp.databinding.FragmentWardrobeDataHolderBinding

class WardrobeAdaptor(private val list: MutableList<WardrobeData>) :
    RecyclerView.Adapter<WardrobeAdaptor.WardrobeViewHolder>() {

    private var listener: WardrobeAdaptorInteraction? = null
    fun setListener(listener:WardrobeAdaptorInteraction) {
        this.listener = listener
    }

    inner class WardrobeViewHolder(val binding: FragmentWardrobeDataHolderBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): WardrobeViewHolder {
        val binding = FragmentWardrobeDataHolderBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return WardrobeViewHolder(binding)
    }

    override fun onBindViewHolder(holder: WardrobeViewHolder, position: Int) {
        with(holder) {
            with(list[position]) {
                binding.wardrobeData.text = this.wardrobe

                binding.deleteWardrobe.setOnClickListener {
                    listener?.onDeleteWardrobeBtnClicked(this)
                }

                binding.editWardrobe.setOnClickListener {
                    listener?.onEditWardrobeBtnClicked(this)
                }
                holder.binding.root.setOnClickListener {
                    listener?.onWardrobeClicked(list[position])
                }
            }
        }

    }

    override fun getItemCount(): Int {

        return list.size

    }

    interface WardrobeAdaptorInteraction {

        fun onDeleteWardrobeBtnClicked(wardrobeData: WardrobeData)
        fun onEditWardrobeBtnClicked(wardrobeData: WardrobeData)
        fun onWardrobeClicked(wardrobeData: WardrobeData)
    }
}