package com.example.qamqorapp.presentation.profile

import android.Manifest
import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.qamqorapp.R
import com.example.qamqorapp.domain.model.Post
import com.example.qamqorapp.domain.model.ThemeMode
import com.example.qamqorapp.presentation.components.EmptyState
import com.example.qamqorapp.presentation.components.ErrorState
import com.example.qamqorapp.presentation.components.PostPhoto
import com.example.qamqorapp.presentation.components.QamqorTopBar
import com.example.qamqorapp.presentation.components.ResolvedTag
import com.example.qamqorapp.presentation.components.SelectableChip
import com.example.qamqorapp.presentation.components.StatusTag
import com.example.qamqorapp.presentation.components.labelRes
import com.example.qamqorapp.presentation.dialogs.ConfirmDialog
import com.example.qamqorapp.presentation.dialogs.EditProfileDialog
import com.example.qamqorapp.presentation.navigation.floatingBottomBarClearance
import com.example.qamqorapp.presentation.theme.Dimens
import com.example.qamqorapp.presentation.theme.LocalQamqorColors
import com.example.qamqorapp.util.RelativeTime
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel

@Composable
fun ProfileRoute(
    onSignOut: () -> Unit,
    onOpenPost: (String) -> Unit,
    onEditPost: (String) -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val viewModel = koinViewModel<ProfileViewModel>()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    var showRationale by rememberSaveable { mutableStateOf(false) }
    var showPermanentlyDenied by rememberSaveable { mutableStateOf(false) }
    var rationaleBefore by rememberSaveable { mutableStateOf(false) }
    var askedBefore by rememberSaveable { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    val noCameraMsg = stringResource(R.string.photo_no_camera)
    val photoSaveErrorMsg = stringResource(R.string.photo_save_error)
    val profileSavedMsg = stringResource(R.string.snackbar_profile_saved)
    val postDeletedMsg = stringResource(R.string.snackbar_post_deleted)
    val postSolvedMsg = stringResource(R.string.snackbar_post_solved)
    val postReopenedMsg = stringResource(R.string.snackbar_post_reopened)

    val actionError = state.actionError
    val actionErrorText = actionError?.let { stringResource(it.messageRes) }
    LaunchedEffect(actionError) {
        if (actionError != null && actionErrorText != null) {
            onShowMessage(actionErrorText)
            viewModel.consumeActionError()
        }
    }

    val pickVisualMedia = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        viewModel.onPhotoPicked(context, uri) {
            onShowMessage(photoSaveErrorMsg)
        }
    }

    val takePicture = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        viewModel.onPhotoCaptured(success) {
            onShowMessage(photoSaveErrorMsg)
        }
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
    val requestPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) {
            launchCamera()
        } else {
            val rationaleAfter = context.findActivity()?.let { shouldShowCameraRationale(it) } == true
            if (rationaleAfter) {
                showRationale = true
            } else if (rationaleBefore || askedBefore) {
                showPermanentlyDenied = true
            } else {
                showRationale = true
            }
        }
    }
    val askForPermission: () -> Unit = {
        scope.launch {
            rationaleBefore = context.findActivity()?.let { shouldShowCameraRationale(it) } == true
            askedBefore = viewModel.askedCameraBefore()
            viewModel.markCameraAsked()
            requestPermission.launch(Manifest.permission.CAMERA)
        }
    }
    val onTakePhoto: () -> Unit = {
        if (!context.packageManager.hasSystemFeature(PackageManager.FEATURE_CAMERA_ANY)) {
            onShowMessage(noCameraMsg)
        } else {
            val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
            val activity = context.findActivity()
            when {
                granted -> launchCamera()
                activity != null && shouldShowCameraRationale(activity) -> showRationale = true
                else -> askForPermission()
            }
        }
    }
    val onPickFromGallery: () -> Unit = {
        pickVisualMedia.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
    }

    ProfileScreen(
        uiState = state,
        onOpenPost = onOpenPost,
        onEditPost = onEditPost,
        onSignOut = onSignOut,
        onPickPhoto = onPickFromGallery,
        onTakePhoto = onTakePhoto,
        onRemovePhoto = viewModel::removePhoto,
        onSaveProfile = { name, phone ->
            viewModel.saveProfile(name, phone)
            onShowMessage(profileSavedMsg)
        },
        onToggleResolved = { post ->
            viewModel.toggleResolved(post)
            onShowMessage(if (post.isResolved) postReopenedMsg else postSolvedMsg)
        },
        onDeletePost = { post ->
            viewModel.deletePost(post)
            onShowMessage(postDeletedMsg)
        },
        onRetryPosts = viewModel::retryMyPosts,
        onSetTheme = viewModel::setTheme,
        onSetLanguage = viewModel::setLanguage,
        modifier = modifier,
    )

    if (showRationale) {
        AlertDialog(
            onDismissRequest = { showRationale = false },
            title = { Text(stringResource(R.string.photo_rationale_title)) },
            text = { Text(stringResource(R.string.photo_rationale_body)) },
            confirmButton = {
                TextButton(onClick = {
                    showRationale = false
                    askForPermission()
                }) { Text(stringResource(R.string.photo_allow)) }
            },
            dismissButton = {
                TextButton(onClick = { showRationale = false }) {
                    Text(stringResource(R.string.photo_cancel))
                }
            },
        )
    }

    if (showPermanentlyDenied) {
        AlertDialog(
            onDismissRequest = { showPermanentlyDenied = false },
            title = { Text(stringResource(R.string.photo_denied_title)) },
            text = { Text(stringResource(R.string.photo_denied_body)) },
            confirmButton = {
                TextButton(onClick = {
                    showPermanentlyDenied = false
                    val intent = Intent(
                        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                        Uri.fromParts("package", context.packageName, null),
                    )
                    runCatching { context.startActivity(intent) }
                }) { Text(stringResource(R.string.photo_open_settings)) }
            },
            dismissButton = {
                TextButton(onClick = { showPermanentlyDenied = false }) {
                    Text(stringResource(R.string.photo_cancel))
                }
            },
        )
    }
}

private fun shouldShowCameraRationale(activity: Activity): Boolean =
    ActivityCompat.shouldShowRequestPermissionRationale(activity, Manifest.permission.CAMERA)

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(
    uiState: ProfileUiState,
    onOpenPost: (String) -> Unit,
    onEditPost: (String) -> Unit,
    onSignOut: () -> Unit,
    onPickPhoto: () -> Unit,
    onTakePhoto: () -> Unit,
    onRemovePhoto: () -> Unit,
    onSaveProfile: (String, String) -> Unit,
    onToggleResolved: (Post) -> Unit,
    onDeletePost: (Post) -> Unit,
    onRetryPosts: () -> Unit,
    onSetTheme: (ThemeMode) -> Unit,
    onSetLanguage: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalQamqorColors.current

    var showEdit by rememberSaveable { mutableStateOf(false) }
    var showPhotoSheet by rememberSaveable { mutableStateOf(false) }
    var showSignOut by rememberSaveable { mutableStateOf(false) }
    var pendingDeleteId by rememberSaveable { mutableStateOf<String?>(null) }

    val photoDescription = stringResource(R.string.photo_avatar_description)
    val cloudPosts = (uiState.myPosts as? MyPostsUiState.Success)?.posts.orEmpty()
    val pendingDeletePost = cloudPosts.firstOrNull { it.cloudId == pendingDeleteId }
    val initials = uiState.profile?.name
        ?.trim()
        ?.split(Regex("\\s+"))
        ?.filter { it.isNotBlank() }
        ?.take(2)
        ?.joinToString("") { it.first().uppercase() }
        .orEmpty()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = colors.bg,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            QamqorTopBar(title = stringResource(R.string.profile_title))
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(bottom = floatingBottomBarClearance() + 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item(key = "header") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(colors.panel)
                        .padding(top = 24.dp, bottom = 16.dp)
                        .padding(horizontal = Dimens.ContentPadding.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(
                        modifier = Modifier
                            .size(96.dp)
                            .clickable { showPhotoSheet = true }
                            .semantics { contentDescription = photoDescription },
                        contentAlignment = Alignment.Center,
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(
                                        listOf(colors.amberSoft, colors.dangerSoft),
                                    ),
                                )
                                .border(
                                    width = 2.5.dp,
                                    color = colors.pine.copy(alpha = 0.35f),
                                    shape = CircleShape,
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            val photo = uiState.photo
                            if (photo != null) {
                                Image(
                                    bitmap = photo,
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize(),
                                )
                            } else if (initials.isNotEmpty()) {
                                Text(
                                    text = initials,
                                    style = MaterialTheme.typography.headlineSmall.copy(
                                        fontSize = 30.sp,
                                    ),
                                    color = if (colors.isDark) colors.amber else colors.pine,
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Filled.Person,
                                    contentDescription = null,
                                    tint = colors.adoptInk,
                                    modifier = Modifier.size(40.dp),
                                )
                            }
                        }

                        // Camera edit badge
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(colors.pine)
                                .border(2.dp, colors.panel, CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_camera),
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(15.dp),
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = uiState.profile?.name?.ifBlank { "—" } ?: "—",
                        style = MaterialTheme.typography.titleLarge,
                        color = colors.ink,
                    )
                    Text(
                        text = uiState.profile?.phone?.ifBlank { "—" } ?: "—",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.inkSoft,
                        modifier = Modifier.padding(top = 2.dp),
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                    ) {
                        val linkColor = if (colors.isDark) colors.amber else colors.pine
                        TextButton(
                            onClick = { showEdit = true },
                            modifier = Modifier.defaultMinSize(minHeight = Dimens.TouchTarget.dp),
                        ) {
                            Text(
                                text = stringResource(R.string.profile_edit),
                                style = MaterialTheme.typography.labelMedium,
                                color = linkColor,
                            )
                        }
                        TextButton(
                            onClick = { showPhotoSheet = true },
                            modifier = Modifier.defaultMinSize(minHeight = Dimens.TouchTarget.dp),
                        ) {
                            Text(
                                text = stringResource(
                                    if (uiState.photo != null) R.string.photo_change else R.string.photo_add,
                                ),
                                style = MaterialTheme.typography.labelMedium,
                                color = linkColor,
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(Dimens.StatsRow.dp)
                            .padding(top = 4.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(colors.bg)
                            .border(1.dp, colors.line, RoundedCornerShape(12.dp)),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        StatCell(
                            value = cloudPosts.size,
                            label = stringResource(R.string.stat_published),
                            modifier = Modifier.weight(1f),
                        )
                        VerticalDivider()
                        StatCell(
                            value = cloudPosts.count { it.isResolved },
                            label = stringResource(R.string.stat_solved),
                            modifier = Modifier.weight(1f),
                        )
                        VerticalDivider()
                        StatCell(
                            value = uiState.favorites,
                            label = stringResource(R.string.stat_favorites),
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            item(key = "settings") {
                SettingsSection(
                    themeMode = uiState.themeMode,
                    onThemeMode = onSetTheme,
                    language = uiState.language,
                    onLanguage = onSetLanguage,
                    modifier = Modifier.padding(horizontal = Dimens.ContentPadding.dp),
                )
            }

            item(key = "section_title") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(Dimens.SectionTitle.dp)
                        .padding(start = Dimens.ContentPadding.dp, top = 8.dp),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    Text(
                        text = stringResource(R.string.profile_my_posts),
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.inkSoft,
                    )
                }
            }

            when (val myPosts = uiState.myPosts) {
                MyPostsUiState.Loading -> item(key = "my_posts_loading") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = Dimens.ContentPadding.dp, vertical = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        CircularProgressIndicator(
                            color = colors.pine,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(20.dp),
                        )
                        Text(
                            text = stringResource(R.string.my_posts_loading),
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.inkSoft,
                        )
                    }
                }

                is MyPostsUiState.Error -> item(key = "my_posts_error") {
                    ErrorState(
                        message = stringResource(myPosts.error.messageRes),
                        onRetry = onRetryPosts,
                        scrollable = false,
                    )
                }

                is MyPostsUiState.Success -> if (myPosts.posts.isEmpty()) {
                    item(key = "my_posts_empty") {
                        EmptyState(
                            icon = Icons.Filled.Info,
                            title = stringResource(R.string.profile_my_posts),
                            body = stringResource(R.string.profile_no_posts),
                            scrollable = false,
                        )
                    }
                } else {
                    items(
                        items = myPosts.posts,
                        key = { it.cloudId ?: it.id.toString() },
                    ) { post ->
                        val postId = post.cloudId.orEmpty()
                        MyPostRow(
                            post = post,
                            onClick = { if (postId.isNotEmpty()) onOpenPost(postId) },
                            onEdit = { if (postId.isNotEmpty()) onEditPost(postId) },
                            onToggleResolved = { onToggleResolved(post) },
                            onDelete = { if (postId.isNotEmpty()) pendingDeleteId = postId },
                            modifier = Modifier.padding(horizontal = Dimens.ContentPadding.dp),
                        )
                    }
                }
            }

            item(key = "sign_out") {
                OutlinedButton(
                    onClick = { showSignOut = true },
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, colors.line),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = colors.panel,
                        contentColor = colors.inkSoft,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            start = Dimens.ContentPadding.dp,
                            end = Dimens.ContentPadding.dp,
                            top = 12.dp,
                        )
                        .height(Dimens.SignOutButton.dp),
                ) {
                    Text(
                        text = stringResource(R.string.profile_signout),
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        }
    }

    if (showPhotoSheet) {
        PhotoSourceSheet(
            hasPhoto = uiState.photo != null,
            onPickFromGallery = {
                showPhotoSheet = false
                onPickPhoto()
            },
            onTakePhoto = {
                showPhotoSheet = false
                onTakePhoto()
            },
            onRemovePhoto = {
                showPhotoSheet = false
                onRemovePhoto()
            },
            onDismiss = { showPhotoSheet = false },
        )
    }

    if (showEdit) {
        EditProfileDialog(
            initialName = uiState.profile?.name.orEmpty(),
            initialPhone = uiState.profile?.phone.orEmpty(),
            onDismiss = { showEdit = false },
            onSave = { name, phone ->
                onSaveProfile(name, phone)
                showEdit = false
            },
        )
    }

    if (pendingDeletePost != null) {
        ConfirmDialog(
            title = stringResource(R.string.profile_delete),
            body = stringResource(R.string.profile_delete_confirm),
            confirmLabel = stringResource(R.string.delete),
            onDismiss = { pendingDeleteId = null },
            onConfirm = {
                val target = pendingDeletePost
                pendingDeleteId = null
                onDeletePost(target)
            },
        )
    }

    if (showSignOut) {
        ConfirmDialog(
            title = stringResource(R.string.profile_signout_title),
            body = stringResource(R.string.profile_signout_confirm),
            confirmLabel = stringResource(R.string.profile_signout),
            onDismiss = { showSignOut = false },
            onConfirm = {
                showSignOut = false
                onSignOut()
            },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PhotoSourceSheet(
    hasPhoto: Boolean,
    onPickFromGallery: () -> Unit,
    onTakePhoto: () -> Unit,
    onRemovePhoto: () -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = LocalQamqorColors.current

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = colors.panel,
        contentColor = colors.ink,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = Dimens.ContentPadding.dp)
                .padding(bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = stringResource(R.string.photo_choose_title),
                style = MaterialTheme.typography.titleLarge,
                color = colors.ink,
                modifier = Modifier.padding(bottom = 6.dp),
            )

            PhotoSheetRow(
                iconRes = R.drawable.ic_gallery,
                label = stringResource(R.string.photo_gallery),
                tint = colors.pine,
                onClick = onPickFromGallery,
            )

            PhotoSheetRow(
                iconRes = R.drawable.ic_camera,
                label = stringResource(R.string.photo_take),
                tint = colors.pine,
                onClick = onTakePhoto,
            )

            if (hasPhoto) {
                Spacer(modifier = Modifier.height(2.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(colors.dangerSoft.copy(alpha = 0.55f))
                        .clickable(onClick = onRemovePhoto)
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Delete,
                        contentDescription = null,
                        tint = colors.lostInk,
                        modifier = Modifier.size(20.dp),
                    )
                    Text(
                        text = stringResource(R.string.photo_remove),
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.lostInk,
                    )
                }
            }
        }
    }
}

@Composable
private fun PhotoSheetRow(
    iconRes: Int,
    label: String,
    tint: Color,
    onClick: () -> Unit,
) {
    val colors = LocalQamqorColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(colors.bg)
            .border(1.dp, colors.line, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Icon(
            painter = painterResource(id = iconRes),
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(20.dp),
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = colors.ink,
        )
    }
}

@Composable
private fun StatCell(value: Int, label: String, modifier: Modifier = Modifier) {
    val colors = LocalQamqorColors.current
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = value.toString(),
            style = MaterialTheme.typography.titleMedium,
            color = colors.ink,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = colors.inkSoft,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun VerticalDivider() {
    val colors = LocalQamqorColors.current
    Box(
        modifier = Modifier
            .width(1.dp)
            .height(32.dp)
            .background(colors.line),
    )
}

@Composable
private fun MyPostRow(
    post: Post,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onToggleResolved: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalQamqorColors.current
    val context = LocalContext.current
    val districtLabel = stringResource(post.district.labelRes())
    val timeLabel = RelativeTime.format(context, post.createdAt)
    val metaLine = if (timeLabel.isEmpty()) districtLabel else "$districtLabel · $timeLabel"

    val alpha = if (post.isResolved) 0.58f else 1f
    val shape = RoundedCornerShape(16.dp)

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize()
            .clip(shape)
            .clickable(onClick = onClick),
        shape = shape,
        color = colors.panel,
        border = BorderStroke(1.dp, colors.line),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                PostPhoto(
                    photoUri = post.photoUri,
                    species = post.species,
                    status = post.status,
                    placeholderIconSize = 28.dp,
                    modifier = Modifier
                        .size(68.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .alpha(alpha),
                )

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .alpha(alpha),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    if (post.isResolved) ResolvedTag() else StatusTag(post.status)
                    Text(
                        text = post.name,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                        ),
                        color = colors.ink,
                    )
                    Text(
                        text = metaLine,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.inkSoft,
                    )
                }
            }

            HorizontalDivider(color = colors.line.copy(alpha = 0.7f))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                RowActionPill(
                    icon = Icons.Filled.Edit,
                    label = stringResource(R.string.profile_action_edit),
                    tint = colors.inkSoft,
                    onClick = onEdit,
                    modifier = Modifier.weight(1f),
                )
                RowActionPill(
                    icon = if (post.isResolved) Icons.Filled.Refresh else Icons.Filled.Check,
                    label = stringResource(
                        if (post.isResolved) R.string.profile_action_reopen else R.string.profile_action_solve,
                    ),
                    tint = if (post.isResolved) colors.inkSoft else if (colors.isDark) colors.amber else colors.pine,
                    onClick = onToggleResolved,
                    modifier = Modifier.weight(1f),
                )
                RowActionPill(
                    icon = Icons.Filled.Delete,
                    label = stringResource(R.string.delete),
                    tint = colors.lostInk,
                    onClick = onDelete,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun RowActionPill(
    icon: ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalQamqorColors.current
    Row(
        modifier = modifier
            .defaultMinSize(minHeight = 36.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(colors.bg)
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = tint,
            modifier = Modifier.size(15.dp),
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
            color = tint,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsSection(
    themeMode: ThemeMode,
    onThemeMode: (ThemeMode) -> Unit,
    language: String,
    onLanguage: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalQamqorColors.current

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(colors.panel)
            .border(1.dp, colors.line, RoundedCornerShape(16.dp))
            .padding(Dimens.ContentPadding.dp),
    ) {
        Text(
            text = stringResource(R.string.settings_title),
            style = MaterialTheme.typography.labelSmall,
            color = colors.inkSoft,
        )
        Spacer(modifier = Modifier.height(14.dp))

        SettingsRow(
            title = stringResource(R.string.settings_appearance),
        ) {
            ThemeChip(
                label = stringResource(R.string.theme_system),
                selected = themeMode == ThemeMode.SYSTEM,
                onClick = { onThemeMode(ThemeMode.SYSTEM) },
            )
            ThemeChip(
                label = stringResource(R.string.theme_light),
                selected = themeMode == ThemeMode.LIGHT,
                onClick = { onThemeMode(ThemeMode.LIGHT) },
            )
            ThemeChip(
                label = stringResource(R.string.theme_dark),
                selected = themeMode == ThemeMode.DARK,
                onClick = { onThemeMode(ThemeMode.DARK) },
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        SettingsRow(
            title = stringResource(R.string.settings_language),
        ) {
            ThemeChip(
                label = stringResource(R.string.lang_en),
                selected = language == "en",
                onClick = { onLanguage("en") },
            )
            ThemeChip(
                label = stringResource(R.string.lang_ru),
                selected = language == "ru",
                onClick = { onLanguage("ru") },
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SettingsRow(
    title: String,
    content: @Composable () -> Unit,
) {
    val colors = LocalQamqorColors.current
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
            color = colors.ink,
        )
        Spacer(modifier = Modifier.height(8.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            content()
        }
    }
}

@Composable
private fun ThemeChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) = SelectableChip(label = label, selected = selected, onClick = onClick)
