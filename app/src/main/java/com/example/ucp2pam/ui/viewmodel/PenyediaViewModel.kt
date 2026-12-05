package com.example.ucp2pam.ui.viewmodel

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.ucp2pam.TernakApplication

object PenyediaViewModel {
    val Factory = viewModelFactory {
        initializer {
            LoginViewModel(ternakApplication().container.ternakRepository)
        }
        initializer {
            HomeViewModel(ternakApplication().container.ternakRepository)
        }
        initializer {
            DetailViewModel(
                this.createSavedStateHandle(),
                ternakApplication().container.ternakRepository
            )
        }
        initializer {
            FormKatalogViewModel(
                this.createSavedStateHandle(),
                ternakApplication().container.ternakRepository
            )
        }
    }
}

fun CreationExtras.ternakApplication(): TernakApplication =
    (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as TernakApplication)