package com.example.travelapp.ui.utils

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.travelapp.databinding.JourneyDataHolderBinding

class JourneyAdaptor(private val list: MutableList<JourneyData>) : RecyclerView.Adapter<JourneyAdaptor.JourneyViewHolder>() {

    // Define the interface for callback actions:
    interface JourneyAdaptorInteraction {
        fun onDeleteJourneyBtnClicked(journeyData: JourneyData)
        fun onEditJourneyBtnClicked(journeyData: JourneyData)
        fun onItemClick(journeyData: JourneyData)  // For tapping on the entire item if needed.
    }

    private var listener: JourneyAdaptorInteraction? = null

    fun setListener(listener: JourneyAdaptorInteraction) {
        this.listener = listener
    }

    inner class JourneyViewHolder(val binding: JourneyDataHolderBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(journey: JourneyData) {
            binding.journeyData.text = journey.journeyTitle

            // Attach click listener to the container ("journeyDataBox") in your layout.
            binding.journeyDataBox.setOnClickListener {
                listener?.onItemClick(journey)
            }
            // Also handle edit and delete actions.
            binding.editJourney.setOnClickListener {
                listener?.onEditJourneyBtnClicked(journey)
            }
            binding.deleteJourney.setOnClickListener {
                listener?.onDeleteJourneyBtnClicked(journey)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): JourneyViewHolder {
        val binding = JourneyDataHolderBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return JourneyViewHolder(binding)
    }

    override fun onBindViewHolder(holder: JourneyViewHolder, position: Int) {
        holder.bind(list[position])
    }

    override fun getItemCount(): Int = list.size
}
