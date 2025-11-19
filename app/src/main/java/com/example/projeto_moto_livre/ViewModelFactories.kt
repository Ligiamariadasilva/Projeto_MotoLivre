package com.example.projeto_moto_livre

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.projeto_moto_livre.data.viewmodel.AuthViewModel
import com.example.projeto_moto_livre.data.viewmodel.MotoViewModel

class AuthViewModelFactory(private val application: MotoLivreApplication) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AuthViewModel::class.java)) {
            return AuthViewModel(application) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

class MotoViewModelFactory(private val application: MotoLivreApplication) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MotoViewModel::class.java)) {
            return MotoViewModel(application) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}