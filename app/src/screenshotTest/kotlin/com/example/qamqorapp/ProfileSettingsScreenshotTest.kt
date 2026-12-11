package com.example.qamqorapp

import android.content.res.Configuration.UI_MODE_NIGHT_YES
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.android.tools.screenshot.PreviewTest
import com.example.qamqorapp.data.local.Seed
import com.example.qamqorapp.domain.model.District
import com.example.qamqorapp.domain.model.PetFact
import com.example.qamqorapp.domain.model.PetFactCategory
import com.example.qamqorapp.domain.model.Post
import com.example.qamqorapp.domain.model.PostStatus
import com.example.qamqorapp.domain.model.Species
import com.example.qamqorapp.domain.model.ThemeMode
import com.example.qamqorapp.domain.model.UserProfile
import com.example.qamqorapp.presentation.create.CreateScreen
import com.example.qamqorapp.presentation.create.CreateUiState
import com.example.qamqorapp.presentation.detail.DetailScreen
import com.example.qamqorapp.presentation.detail.DetailUiState
import com.example.qamqorapp.presentation.facts.PetFactsScreen
import com.example.qamqorapp.presentation.facts.PetFactsUiState
import com.example.qamqorapp.presentation.feed.FeedScreen
import com.example.qamqorapp.presentation.feed.FeedUiState
import com.example.qamqorapp.presentation.profile.MyPostsUiState
import com.example.qamqorapp.presentation.profile.ProfileScreen
import com.example.qamqorapp.presentation.profile.ProfileUiState
import com.example.qamqorapp.presentation.profile.SettingsSection
import com.example.qamqorapp.presentation.setup.SetupScreen
import com.example.qamqorapp.presentation.setup.SetupUiState
import com.example.qamqorapp.presentation.theme.LocalQamqorColors
import com.example.qamqorapp.presentation.theme.QamqorTheme

private val samplePosts = listOf(
    Post(
        id = 1,
        cloudId = "post-1",
        status = PostStatus.LOST,
        species = Species.DOG,
        name = "Rex, shepherd mix",
        breed = "Shepherd mix",
        district = District.ALMALINSKY,
        address = "Satpayev St.",
        marks = "Red collar",
        description = "Spooked by the fireworks and ran out of our yard. Calm and answers to his name.",
        photoUri = Seed.PHOTO_REX,
        phone = "+7 707 000 00 00",
        author = "Aigerim K.",
        isFavorite = true,
        isMine = true,
    ),
    Post(
        id = 2,
        status = PostStatus.FOUND,
        species = Species.CAT,
        name = "Ginger cat, no collar",
        breed = "Domestic shorthair",
        district = District.MEDEUSKY,
        address = "52 Abay Ave.",
        marks = "White spot on forehead",
        description = "Friendly ginger cat sitting near the entrance for three days.",
        photoUri = Seed.PHOTO_GINGER_CAT,
        phone = "+7 700 111 22 33",
        author = "Dauren S.",
        isFavorite = false,
    ),
    Post(
        id = 3,
        status = PostStatus.ADOPT,
        species = Species.CAT,
        name = "Murka, 1 year, spayed",
        breed = "Domestic shorthair",
        district = District.BOSTANDYK,
        address = "Dos shelter",
        marks = "Grey tabby coat",
        description = "Litter-trained, calm and vaccinated. Looking for a warm home.",
        photoUri = Seed.PHOTO_MURKA,
        phone = "+7 707 000 00 00",
        author = "Madina Zh.",
        isFavorite = true,
    ),
)

@PreviewTest
@Preview(name = "01 Setup Light", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
fun Screen01SetupLight() {
    QamqorTheme(darkTheme = false) {
        SetupScreen(
            uiState = SetupUiState(email = "aigerim@qamqor.kz", password = "••••••"),
            onEmailChange = {},
            onPasswordChange = {},
            onSubmit = {},
            onRegister = {},
        )
    }
}

@PreviewTest
@Preview(name = "02 Feed Light", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
fun Screen02FeedLight() {
    QamqorTheme(darkTheme = false) {
        FeedScreen(
            uiState = FeedUiState(posts = samplePosts, activeCount = 6, isLoading = false),
            onQueryChange = {},
            onApplyFilters = {},
            onClearFilters = {},
            onFavouriteClick = {},
            onRetry = {},
            onOpenPost = {},
            onCreatePost = {},
        )
    }
}

@PreviewTest
@Preview(name = "03 Feed Dark", showBackground = true, uiMode = UI_MODE_NIGHT_YES, widthDp = 390, heightDp = 844)
@Composable
fun Screen03FeedDark() {
    QamqorTheme(darkTheme = true) {
        FeedScreen(
            uiState = FeedUiState(posts = samplePosts, activeCount = 6, isLoading = false),
            onQueryChange = {},
            onApplyFilters = {},
            onClearFilters = {},
            onFavouriteClick = {},
            onRetry = {},
            onOpenPost = {},
            onCreatePost = {},
        )
    }
}

@PreviewTest
@Preview(name = "04 Detail Light", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
fun Screen04DetailLight() {
    QamqorTheme(darkTheme = false) {
        DetailScreen(
            uiState = DetailUiState(post = samplePosts.first(), author = "Aigerim K.", isLoading = false),
            onBack = {},
            onRetry = {},
            onToggleFavorite = {},
            onEdit = {},
            onDelete = {},
        )
    }
}

@PreviewTest
@Preview(name = "05 Create Light", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
fun Screen05CreateLight() {
    QamqorTheme(darkTheme = false) {
        CreateScreen(
            uiState = CreateUiState(
                status = PostStatus.LOST,
                species = Species.DOG,
                photoUri = Seed.PHOTO_REX,
                name = "Rex, shepherd mix",
                breed = "Shepherd mix",
                district = District.ALMALINSKY,
                phone = "+7 707 000 00 00",
                description = "Spooked by fireworks near Satpayev St.",
            ),
            onBack = {},
            onStatusSelect = {},
            onSpeciesSelect = {},
            onPickPhoto = {},
            onTakePhoto = {},
            onRemovePhoto = {},
            onNameChange = {},
            onBreedChange = {},
            onDistrictSelect = {},
            onPhoneChange = {},
            onDescriptionChange = {},
            onSubmit = {},
        )
    }
}

@PreviewTest
@Preview(name = "06 Facts Offline Dark", showBackground = true, uiMode = UI_MODE_NIGHT_YES, widthDp = 390, heightDp = 844)
@Composable
fun Screen06FactsDark() {
    QamqorTheme(darkTheme = true) {
        PetFactsScreen(
            uiState = PetFactsUiState.Success(
                facts = listOf(
                    PetFact(1, "Cats sleep 12 to 16 hours a day to conserve energy.", PetFactCategory.CAT),
                    PetFact(2, "A dog's nose print is as unique as a human fingerprint.", PetFactCategory.DOG),
                    PetFact(3, "Purring can vibrate at a frequency that helps cats heal.", PetFactCategory.CAT),
                ),
                isFromCache = true,
            ),
            onRetry = {},
        )
    }
}

@PreviewTest
@Preview(name = "07 Profile Dark", showBackground = true, uiMode = UI_MODE_NIGHT_YES, widthDp = 390, heightDp = 844)
@Composable
fun Screen07ProfileDark() {
    QamqorTheme(darkTheme = true) {
        ProfileScreen(
            uiState = ProfileUiState(
                profile = UserProfile(name = "Aigerim K.", phone = "+7 707 000 00 00"),
                favorites = 2,
                isLoading = false,
                themeMode = ThemeMode.DARK,
                language = "en",
                myPosts = MyPostsUiState.Success(listOf(samplePosts.first())),
            ),
            onOpenPost = {},
            onEditPost = {},
            onSignOut = {},
            onPickPhoto = {},
            onTakePhoto = {},
            onRemovePhoto = {},
            onSaveProfile = { _, _ -> },
            onToggleResolved = {},
            onDeletePost = {},
            onRetryPosts = {},
            onSetTheme = {},
            onSetLanguage = {},
        )
    }
}

@PreviewTest
@Preview(name = "Settings EN light", showBackground = true, widthDp = 360, heightDp = 420)
@Composable
fun SettingsEnLight() = SettingsScreenshot(dark = false, language = "en")

@PreviewTest
@Preview(name = "Settings EN dark", showBackground = true, uiMode = UI_MODE_NIGHT_YES, widthDp = 360, heightDp = 420)
@Composable
fun SettingsEnDark() = SettingsScreenshot(dark = true, language = "en")

@Composable
private fun SettingsScreenshot(dark: Boolean, language: String) {
    QamqorTheme(darkTheme = dark) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(LocalQamqorColors.current.bg)
                .padding(16.dp),
        ) {
            SettingsSection(
                themeMode = ThemeMode.SYSTEM,
                onThemeMode = {},
                language = language,
                onLanguage = {},
            )
        }
    }
}
