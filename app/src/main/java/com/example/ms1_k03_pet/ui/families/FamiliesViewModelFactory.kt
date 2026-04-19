package com.example.ms1_k03_pet.ui.families

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.ms1_k03_pet.data.repository.FamilyRepository

class FamiliesViewModelFactory(private val repository: FamilyRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return FamiliesViewModel(repository) as T
    }
}