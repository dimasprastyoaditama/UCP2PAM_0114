package com.example.ucp2pam.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ucp2pam.model.HewanRequest
import com.example.ucp2pam.repository.TernakRepository
import kotlinx.coroutines.launch

data class FormHewanState(
    val nama: String = "",
    val jenis: String = "",
    val tanggalLahir: String = "",
    val harga: String = "",
    val status: String = "tersedia",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isSaved: Boolean = false
)

class FormKatalogViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: TernakRepository
) : ViewModel() {

    val hewanId: Int? = savedStateHandle.get<Int>("hewanId")?.takeIf { it > 0 }
    val isEditMode: Boolean = hewanId != null

    var formState by mutableStateOf(FormHewanState())
        private set

    init {
        if (hewanId != null) {
            loadHewanData(hewanId)
        }
    }

    private fun loadHewanData(id: Int) {
        viewModelScope.launch {
            formState = formState.copy(isLoading = true)
            repository.getHewanById(id).fold(
                onSuccess = { hewan ->
                    formState = formState.copy(
                        nama = hewan.nama,
                        jenis = hewan.jenis,
                        tanggalLahir = hewan.tanggalLahir ?: "",
                        harga = hewan.harga.toString(),
                        status = hewan.status,
                        isLoading = false
                    )
                },
                onFailure = { err ->
                    formState = formState.copy(
                        isLoading = false,
                        errorMessage = err.message ?: "Gagal memuat data hewan"
                    )
                }
            )
        }
    }

    fun updateNama(value: String) {
        formState = formState.copy(nama = value, errorMessage = null)
    }

    fun updateJenis(value: String) {
        formState = formState.copy(jenis = value, errorMessage = null)
    }

    fun updateTanggalLahir(value: String) {
        formState = formState.copy(tanggalLahir = value, errorMessage = null)
    }

    fun updateHarga(value: String) {
        formState = formState.copy(harga = value, errorMessage = null)
    }

    fun updateStatus(value: String) {
        formState = formState.copy(status = value, errorMessage = null)
    }

    fun saveHewan() {
        val hargaInt = formState.harga.toIntOrNull()
        if (formState.nama.isBlank() || formState.jenis.isBlank() || hargaInt == null || hargaInt <= 0) {
            formState = formState.copy(
                errorMessage = "Nama, jenis, dan harga (angka > 0) wajib diisi"
            )
            return
        }

        val request = HewanRequest(
            nama = formState.nama.trim(),
            jenis = formState.jenis.trim(),
            tanggalLahir = formState.tanggalLahir.trim().ifBlank { null },
            harga = hargaInt,
            status = formState.status
        )

        viewModelScope.launch {
            formState = formState.copy(isLoading = true, errorMessage = null)
            val result = if (hewanId != null) {
                repository.updateHewan(hewanId, request)
            } else {
                repository.createHewan(request)
            }

            result.fold(
                onSuccess = {
                    formState = formState.copy(isLoading = false, isSaved = true)
                },
                onFailure = { err ->
                    formState = formState.copy(
                        isLoading = false,
                        errorMessage = err.message ?: "Gagal menyimpan data hewan"
                    )
                }
            )
        }
    }
}