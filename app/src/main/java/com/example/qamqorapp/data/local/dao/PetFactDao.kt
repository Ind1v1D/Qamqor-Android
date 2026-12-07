package com.example.qamqorapp.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.example.qamqorapp.data.local.entity.PetFactEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PetFactDao {
    @Query("SELECT * FROM pet_facts ORDER BY id ASC")
    fun observeAll(): Flow<List<PetFactEntity>>

    @Query("SELECT * FROM pet_facts WHERE language = :language ORDER BY id ASC")
    suspend fun getByLanguage(language: String): List<PetFactEntity>

    @Query("DELETE FROM pet_facts WHERE language = :language")
    suspend fun deleteByLanguage(language: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(facts: List<PetFactEntity>)

    @Transaction
    suspend fun replaceForLanguage(language: String, facts: List<PetFactEntity>) {
        deleteByLanguage(language)
        insertAll(facts)
    }
}
