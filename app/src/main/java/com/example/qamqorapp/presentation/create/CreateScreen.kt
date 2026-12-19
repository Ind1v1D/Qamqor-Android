package com.example.qamqorapp.presentation.create

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.qamqorapp.R
import com.example.qamqorapp.domain.model.District
import com.example.qamqorapp.domain.model.PostStatus
import com.example.qamqorapp.domain.model.Species
import com.example.qamqorapp.presentation.components.BackButton
import com.example.qamqorapp.presentation.components.LoadingState
import com.example.qamqorapp.presentation.components.PostPhoto
import com.example.qamqorapp.presentation.components.QamqorField
import com.example.qamqorapp.presentation.components.QamqorTopBar
import com.example.qamqorapp.presentation.components.SelectableChip
import com.example.qamqorapp.presentation.components.dashedBorder
import com.example.qamqorapp.presentation.components.labelRes
import com.example.qamqorapp.presentation.components.speciesLabel
import com.example.qamqorapp.presentation.dialogs.ConfirmDialog
import com.example.qamqorapp.presentation.theme.Dimens
import com.example.qamqorapp.presentation.theme.LocalQamqorColors
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel

@Composable
fun CreateRoute(
    onBack: () -> Unit,
    onPublished: (isEdit: Boolean) -> Unit,
    onShowMessage: (String) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val viewModel = koinViewModel<CreateViewModel>()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val noCameraMsg = stringResource(R.string.photo_no_camera)

    val pickMedia = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        viewModel.onPhotoPicked(context, uri)
    }

    val takePicture = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        viewModel.onPhotoCaptured(success)
    }

    val launchCamera: () -> Unit = {
        scope.launch {
            try {
                takePicture.launch(viewModel.newCaptureUri(context))
            } catch (_: ActivityNotFoundException) {
                onShowMessage(noCameraMsg)
            }
        }
    }

    val requestCamera = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) launchCamera()
    }

    val onTakePhoto: () -> Unit = {
        if (!context.packageManager.hasSystemFeature(PackageManager.FEATURE_CAMERA_ANY)) {
            onShowMessage(noCameraMsg)
        } else {
            val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
            if (granted) {
                launchCamera()
            } else {
                requestCamera.launch(Manifest.permission.CAMERA)
            }
        }
    }

    val onPickFromGallery: () -> Unit = {
        pickMedia.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
    }

    LaunchedEffect(state.published) {
        if (state.published) {
            val isEdit = state.isEditing
            viewModel.consumePublished()
            onPublished(isEdit)
        }
    }

    CreateScreen(
        uiState = state,
        onBack = onBack,
        onStatusSelect = viewModel::selectStatus,
        onSpeciesSelect = viewModel::selectSpecies,
        onPickPhoto = onPickFromGallery,
        onTakePhoto = onTakePhoto,
        onRemovePhoto = viewModel::removePhoto,
        onNameChange = viewModel::onNameChange,
        onBreedChange = viewModel::onBreedChange,
        onDistrictSelect = viewModel::selectDistrict,
        onPhoneChange = viewModel::onPhoneChange,
        onDescriptionChange = viewModel::onDescriptionChange,
        onSubmit = viewModel::submit,
        modifier = modifier,
    )
}

@Composable
fun CreateScreen(
    uiState: CreateUiState,
    onBack: () -> Unit,
    onStatusSelect: (PostStatus) -> Unit,
    onSpeciesSelect: (Species) -> Unit,
    onPickPhoto: () -> Unit,
    onTakePhoto: () -> Unit,
    onRemovePhoto: () -> Unit,
    onNameChange: (String) -> Unit,
    onBreedChange: (String) -> Unit,
    onDistrictSelect: (District) -> Unit,
    onPhoneChange: (String) -> Unit,
    onDescriptionChange: (String) -> Unit,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalQamqorColors.current
    var showDiscardConfirm by rememberSaveable { mutableStateOf(false) }

    val handleBack: () -> Unit = {
        if (uiState.hasUnsavedChanges && !uiState.isSaving) {
            showDiscardConfirm = true
        } else {
            onBack()
        }
    }

    BackHandler(enabled = uiState.hasUnsavedChanges && !uiState.isSaving) {
        showDiscardConfirm = true
    }

    if (showDiscardConfirm) {
        ConfirmDialog(
            title = stringResource(R.string.create_discard_title),
            body = stringResource(R.string.create_discard_confirm),
            confirmLabel = stringResource(R.string.create_discard_action),
            onDismiss = { showDiscardConfirm = false },
            onConfirm = {
                showDiscardConfirm = false
                onBack()
            },
        )
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = colors.panel,
        topBar = {
            QamqorTopBar(
                title = stringResource(
                    if (uiState.isEditing) R.string.edit_title else R.string.create_title,
                ),
                navigationIcon = {
                    BackButton(
                        onClick = handleBack,
                        contentDescription = stringResource(R.string.detail_back),
                    )
                },
            )
        },
        bottomBar = {
            if (!uiState.isLoadingInitial) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(colors.panel)
                        .navigationBarsPadding()
                        .imePadding()
                        .padding(horizontal = Dimens.ContentPadding.dp, vertical = 12.dp),
                ) {
                    AnimatedVisibility(visible = uiState.publishError != null) {
                        val publishError = uiState.publishError
                        if (publishError != null) {
                            Text(
                                text = stringResource(publishError.messageRes),
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.lostInk,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 8.dp),
                            )
                        }
                    }

                    Button(
                        onClick = onSubmit,
                        enabled = !uiState.isSaving,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.amber,
                            contentColor = Color.White,
                            disabledContainerColor = colors.amber.copy(alpha = 0.6f),
                            disabledContentColor = Color.White,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(Dimens.SubmitButton.dp),
                    ) {
                        if (uiState.isSaving) {
                            CircularProgressIndicator(
                                color = Color.White,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(20.dp),
                            )
                        } else {
                            Text(
                                text = stringResource(
                                    if (uiState.isEditing) R.string.save else R.string.create_submit,
                                ),
                                style = MaterialTheme.typography.labelLarge,
                            )
                        }
                    }
                }
            }
        },
    ) { innerPadding ->
        if (uiState.isLoadingInitial) {
            LoadingState(modifier = Modifier.padding(innerPadding))
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(Dimens.ContentPadding.dp),
            verticalArrangement = Arrangement.spacedBy(Dimens.FieldGap.dp),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                SelectableChip(
                    label = stringResource(R.string.seg_lost),
                    selected = uiState.status == PostStatus.LOST,
                    onClick = { onStatusSelect(PostStatus.LOST) },
                    modifier = Modifier.weight(1f),
                )
                SelectableChip(
                    label = stringResource(R.string.seg_found),
                    selected = uiState.status == PostStatus.FOUND,
                    onClick = { onStatusSelect(PostStatus.FOUND) },
                    modifier = Modifier.weight(1f),
                )
                SelectableChip(
                    label = stringResource(R.string.seg_adopt),
                    selected = uiState.status == PostStatus.ADOPT,
                    onClick = { onStatusSelect(PostStatus.ADOPT) },
                    modifier = Modifier.weight(1f),
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Species.entries.forEach { species ->
                    SelectableChip(
                        label = speciesLabel(species),
                        selected = uiState.species == species,
                        onClick = { onSpeciesSelect(species) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            PostPhotoPicker(
                photoUri = uiState.photoUri,
                species = uiState.species,
                status = uiState.status,
                onPickPhoto = onPickPhoto,
                onTakePhoto = onTakePhoto,
                onRemovePhoto = onRemovePhoto,
            )

            QamqorField(
                label = stringResource(R.string.create_name),
                value = uiState.name,
                onValueChange = onNameChange,
                placeholder = stringResource(R.string.create_name_hint),
                isError = uiState.nameError,
                errorText = stringResource(R.string.error_required),
            )

            QamqorField(
                label = stringResource(R.string.detail_field_breed),
                value = uiState.breed,
                onValueChange = onBreedChange,
                placeholder = stringResource(R.string.create_breed_hint),
            )

            DistrictField(
                selected = uiState.district,
                isError = uiState.districtError,
                onSelect = onDistrictSelect,
            )

            QamqorField(
                label = stringResource(R.string.create_phone),
                value = uiState.phone,
                onValueChange = onPhoneChange,
                placeholder = stringResource(R.string.create_phone_hint),
                keyboardType = KeyboardType.Phone,
                isError = uiState.phoneError,
                errorText = stringResource(R.string.error_phone),
            )

            QamqorField(
                label = stringResource(R.string.create_description),
                value = uiState.description,
                onValueChange = onDescriptionChange,
                placeholder = stringResource(R.string.create_description_hint),
                minHeight = 96.dp,
                singleLine = false,
            )

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun PostPhotoPicker(
    photoUri: String,
    species: Species,
    status: PostStatus,
    onPickPhoto: () -> Unit,
    onTakePhoto: () -> Unit,
    onRemovePhoto: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalQamqorColors.current

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = stringResource(R.string.create_photo_label),
            style = MaterialTheme.typography.labelSmall,
            color = colors.inkSoft,
        )

        if (photoUri.isNotBlank()) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .clip(RoundedCornerShape(14.dp)),
                ) {
                    PostPhoto(
                        photoUri = photoUri,
                        species = species,
                        status = status,
                        contentDescription = stringResource(R.string.cd_post_photo),
                        modifier = Modifier
                            .fillMaxSize()
                            .clickable(onClick = onPickPhoto),
                    )
                    IconButton(
                        onClick = onRemovePhoto,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.56f)),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = stringResource(R.string.photo_remove),
                            tint = Color.White,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
                PhotoActionButtonsRow(
                    onPickPhoto = onPickPhoto,
                    onTakePhoto = onTakePhoto,
                )
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(colors.bg)
                    .dashedBorder(
                        color = colors.line,
                        width = 1.5.dp,
                        radius = 14.dp,
                    )
                    .padding(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = stringResource(R.string.create_photo_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.inkSoft,
                )
                PhotoActionButtonsRow(
                    onPickPhoto = onPickPhoto,
                    onTakePhoto = onTakePhoto,
                )
            }
        }
    }
}

@Composable
private fun PhotoActionButtonsRow(
    onPickPhoto: () -> Unit,
    onTakePhoto: () -> Unit,
) {
    val colors = LocalQamqorColors.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        OutlinedButton(
            onClick = onPickPhoto,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, colors.line),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = colors.panel,
                contentColor = colors.ink,
            ),
            modifier = Modifier
                .weight(1f)
                .height(44.dp),
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_gallery),
                contentDescription = null,
                tint = if (colors.isDark) colors.amber else colors.pine,
                modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = stringResource(R.string.photo_gallery_short),
                style = MaterialTheme.typography.labelMedium,
                maxLines = 1,
            )
        }
        OutlinedButton(
            onClick = onTakePhoto,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, colors.line),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = colors.panel,
                contentColor = colors.ink,
            ),
            modifier = Modifier
                .weight(1f)
                .height(44.dp),
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_camera),
                contentDescription = null,
                tint = if (colors.isDark) colors.amber else colors.pine,
                modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = stringResource(R.string.photo_camera_short),
                style = MaterialTheme.typography.labelMedium,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun DistrictField(
    selected: District?,
    isError: Boolean,
    onSelect: (District) -> Unit,
    modifier: Modifier = Modifier,
) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    val colors = LocalQamqorColors.current

    Box(modifier = modifier.fillMaxWidth()) {
        QamqorField(
            value = selected?.let { stringResource(it.labelRes()) }.orEmpty(),
            onValueChange = {},
            modifier = Modifier.fillMaxWidth(),
            label = stringResource(R.string.create_district),
            placeholder = stringResource(R.string.create_district_hint),
            readOnly = true,
            isError = isError,
            errorText = stringResource(R.string.error_required),
            textTint = if (selected == null) colors.inkSoft else colors.ink,
            trailing = {
                Text(
                    text = "▾",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.inkSoft,
                )
            },
            onBoxClick = { expanded = true },
        )

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
        ) {
            District.entries.forEach { district ->
                DropdownMenuItem(
                    text = {
                        Text(
                            text = stringResource(district.labelRes()),
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    },
                    onClick = {
                        expanded = false
                        onSelect(district)
                    },
                )
            }
        }
    }
}
