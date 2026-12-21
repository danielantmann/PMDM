package com.example.practicaapimusica.data.remote.api

import com.example.practicaapimusica.data.model.CancionRequestDto
import com.example.practicaapimusica.data.model.CancionResponseDto
import com.example.practicaapimusica.data.model.GeneroDto
import com.example.practicaapimusica.data.model.LoginRequestDto
import com.example.practicaapimusica.data.model.LoginResponseDto
import com.example.practicaapimusica.data.model.RegisterRequestDto
import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    // ── Autenticación ──
    @POST("auth/login")
    suspend fun login(@Body body: LoginRequestDto): LoginResponseDto

    @POST("auth/register")
    suspend fun register(@Body body: RegisterRequestDto): LoginResponseDto

    @POST("auth/logout")
    suspend fun logout(): Response<Unit>

    // ── Música (GET público / privado) ──
    @GET("rest/musica")
    suspend fun getMusica(): List<CancionResponseDto>

    @GET("rest/musica/mias")
    suspend fun getMisCanciones(): List<CancionResponseDto>

    @GET("rest/generos")
    suspend fun getGeneros(): List<GeneroDto>

    // ── CRUD de canciones (requiere sesión) ──
    @POST("rest/musica")
    suspend fun createCancion(@Body body: CancionRequestDto): CancionResponseDto

    @PUT("rest/musica/{id}")
    suspend fun updateCancion(
        @Path("id") id: Int,
        @Body body: CancionRequestDto
    ): CancionResponseDto

    @DELETE("rest/musica/{id}")
    suspend fun deleteCancion(@Path("id") id: Int): Response<Unit>
}