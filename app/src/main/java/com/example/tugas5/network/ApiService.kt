package com.example.tugas5.network

import com.example.tugas5.model.*
import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    @GET("api/pasien")
    suspend fun getPasien(
        @Header("Authorization") token: String
    ): Response<ApiResponse<List<Pasien>>>

    @POST("api/pasien")
    suspend fun createPasien(
        @Header("Authorization") token: String,
        @Body pasien: Pasien
    ): Response<ApiResponse<Pasien>>

    @PUT("api/pasien/{id}")
    suspend fun updatePasien(
        @Header("Authorization") token: String,
        @Path("id") id: Int,
        @Body pasien: Pasien
    ): Response<ApiResponse<Pasien>>

    @DELETE("api/pasien/{id}")
    suspend fun deletePasien(
        @Header("Authorization") token: String,
        @Path("id") id: Int
    ): Response<Unit>

    @POST("api/login")
    suspend fun login(
        @Body request: LoginRequest
    ): Response<LoginResponse>
}