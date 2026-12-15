package com.example.apilista.data.remote.di

import com.example.apilista.data.commons.DataConstantes
import com.example.apilista.data.remote.api.RickAndMortyApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Named
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideHttpLoggingInterceptor(): HttpLoggingInterceptor {
        return HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
    }

    @Provides
    @Singleton
    fun provideOkHttpClient(
        loggingInterceptor: HttpLoggingInterceptor
    ): OkHttpClient {
        return OkHttpClient.Builder()
            .addInterceptor(loggingInterceptor)
            .connectTimeout(DataConstantes.TREINTA.toLong(), TimeUnit.SECONDS)
            .readTimeout(DataConstantes.TREINTA.toLong(), TimeUnit.SECONDS)
            .writeTimeout(DataConstantes.TREINTA.toLong(), TimeUnit.SECONDS)
            .build()
    }

    @Provides
    @Singleton
    @Named(DataConstantes.RICK_MORTY_API)
    fun provideRickMortyRetrofit(okHttpClient: OkHttpClient): Retrofit {
        return Retrofit.Builder()
            .baseUrl("https://rickandmortyapi.com/api/")
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    @Provides
    @Singleton
    fun provideRickAndMortyApiService(
        @Named(DataConstantes.RICK_MORTY_API) retrofit: Retrofit
    ): RickAndMortyApi {
        return retrofit.create(RickAndMortyApi::class.java)
    }
}