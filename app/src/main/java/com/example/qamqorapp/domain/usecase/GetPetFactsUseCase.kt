package com.example.qamqorapp.domain.usecase

import com.example.qamqorapp.domain.model.PetFactsResult
import com.example.qamqorapp.domain.repository.PetFactsRepository

class GetPetFactsUseCase(
    private val repository: PetFactsRepository,
) {
    suspend operator fun invoke(language: String): PetFactsResult = repository.getFacts(language)
}
