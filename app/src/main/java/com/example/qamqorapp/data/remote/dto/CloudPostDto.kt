package com.example.qamqorapp.data.remote.dto

import com.example.qamqorapp.domain.model.District
import com.example.qamqorapp.domain.model.PostStatus
import com.example.qamqorapp.domain.model.Species
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.ServerTimestamp

data class CloudPostDto(
    @DocumentId val id: String = "",
    val status: String = PostStatus.LOST.name,
    val species: String = Species.DOG.name,
    val name: String = "",
    val breed: String = "",
    val district: String = District.ALMALINSKY.name,
    val address: String = "",
    val marks: String = "",
    val description: String = "",
    val emoji: String = "dog",
    val phone: String = "",
    val author: String = "",
    val resolved: Boolean = false,
    val favorite: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
)
