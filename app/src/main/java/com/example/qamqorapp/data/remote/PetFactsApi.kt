package com.example.qamqorapp.data.remote

import com.example.qamqorapp.data.remote.dto.CatFactsResponse
import com.example.qamqorapp.data.remote.dto.DogFactsResponse
import retrofit2.http.GET

interface CatFactsApi {
    @GET("facts?limit=5")
    suspend fun getFacts(): CatFactsResponse
}

interface DogFactsApi {
    @GET("api/v2/facts?limit=5")
    suspend fun getFacts(): DogFactsResponse
}
