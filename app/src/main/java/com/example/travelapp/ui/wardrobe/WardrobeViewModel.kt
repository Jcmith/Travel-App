package com.example.travelapp.ui.wardrobe

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class WardrobeViewModel : ViewModel() {

    private val _text = MutableLiveData<String>().apply {
        value = "This is wardrobe Fragment"
    }
    val text: LiveData<String> = _text
}