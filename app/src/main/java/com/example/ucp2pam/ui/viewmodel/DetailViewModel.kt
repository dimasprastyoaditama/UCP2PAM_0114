package com.example.ucp2pam.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ucp2pam.model.Hewan
import com.example.ucp2pam.repository.TernakRepository
import kotlinx.coroutines.launch

sealed interface DetailUiState {
    object Loading : DetailUiState
    data class Success(val hewan: Hewan) : DetailUiState
    data class Error(val message: String) : DetailUiState
}

class DetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: TernakRepository
) : ViewModel() {

    private val hewanId: Int = checkNotNull(savedStateHandle["hewanId"])

    var detailUiState: DetailUiState by mutableStateOf(DetailUiState.Loading)
        private set

    init {
        getHewanById()
    }

    fun getHewanById() {
        viewModelScope.launch {
            detailUiState = DetailUiState.Loading
            repository.getHewanById(hewanId).fold(
                onSuccess = { hewan ->
                    detailUiState = DetailUiState.Success(hewan)
                },
                onFailure = { err ->
                    detailUiState = DetailUiState.Error(err.message ?: "Gagal memuat detail hewan")
                }
            )
        }
    }

    fun deleteHewan(onDeleted: () -> Unit) {
        viewModelScope.launch {
            repository.deleteHewan(hewanId).fold(
                onSuccess = { onDeleted() },
                onFailure = { err ->
                    detailUiState = DetailUiState.Error(err.message ?: "Gagal menghapus hewan")
                }
            )
        }
    }
}