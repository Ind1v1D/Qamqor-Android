package com.example.qamqorapp.domain.model

enum class PetFactCategory {
    CAT,
    DOG,
}

data class PetFact(
    val id: Long = 0L,
    val text: String,
    val category: PetFactCategory = PetFactCategory.CAT,
)

data class PetFactsResult(
    val facts: List<PetFact>,
    val isFromCache: Boolean = false,
)
