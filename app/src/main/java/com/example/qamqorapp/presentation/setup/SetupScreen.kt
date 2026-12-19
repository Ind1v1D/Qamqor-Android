package com.example.qamqorapp.presentation.setup

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.qamqorapp.R
import com.example.qamqorapp.presentation.components.QamqorField
import com.example.qamqorapp.presentation.theme.Dimens
import com.example.qamqorapp.presentation.theme.LocalQamqorColors
import com.example.qamqorapp.util.canPostNotifications
import org.koin.androidx.compose.koinViewModel

@Composable
fun SetupRoute(
    onDone: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val viewModel = koinViewModel<SetupViewModel>()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    val notificationPermission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { onDone() }

    LaunchedEffect(state.done) {
        if (state.done) {
            viewModel.consumeDone()
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !canPostNotifications(context)) {
                notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else {
                onDone()
            }
        }
    }

    SetupScreen(
        uiState = state,
        onEmailChange = viewModel::onEmailChange,
        onPasswordChange = viewModel::onPasswordChange,
        onSubmit = viewModel::submit,
        onRegister = viewModel::register,
        modifier = modifier,
    )
}

@Composable
fun SetupScreen(
    uiState: SetupUiState,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onRegister: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalQamqorColors.current

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = colors.panel,
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .imePadding()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 28.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            val logoRes = if (colors.isDark) {
                R.drawable.qamqor_logo_dark
            } else {
                R.drawable.qamqor_logo_light
            }
            Image(
                painter = painterResource(id = logoRes),
                contentDescription = stringResource(R.string.app_name),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(Dimens.SetupAvatar.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .border(1.dp, colors.line, RoundedCornerShape(22.dp)),
            )

            Spacer(modifier = Modifier.height(20.dp))
            Text(
                text = stringResource(R.string.setup_title),
                style = MaterialTheme.typography.displaySmall,
                color = colors.pine,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = stringResource(R.string.setup_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.inkSoft,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(28.dp))

            QamqorField(
                label = stringResource(R.string.login_username),
                value = uiState.email,
                onValueChange = onEmailChange,
                placeholder = stringResource(R.string.login_username_hint),
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Next,
                isError = uiState.emailError,
                errorText = stringResource(R.string.error_email),
                leading = {
                    Icon(
                        imageVector = Icons.Filled.Email,
                        contentDescription = null,
                        tint = colors.inkSoft,
                        modifier = Modifier.size(18.dp),
                    )
                },
            )

            Spacer(modifier = Modifier.height(Dimens.FieldGap.dp))

            QamqorField(
                label = stringResource(R.string.login_password),
                value = uiState.password,
                onValueChange = onPasswordChange,
                placeholder = stringResource(R.string.login_password_hint),
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Done,
                keyboardActions = KeyboardActions(onDone = { if (!uiState.isSaving) onSubmit() }),
                visualTransformation = PasswordVisualTransformation(),
                isError = uiState.passwordError,
                errorText = stringResource(R.string.auth_error_weak_password),
                leading = {
                    Icon(
                        imageVector = Icons.Filled.Lock,
                        contentDescription = null,
                        tint = colors.inkSoft,
                        modifier = Modifier.size(18.dp),
                    )
                },
            )

            Spacer(modifier = Modifier.height(16.dp))

            AnimatedVisibility(visible = uiState.error != null) {
                val error = uiState.error
                if (error != null) {
                    Text(
                        text = stringResource(error.messageRes),
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.lostInk,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp),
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
                        text = stringResource(R.string.setup_submit),
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            val registerBorderColor = if (colors.isDark) {
                Color(0xFFED8A24)
            } else {
                Color(0xFFF08A24)
            }
            val registerTextColor = if (colors.isDark) {
                Color(0xFFF29D38)
            } else {
                Color(0xFFD96F12)
            }
            val registerContainerColor = if (colors.isDark) {
                Color.Transparent
            } else {
                Color(0xFFFFF1DF)
            }
            OutlinedButton(
                onClick = onRegister,
                enabled = !uiState.isSaving,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(
                    width = 1.5.dp,
                    color = if (!uiState.isSaving) {
                        registerBorderColor
                    } else {
                        registerBorderColor.copy(alpha = 0.5f)
                    },
                ),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = registerContainerColor,
                    contentColor = registerTextColor,
                    disabledContainerColor = registerContainerColor.copy(alpha = 0.5f),
                    disabledContentColor = registerTextColor.copy(alpha = 0.5f),
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(Dimens.SubmitButton.dp),
            ) {
                Text(
                    text = stringResource(R.string.setup_register),
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
    }
}
