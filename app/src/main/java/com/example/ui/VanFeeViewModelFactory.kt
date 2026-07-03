package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.data.VanFeeRepository

class VanFeeViewModelFactory(private val repository: VanFeeRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(VanFeeViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return VanFeeViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
