package com.example.qamqorapp.data.mapper

import com.example.qamqorapp.data.local.entity.PostEntity
import com.example.qamqorapp.data.remote.dto.CloudPostDto
import com.example.qamqorapp.domain.model.District
import com.example.qamqorapp.domain.model.Post
import com.example.qamqorapp.domain.model.PostStatus
import com.example.qamqorapp.domain.model.Species

fun PostEntity.toDomain(): Post = Post(
    id = id,
    cloudId = cloudId,
    status = status,
    species = species,
    name = name,
    breed = breed,
    district = district,
    address = address,
    marks = marks,
    description = description,
    emoji = emoji,
    photoUri = photoUri,
    phone = phone,
    author = author,
    createdAt = createdAt,
    lastSeenAt = lastSeenAt,
    isFavorite = isFavorite,
    isMine = isMine,
    isResolved = isResolved,
    isSeed = isSeed,
)

fun Post.toEntity(): PostEntity = PostEntity(
    id = id,
    cloudId = cloudId,
    status = status,
    species = species,
    name = name,
    breed = breed,
    district = district,
    address = address,
    marks = marks,
    description = description,
    emoji = emoji,
    photoUri = photoUri,
    phone = phone,
    author = author,
    createdAt = createdAt,
    lastSeenAt = lastSeenAt,
    isFavorite = isFavorite,
    isMine = isMine,
    isResolved = isResolved,
    isSeed = isSeed,
)

fun CloudPostDto.toDomain(): Post {
    val created = createdAt?.toDate()?.time ?: System.currentTimeMillis()
    return Post(
        id = 0L,
        cloudId = id,
        status = status.toEnumOr(PostStatus.LOST),
        species = species.toEnumOr(Species.DOG),
        name = name,
        breed = breed,
        district = district.toEnumOr(District.ALMALINSKY),
        address = address,
        marks = marks,
        description = description,
        emoji = emoji,
        photoUri = "",
        phone = phone,
        author = author,
        createdAt = created,
        lastSeenAt = created,
        isFavorite = favorite,
        isMine = true,
        isResolved = resolved,
        isSeed = false,
    )
}

fun Post.toCloudDto(): CloudPostDto = CloudPostDto(
    id = cloudId.orEmpty(),
    status = status.name,
    species = species.name,
    name = name,
    breed = breed,
    district = district.name,
    address = address,
    marks = marks,
    description = description,
    emoji = emoji.ifBlank { species.name.lowercase() },
    phone = phone,
    author = author,
    resolved = isResolved,
    favorite = isFavorite,
)

private inline fun <reified T : Enum<T>> String.toEnumOr(default: T): T =
    enumValues<T>().firstOrNull { it.name.equals(trim(), ignoreCase = true) } ?: default
