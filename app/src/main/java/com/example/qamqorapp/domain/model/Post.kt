package com.example.qamqorapp.domain.model

data class Post(
    val id: Long = 0,
    val cloudId: String? = null,
    val status: PostStatus = PostStatus.LOST,
    val species: Species = Species.DOG,
    val name: String = "",
    val breed: String = "",
    val district: District = District.ALMALINSKY,
    val address: String = "",
    val marks: String = "",
    val description: String = "",
    val emoji: String = "",
    val photoUri: String = "",
    val phone: String = "",
    val author: String = "",
    val createdAt: Long = 0L,
    val lastSeenAt: Long? = null,
    val isFavorite: Boolean = false,
    val isMine: Boolean = false,
    val isResolved: Boolean = false,
    val isSeed: Boolean = false,
)
