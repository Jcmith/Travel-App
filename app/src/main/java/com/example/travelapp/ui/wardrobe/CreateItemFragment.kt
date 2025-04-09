package com.example.travelapp.ui.item

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.DialogFragment
import com.example.travelapp.databinding.FragmentCreateItemBinding
import com.example.travelapp.ui.utils.ItemData
import com.google.android.material.textfield.TextInputEditText

class CreateItemFragment : DialogFragment() {

    private lateinit var binding: FragmentCreateItemBinding
    private lateinit var listener: DialogNextBtnClickListener
    private var itemData: ItemData? = null

    fun setListener(listener: DialogNextBtnClickListener) {
        this.listener = listener
    }

    companion object {
        const val TAG = "CreateItemFragment"

        @JvmStatic
        fun newInstance(itemId: String, item: String) = CreateItemFragment().apply {
            arguments = Bundle().apply {
                putString("itemId", itemId)
                putString("item", item)
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        // Inflate the layout for this fragment
        binding = FragmentCreateItemBinding.inflate(inflater, container, false)
        return binding.root
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        if (arguments != null) {
            itemData = ItemData(
                arguments?.getString("itemId").toString(),
                arguments?.getString("item").toString()
            )

            binding.itemIn.setText(itemData?.item)
        }
        registerEvents()
    }


    private fun registerEvents() {
        binding.createItemBtn.setOnClickListener {
            val item = binding.itemIn.text.toString()
            if (item.isNotEmpty()) {
                if (itemData == null) {
                    listener.onSaveItem(item, binding.itemIn)
                } else {
                    itemData?.item = item
                    listener.onUpdateItem(itemData!!, binding.itemIn)

                }

            } else {
                Toast.makeText(
                    context,
                    "Please enter a name for your item.",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        binding.createItemClose.setOnClickListener {
            dismiss()
        }
    }

    interface DialogNextBtnClickListener {
        fun onSaveItem(item: String, itemIn: TextInputEditText)
        fun onUpdateItem(itemData: ItemData, itemIn: TextInputEditText)
    }

}