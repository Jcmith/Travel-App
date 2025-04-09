package com.example.travelapp.ui.utils

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.travelapp.databinding.ItemDataHolderBinding

class ItemAdaptor(private val list: MutableList<ItemData>) :
    RecyclerView.Adapter<ItemAdaptor.ItemViewHolder>() {

    private var listener: ItemAdaptorInteraction? = null
    fun setListener(listener:ItemAdaptorInteraction) {
        this.listener = listener
    }

    inner class ItemViewHolder(val binding: ItemDataHolderBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ItemViewHolder {
        val binding = ItemDataHolderBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ItemViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ItemViewHolder, position: Int) {
        with(holder) {
            with(list[position]) {
                binding.itemData.text = this.item

                binding.deleteItem.setOnClickListener {
                    listener?.onDeleteItemBtnClicked(this)
                }

                binding.editItem.setOnClickListener {
                    listener?.onEditItemBtnClicked(this)
                }
            }
        }

    }

    override fun getItemCount(): Int {

        return list.size

    }

    interface ItemAdaptorInteraction {
        fun onDeleteItemBtnClicked(itemData: ItemData)
        fun onEditItemBtnClicked(itemData: ItemData)
    }
}