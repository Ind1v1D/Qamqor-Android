package com.example.qamqorapp.data.repository

import com.example.qamqorapp.data.local.dao.PetFactDao
import com.example.qamqorapp.data.local.entity.PetFactEntity
import com.example.qamqorapp.data.remote.CatFactsApi
import com.example.qamqorapp.data.remote.DogFactsApi
import com.example.qamqorapp.data.remote.dto.CatFactDto
import com.example.qamqorapp.data.remote.dto.CatFactsResponse
import com.example.qamqorapp.data.remote.dto.DogFactAttributes
import com.example.qamqorapp.data.remote.dto.DogFactDto
import com.example.qamqorapp.data.remote.dto.DogFactsResponse
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

class PetFactsRepositoryImplTest {

    @Test
    fun `online fetch caches facts in Room and offline falls back to cache`() = runTest {
        val dao = InMemoryPetFactDao()
        var offline = false

        val catApi = object : CatFactsApi {
            override suspend fun getFacts(): CatFactsResponse {
                if (offline) throw IOException("No network")
                return CatFactsResponse(listOf(CatFactDto("Cats sleep 16 hours a day.")))
            }
        }
        val dogApi = object : DogFactsApi {
            override suspend fun getFacts(): DogFactsResponse {
                if (offline) throw IOException("No network")
                return DogFactsResponse(listOf(DogFactDto(DogFactAttributes("Dogs have wet noses."))))
            }
        }

        val repository = PetFactsRepositoryImpl(catApi, dogApi, dao)

        // 1. Online load caches into Room
        val onlineResult = repository.getFacts("en")
        assertFalse(onlineResult.isFromCache)
        assertEquals(2, onlineResult.facts.size)

        // 2. Offline load returns cached facts from Room
        offline = true
        val offlineResult = repository.getFacts("en")
        assertTrue(offlineResult.isFromCache)
        assertEquals(2, offlineResult.facts.size)
        assertEquals("Cats sleep 16 hours a day.", offlineResult.facts[0].text)
    }

    @Test(expected = IOException::class)
    fun `offline load with empty cache throws error`() = runTest {
        val dao = InMemoryPetFactDao()
        val failingCatApi = object : CatFactsApi {
            override suspend fun getFacts(): CatFactsResponse = throw IOException("Offline")
        }
        val failingDogApi = object : DogFactsApi {
            override suspend fun getFacts(): DogFactsResponse = throw IOException("Offline")
        }

        val repository = PetFactsRepositoryImpl(failingCatApi, failingDogApi, dao)
        repository.getFacts("en")
    }
}

private class InMemoryPetFactDao : PetFactDao {
    private val items = MutableStateFlow<List<PetFactEntity>>(emptyList())
    private var nextId = 1L

    override fun observeAll(): Flow<List<PetFactEntity>> = items

    override suspend fun getByLanguage(language: String): List<PetFactEntity> =
        items.value.filter { it.language == language }

    override suspend fun deleteByLanguage(language: String) {
        items.value = items.value.filterNot { it.language == language }
    }

    override suspend fun insertAll(facts: List<PetFactEntity>) {
        val withIds = facts.map { it.copy(id = nextId++) }
        items.value = items.value + withIds
    }
}
