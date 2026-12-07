package com.example.qamqorapp.domain.model

data class PetFact(
    val id: Long = 0L,
    val text: String,
    val emoji: String,
)

data class PetFactsResult(
    val facts: List<PetFact>,
    val isFromCache: Boolean = false,
)
