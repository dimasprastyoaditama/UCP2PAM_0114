package com.example.ucp2pam.repository

import com.example.ucp2pam.datastore.TokenManager
import com.example.ucp2pam.model.Hewan
import com.example.ucp2pam.model.HewanRequest
import com.example.ucp2pam.model.LoginRequest
import com.example.ucp2pam.model.LoginResponse
import com.example.ucp2pam.model.RegisterRequest
import com.example.ucp2pam.model.RegisterResponse
import com.example.ucp2pam.network.TernakApiService
import kotlinx.coroutines.flow.Flow
import org.json.JSONObject
import retrofit2.Response

interface TernakRepository {
    val tokenFlow: Flow<String?>
    suspend fun login(email: String, password: String): Result<LoginResponse>
    suspend fun register(username: String, email: String, password: String): Result<RegisterResponse>
    suspend fun logout()
    suspend fun getAllHewan(): Result<List<Hewan>>
    suspend fun getHewanById(id: Int): Result<Hewan>
    suspend fun createHewan(request: HewanRequest): Result<Hewan>
    suspend fun updateHewan(id: Int, request: HewanRequest): Result<Hewan>
    suspend fun deleteHewan(id: Int): Result<String>
}

class NetworkTernakRepository(
    private val apiService: TernakApiService,
    private val tokenManager: TokenManager
) : TernakRepository {

    override val tokenFlow: Flow<String?> = tokenManager.tokenFlow

    private fun parseErrorMessage(response: Response<*>): String {
        return try {
            val errorBody = response.errorBody()?.string()
            if (!errorBody.isNullOrBlank()) {
                JSONObject(errorBody).optString("message", "Terjadi kesalahan (${response.code()})")
            } else {
                "Terjadi kesalahan (${response.code()})"
            }
        } catch (e: Exception) {
            "Terjadi kesalahan (${response.code()})"
        }
    }

    override suspend fun login(email: String, password: String): Result<LoginResponse> {
        return try {
            val response = apiService.login(LoginRequest(email, password))
            if (response.isSuccessful && response.body() != null) {
                val body = response.body()!!
                val jwt = body.getValidToken()
                if (!jwt.isNullOrBlank()) {
                    tokenManager.saveToken(jwt)
                    Result.success(body)
                } else {
                    Result.failure(Exception("Token autentikasi tidak ditemukan pada respons server"))
                }
            } else {
                Result.failure(Exception(parseErrorMessage(response)))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal terhubung ke server: ${e.localizedMessage}"))
        }
    }

    override suspend fun register(
        username: String,
        email: String,
        password: String
    ): Result<RegisterResponse> {
        return try {
            val response = apiService.register(RegisterRequest(username, email, password))
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception(parseErrorMessage(response)))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal terhubung ke server: ${e.localizedMessage}"))
        }
    }

    override suspend fun logout() {
        tokenManager.clearToken()
    }

    override suspend fun getAllHewan(): Result<List<Hewan>> {
        return try {
            val response = apiService.getAllHewan()
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!.data)
            } else {
                Result.failure(Exception(parseErrorMessage(response)))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal memuat data katalog: ${e.localizedMessage}"))
        }
    }

    override suspend fun getHewanById(id: Int): Result<Hewan> {
        return try {
            val response = apiService.getHewanById(id)
            val hewan = response.body()?.data
            if (response.isSuccessful && hewan != null) {
                Result.success(hewan)
            } else {
                Result.failure(Exception(parseErrorMessage(response)))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal memuat detail hewan: ${e.localizedMessage}"))
        }
    }

    override suspend fun createHewan(request: HewanRequest): Result<Hewan> {
        return try {
            val response = apiService.createHewan(request)
            val hewan = response.body()?.data
            if (response.isSuccessful && hewan != null) {
                Result.success(hewan)
            } else {
                Result.failure(Exception(parseErrorMessage(response)))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal menambahkan hewan: ${e.localizedMessage}"))
        }
    }

    override suspend fun updateHewan(id: Int, request: HewanRequest): Result<Hewan> {
        return try {
            val response = apiService.updateHewan(id, request)
            val hewan = response.body()?.data
            if (response.isSuccessful && hewan != null) {
                Result.success(hewan)
            } else {
                Result.failure(Exception(parseErrorMessage(response)))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal memperbarui data hewan: ${e.localizedMessage}"))
        }
    }

    override suspend fun deleteHewan(id: Int): Result<String> {
        return try {
            val response = apiService.deleteHewan(id)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!.message)
            } else {
                Result.failure(Exception(parseErrorMessage(response)))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal menghapus data hewan: ${e.localizedMessage}"))
        }
    }
}