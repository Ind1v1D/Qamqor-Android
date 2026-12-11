package com.example.qamqorapp.data.mapper

import com.example.qamqorapp.data.local.entity.PetFactEntity
import com.example.qamqorapp.data.remote.dto.CatFactDto
import com.example.qamqorapp.data.remote.dto.DogFactDto
import com.example.qamqorapp.domain.model.PetFact
import com.example.qamqorapp.domain.model.PetFactCategory

fun CatFactDto.toEntity(language: String): PetFactEntity = PetFactEntity(
    text = fact,
    emoji = PetFactCategory.CAT.name,
    language = language,
)

fun DogFactDto.toEntity(language: String): PetFactEntity = PetFactEntity(
    text = attributes.body,
    emoji = PetFactCategory.DOG.name,
    language = language,
)

fun PetFactEntity.toDomain(): PetFact = PetFact(
    id = id,
    text = text,
    category = if (emoji.equals(PetFactCategory.DOG.name, ignoreCase = true) || emoji == "dog") {
        PetFactCategory.DOG
    } else {
        PetFactCategory.CAT
    },
)
