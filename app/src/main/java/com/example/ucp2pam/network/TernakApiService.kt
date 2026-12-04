package com.example.ucp2pam.network

import com.example.ucp2pam.model.BasicResponse
import com.example.ucp2pam.model.HewanListResponse
import com.example.ucp2pam.model.HewanRequest
import com.example.ucp2pam.model.HewanSingleResponse
import com.example.ucp2pam.model.LoginRequest
import com.example.ucp2pam.model.LoginResponse
import com.example.ucp2pam.model.RegisterRequest
import com.example.ucp2pam.model.RegisterResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface TernakApiService {

    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<RegisterResponse>

    @GET("hewan")
    suspend fun getAllHewan(): Response<HewanListResponse>

    @GET("hewan/{id}")
    suspend fun getHewanById(@Path("id") id: Int): Response<HewanSingleResponse>

    @POST("hewan")
    suspend fun createHewan(@Body request: HewanRequest): Response<HewanSingleResponse>

    @PUT("hewan/{id}")
    suspend fun updateHewan(
        @Path("id") id: Int,
        @Body request: HewanRequest
    ): Response<HewanSingleResponse>

    @DELETE("hewan/{id}")
    suspend fun deleteHewan(@Path("id") id: Int): Response<BasicResponse>
}