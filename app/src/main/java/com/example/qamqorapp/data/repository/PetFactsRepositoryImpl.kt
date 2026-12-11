package com.example.qamqorapp.data.repository

import com.example.qamqorapp.data.local.LocalPetFacts
import com.example.qamqorapp.data.local.dao.PetFactDao
import com.example.qamqorapp.data.local.entity.PetFactEntity
import com.example.qamqorapp.data.mapper.toDomain
import com.example.qamqorapp.data.mapper.toEntity
import com.example.qamqorapp.data.remote.CatFactsApi
import com.example.qamqorapp.data.remote.DogFactsApi
import com.example.qamqorapp.domain.model.PetFact
import com.example.qamqorapp.domain.model.PetFactsResult
import com.example.qamqorapp.domain.repository.PetFactsRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class PetFactsRepositoryImpl(
    private val catApi: CatFactsApi,
    private val dogApi: DogFactsApi,
    private val petFactDao: PetFactDao,
) : PetFactsRepository {

    override fun observeCachedFacts(): Flow<List<PetFact>> =
        petFactDao.observeAll().map { entities -> entities.map { it.toDomain() } }

    override suspend fun getFacts(language: String): PetFactsResult = withContext(Dispatchers.IO) {
        if (language == "ru") {
            val entities = LocalPetFacts.russian.map {
                PetFactEntity(text = it.text, emoji = it.category.name, language = "ru")
            }
            petFactDao.replaceForLanguage("ru", entities)
            return@withContext PetFactsResult(
                facts = petFactDao.getByLanguage("ru").map { it.toDomain() },
                isFromCache = false,
            )
        }

        try {
            val catEntities = catApi.getFacts().data.map { it.toEntity(language) }
            val dogEntities = dogApi.getFacts().data.map { it.toEntity(language) }
            val combined = catEntities + dogEntities
            if (combined.isNotEmpty()) {
                petFactDao.replaceForLanguage(language, combined)
            }
            PetFactsResult(
                facts = petFactDao.getByLanguage(language).map { it.toDomain() },
                isFromCache = false,
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val cached = petFactDao.getByLanguage(language).map { it.toDomain() }
            if (cached.isNotEmpty()) {
                PetFactsResult(facts = cached, isFromCache = true)
            } else {
                throw e
            }
        }
    }
}
