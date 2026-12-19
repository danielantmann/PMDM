package com.example.practicaexdocker.data.remote.api

import com.example.practicaexdocker.data.model.CosaDto
import com.example.practicaexdocker.data.model.LoginRequestDto
import com.example.practicaexdocker.data.model.LoginResponseDto
import com.example.practicaexdocker.data.model.RegisterRequestDto
import com.example.practicaexdocker.data.model.RegisterResponseDto
import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    @POST("api/auth/login")
    suspend fun login(@Body body: LoginRequestDto): LoginResponseDto

    @POST("api/auth/register")
    suspend fun register(@Body body: RegisterRequestDto): RegisterResponseDto

    @GET("rest/cosas")
    suspend fun getCosas(): List<CosaDto>

    @GET("rest/cosas/{id}")
    suspend fun getCosa(@Path("id") id: Int): CosaDto

    @POST("rest/cosas")
    suspend fun createCosa(@Body cosa: CosaDto): CosaDto

    @PUT("rest/cosas")
    suspend fun updateCosa(@Query("id") id: Int, @Body cosa: CosaDto): CosaDto

    @DELETE("rest/cosas")
    suspend fun deleteCosa(@Query("id") id: Int): Response<Unit>
}