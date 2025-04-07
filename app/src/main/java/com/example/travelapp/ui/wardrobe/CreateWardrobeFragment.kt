package com.example.travelapp.ui.wardrobe

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.DialogFragment
import com.example.travelapp.databinding.FragmentCreateWardrobeBinding
import com.example.travelapp.ui.utils.WardrobeData
import com.google.android.material.textfield.TextInputEditText

class CreateWardrobeFragment : DialogFragment() {

    private lateinit var binding: FragmentCreateWardrobeBinding
    private lateinit var listener: DialogNextBtnClickListener
    private var wardrobeData: WardrobeData? = null

    fun setListener(listener: DialogNextBtnClickListener) {
        this.listener = listener
    }

    companion object {
        const val TAG = "CreateWardrobeFragment"

        @JvmStatic
        fun newInstance(wardrobeId: String, wardrobe: String) = CreateWardrobeFragment().apply {
            arguments = Bundle().apply {
                putString("wardrobeId", wardrobeId)
                putString("wardrobe", wardrobe)
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        // Inflate the layout for this fragment
        binding = FragmentCreateWardrobeBinding.inflate(inflater, container, false)
        return binding.root
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        if (arguments != null) {
            wardrobeData = WardrobeData(
                arguments?.getString("wardrobeId").toString(),
                arguments?.getString("wardrobe").toString()
            )

            binding.wardrobeIn.setText(wardrobeData?.wardrobe)
        }
        registerEvents()
    }


    private fun registerEvents() {
        binding.createWardrobeBtn.setOnClickListener {
            val wardrobe = binding.wardrobeIn.text.toString()
            if (wardrobe.isNotEmpty()) {
                if (wardrobeData == null) {
                    listener.onSaveWardrobe(wardrobe, binding.wardrobeIn)
                } else {
                    wardrobeData?.wardrobe = wardrobe
                    listener.onUpdateWardrobe(wardrobeData!!, binding.wardrobeIn)

                }

            } else {
                Toast.makeText(
                    context,
                    "Please enter a name for your wardrobe.",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        binding.createWardrobeClose.setOnClickListener {
            dismiss()
        }
    }

    interface DialogNextBtnClickListener {
        fun onSaveWardrobe(wardrobe: String, wardrobeIn: TextInputEditText)
        fun onUpdateWardrobe(wardrobeData: WardrobeData, wardrobeIn: TextInputEditText)
    }

}