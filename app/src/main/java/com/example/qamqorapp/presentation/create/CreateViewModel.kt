package com.example.qamqorapp.presentation.create

import android.content.Context
import android.net.Uri
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.qamqorapp.data.local.PostPhotoStore
import com.example.qamqorapp.domain.model.District
import com.example.qamqorapp.domain.model.Post
import com.example.qamqorapp.domain.model.PostStatus
import com.example.qamqorapp.domain.model.Species
import com.example.qamqorapp.domain.repository.CloudPostsRepository
import com.example.qamqorapp.domain.repository.PostRepository
import com.example.qamqorapp.domain.usecase.SavePostUseCase
import com.example.qamqorapp.presentation.CloudError
import com.example.qamqorapp.presentation.toCloudError
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class CreateUiState(
    val editingCloudId: String? = null,
    val status: PostStatus = PostStatus.LOST,
    val species: Species = Species.DOG,
    val photoUri: String = "",
    val name: String = "",
    val breed: String = "",
    val district: District? = null,
    val address: String = "",
    val marks: String = "",
    val phone: String = "",
    val description: String = "",

    val nameError: Boolean = false,
    val phoneError: Boolean = false,
    val districtError: Boolean = false,

    val isLoadingInitial: Boolean = false,
    val isSaving: Boolean = false,
    val published: Boolean = false,
    val publishError: CloudError? = null,
) {
    val isEditing: Boolean get() = !editingCloudId.isNullOrBlank()
}

class CreateViewModel(
    private val localPosts: PostRepository,
    private val cloudPosts: CloudPostsRepository,
    private val savePost: SavePostUseCase,
    private val postPhotoStore: PostPhotoStore,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val editPostId: String? = savedStateHandle.get<String>(ARG_POST_ID)?.takeIf { it.isNotBlank() }

    private val _uiState = MutableStateFlow(
        CreateUiState(
            editingCloudId = editPostId,
            isLoadingInitial = editPostId != null,
        ),
    )
    val uiState: StateFlow<CreateUiState> = _uiState.asStateFlow()

    init {
        if (editPostId != null) {
            loadExistingPost(editPostId)
        } else {
            prefillFromProfile()
        }
    }

    private fun loadExistingPost(cloudId: String) {
        viewModelScope.launch {
            try {
                val localPost = localPosts.findByCloudId(cloudId)
                val post = cloudPosts.getPost(cloudId) ?: localPost
                if (post != null) {
                    val photoUri = post.photoUri.ifBlank { localPost?.photoUri.orEmpty() }
                    _uiState.update {
                        it.copy(
                            editingCloudId = cloudId,
                            status = post.status,
                            species = post.species,
                            photoUri = photoUri,
                            name = post.name,
                            breed = post.breed,
                            district = post.district,
                            address = post.address,
                            marks = post.marks,
                            phone = post.phone,
                            description = post.description,
                            isLoadingInitial = false,
                        )
                    }
                } else {
                    _uiState.update { it.copy(isLoadingInitial = false) }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoadingInitial = false, publishError = e.toCloudError()) }
            }
        }
    }

    private fun prefillFromProfile() {
        viewModelScope.launch {
            val profile = localPosts.currentProfile() ?: return@launch
            _uiState.update { state ->
                if (state.phone.isBlank()) state.copy(phone = profile.phone) else state
            }
        }
    }

    fun selectStatus(value: PostStatus) = _uiState.update { it.copy(status = value) }
    fun selectSpecies(value: Species) = _uiState.update { it.copy(species = value) }
    fun removePhoto() = _uiState.update { it.copy(photoUri = "") }

    suspend fun newCaptureUri(context: Context): Uri = withContext(Dispatchers.IO) {
        postPhotoStore.newCaptureUri(context)
    }

    fun onPhotoCaptured(success: Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            if (success) {
                val path = postPhotoStore.commitCapture()
                if (path != null) {
                    _uiState.update { it.copy(photoUri = path) }
                }
            } else {
                postPhotoStore.discardCapture()
            }
        }
    }

    fun onPhotoPicked(context: Context, uri: Uri?) {
        if (uri == null) return
        viewModelScope.launch(Dispatchers.IO) {
            val path = runCatching {
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    postPhotoStore.saveFromStream(stream)
                }
            }.getOrNull()
            if (path != null) {
                _uiState.update { it.copy(photoUri = path) }
            }
        }
    }

    fun selectDistrict(value: District) = _uiState.update {
        it.copy(district = value, districtError = false)
    }

    fun onNameChange(value: String) = _uiState.update {
        it.copy(name = value, nameError = false)
    }

    fun onBreedChange(value: String) = _uiState.update { it.copy(breed = value) }
    fun onAddressChange(value: String) = _uiState.update { it.copy(address = value) }
    fun onMarksChange(value: String) = _uiState.update { it.copy(marks = value) }

    fun onPhoneChange(value: String) = _uiState.update {
        it.copy(phone = value, phoneError = false)
    }

    fun onDescriptionChange(value: String) = _uiState.update { it.copy(description = value) }

    fun submit() {
        val state = _uiState.value

        val nameOk = state.name.isNotBlank()
        val phoneOk = state.phone.filter { it.isDigit() }.length >= 10
        val districtOk = state.district != null

        if (!nameOk || !phoneOk || !districtOk) {
            _uiState.update {
                it.copy(nameError = !nameOk, phoneError = !phoneOk, districtError = !districtOk)
            }
            return
        }

        _uiState.update { it.copy(isSaving = true, publishError = null) }
        viewModelScope.launch {
            try {
                savePost(
                    Post(
                        cloudId = state.editingCloudId,
                        status = state.status,
                        species = state.species,
                        name = state.name,
                        breed = state.breed,
                        district = state.district ?: District.ALMALINSKY,
                        address = state.address,
                        marks = state.marks,
                        description = state.description,
                        emoji = "",
                        photoUri = state.photoUri,
                        phone = state.phone,
                    ),
                )
                _uiState.update { it.copy(isSaving = false, published = true) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { it.copy(isSaving = false, publishError = e.toCloudError()) }
            }
        }
    }

    fun consumePublished() = _uiState.update { it.copy(published = false) }

    companion object {
        const val ARG_POST_ID = "postId"
    }
}
