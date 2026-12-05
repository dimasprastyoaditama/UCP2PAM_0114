package com.example.ucp2pam.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ucp2pam.model.Hewan
import com.example.ucp2pam.repository.TernakRepository
import kotlinx.coroutines.launch

sealed interface HomeUiState {
    object Loading : HomeUiState
    data class Success(val listHewan: List<Hewan>) : HomeUiState
    data class Error(val message: String) : HomeUiState
}

class HomeViewModel(
    private val repository: TernakRepository
) : ViewModel() {

    var homeUiState: HomeUiState by mutableStateOf(HomeUiState.Loading)
        private set

    var searchQuery by mutableStateOf("")
        private set

    private var allHewanCache: List<Hewan> = emptyList()

    init {
        getAllHewan()
    }

    fun getAllHewan() {
        viewModelScope.launch {
            homeUiState = HomeUiState.Loading
            repository.getAllHewan().fold(
                onSuccess = { data ->
                    allHewanCache = data
                    applySearchFilter(searchQuery)
                },
                onFailure = { err ->
                    homeUiState = HomeUiState.Error(err.message ?: "Gagal memuat data katalog")
                }
            )
        }
    }

    fun onSearchQueryChange(query: String) {
        searchQuery = query
        applySearchFilter(query)
    }

    private fun applySearchFilter(query: String) {
        val filtered = if (query.isBlank()) {
            allHewanCache
        } else {
            allHewanCache.filter { hewan ->
                hewan.nama.contains(query, ignoreCase = true) ||
                        hewan.jenis.contains(query, ignoreCase = true) ||
                        hewan.status.contains(query, ignoreCase = true)
            }
        }
        homeUiState = HomeUiState.Success(filtered)
    }

    fun deleteHewan(id: Int) {
        viewModelScope.launch {
            repository.deleteHewan(id).fold(
                onSuccess = {
                    getAllHewan()
                },
                onFailure = { err ->
                    homeUiState = HomeUiState.Error(err.message ?: "Gagal menghapus data hewan")
                }
            )
        }
    }

    fun logout(onLoggedOut: () -> Unit) {
        viewModelScope.launch {
            repository.logout()
            onLoggedOut()
        }
    }
}