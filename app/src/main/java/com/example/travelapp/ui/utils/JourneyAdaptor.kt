package com.example.travelapp.ui.utils

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.travelapp.databinding.JourneyDataHolderBinding


class JourneyAdaptor(private val list: MutableList<JourneyData>) :
    RecyclerView.Adapter<JourneyAdaptor.JourneyViewHolder>() {

    private var listener: JourneyAdaptorInteraction? = null

    fun setListener(listener: JourneyAdaptorInteraction) {
        this.listener = listener
    }

    inner class JourneyViewHolder(val binding: JourneyDataHolderBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): JourneyViewHolder {
        val binding = JourneyDataHolderBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return JourneyViewHolder(binding)
    }

    override fun onBindViewHolder(holder: JourneyViewHolder, position: Int) {
        val journeyData = list[position]
        holder.binding.journeyData.text = journeyData.journeyTitle

        holder.binding.deleteJourney.setOnClickListener {
            listener?.onDeleteJourneyBtnClicked(journeyData)
        }

       // holder.binding.editJourney.setOnClickListener {
           // listener?.onEditJourneyBtnClicked(journeyData)
       // }
    }

    override fun getItemCount(): Int = list.size

    interface JourneyAdaptorInteraction {
        fun onDeleteJourneyBtnClicked(journeyData: JourneyData)
        //fun onEditJourneyBtnClicked(journeyData: JourneyData)
    }
}
