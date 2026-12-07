package com.example.qamqorapp.data.mapper

import com.example.qamqorapp.data.local.entity.PetFactEntity
import com.example.qamqorapp.data.remote.dto.CatFactDto
import com.example.qamqorapp.data.remote.dto.DogFactDto
import com.example.qamqorapp.domain.model.PetFact

fun CatFactDto.toEntity(language: String): PetFactEntity = PetFactEntity(
    text = fact,
    emoji = "🐱",
    language = language,
)

fun DogFactDto.toEntity(language: String): PetFactEntity = PetFactEntity(
    text = attributes.body,
    emoji = "🐶",
    language = language,
)

fun PetFactEntity.toDomain(): PetFact = PetFact(
    id = id,
    text = text,
    emoji = emoji,
)
