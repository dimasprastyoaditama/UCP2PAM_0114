package com.example.ucp2pam.model

import com.google.gson.annotations.SerializedName

data class Hewan(
    @SerializedName("id")
    val id: Int = 0,

    @SerializedName("nama", alternate = ["nama_hewan"])
    val nama: String = "",

    @SerializedName("jenis", alternate = ["kategori"])
    val jenis: String = "",

    @SerializedName("tanggal_lahir", alternate = ["tanggalLahir"])
    val tanggalLahir: String = "",

    @SerializedName("harga")
    val harga: Int = 0,

    @SerializedName("status")
    val status: String = ""
)

data class HewanRequest(
    @SerializedName("nama")
    val nama: String,

    @SerializedName("jenis")
    val jenis: String,

    @SerializedName("tanggal_lahir")
    val tanggalLahir: String?,

    @SerializedName("harga")
    val harga: Int,

    @SerializedName("status")
    val status: String
)

data class HewanListResponse(
    @SerializedName("status")
    val status: Boolean? = null,

    @SerializedName("message")
    val message: String = "",

    @SerializedName("data")
    val data: List<Hewan> = emptyList()
)

data class HewanSingleResponse(
    @SerializedName("status")
    val status: Boolean? = null,

    @SerializedName("message")
    val message: String = "",

    @SerializedName("data")
    val data: Hewan? = null
)

data class HewanDetailResponse(
    @SerializedName("status")
    val status: Boolean? = null,

    @SerializedName("message")
    val message: String = "",

    @SerializedName("data")
    val data: Hewan? = null
)

data class BasicResponse(
    @SerializedName("status")
    val status: Boolean? = null,

    @SerializedName("message")
    val message: String = ""
)