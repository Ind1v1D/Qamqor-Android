package com.example.qamqorapp.domain.repository

import com.example.qamqorapp.domain.model.PetFact
import com.example.qamqorapp.domain.model.PetFactsResult
import kotlinx.coroutines.flow.Flow

interface PetFactsRepository {
    fun observeCachedFacts(): Flow<List<PetFact>>
    suspend fun getFacts(language: String): PetFactsResult
}
