package com.example.qamqorapp.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class CatFactDto(
    val fact: String,
)

@Serializable
data class CatFactsResponse(
    val data: List<CatFactDto>,
)

@Serializable
data class DogFactAttributes(
    val body: String,
)

@Serializable
data class DogFactDto(
    val attributes: DogFactAttributes,
)

@Serializable
data class DogFactsResponse(
    val data: List<DogFactDto>,
)
