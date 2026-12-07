package com.example.qamqorapp.data.mapper

import com.example.qamqorapp.data.local.entity.ProfileEntity
import com.example.qamqorapp.domain.model.UserProfile

fun ProfileEntity.toDomain(): UserProfile = UserProfile(
    name = name,
    phone = phone,
)

fun UserProfile.toEntity(): ProfileEntity = ProfileEntity(
    id = ProfileEntity.SINGLETON_ID,
    name = name,
    phone = phone,
)
