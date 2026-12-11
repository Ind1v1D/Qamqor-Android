package com.example.qamqorapp.di

import androidx.room.Room
import com.example.qamqorapp.data.local.AndroidPhotoDecoder
import com.example.qamqorapp.data.local.PhotoDecoder
import com.example.qamqorapp.data.local.PostPhotoStore
import com.example.qamqorapp.data.local.ProfilePhotoStore
import com.example.qamqorapp.data.local.QamqorDatabase
import com.example.qamqorapp.data.repository.DataStoreSettingsRepository
import com.example.qamqorapp.data.repository.FirebaseAnalyticsTracker
import com.example.qamqorapp.data.repository.FirebaseAuthRepository
import com.example.qamqorapp.data.repository.FirestorePostsRepository
import com.example.qamqorapp.data.repository.FirestorePushTokenRepository
import com.example.qamqorapp.data.repository.PetFactsRepositoryImpl
import com.example.qamqorapp.data.repository.RoomPostRepository
import com.example.qamqorapp.domain.repository.AnalyticsTracker
import com.example.qamqorapp.domain.repository.AuthRepository
import com.example.qamqorapp.domain.repository.CloudPostsRepository
import com.example.qamqorapp.domain.repository.PetFactsRepository
import com.example.qamqorapp.domain.repository.PostRepository
import com.example.qamqorapp.domain.repository.PushTokenRepository
import com.example.qamqorapp.domain.repository.SettingsRepository
import com.example.qamqorapp.domain.usecase.DeletePostUseCase
import com.example.qamqorapp.domain.usecase.GetFeedUseCase
import com.example.qamqorapp.domain.usecase.GetPetFactsUseCase
import com.example.qamqorapp.domain.usecase.SavePostUseCase
import com.example.qamqorapp.domain.usecase.ToggleFavoriteUseCase
import com.example.qamqorapp.domain.usecase.ToggleResolvedUseCase
import com.example.qamqorapp.presentation.create.CreateViewModel
import com.example.qamqorapp.presentation.detail.CloudDetailViewModel
import com.example.qamqorapp.presentation.detail.DetailViewModel
import com.example.qamqorapp.presentation.facts.PetFactsViewModel
import com.example.qamqorapp.presentation.favorites.FavoritesViewModel
import com.example.qamqorapp.presentation.feed.FeedViewModel
import com.example.qamqorapp.presentation.navigation.AppShellViewModel
import com.example.qamqorapp.presentation.profile.ProfileViewModel
import com.example.qamqorapp.presentation.setup.SetupViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import java.io.File

val appModule = module {

    single {
        Room.databaseBuilder(androidContext(), QamqorDatabase::class.java, "qamqor.db")
            .addMigrations(
                QamqorDatabase.MIGRATION_1_2,
                QamqorDatabase.MIGRATION_2_3,
                QamqorDatabase.MIGRATION_3_4,
            )
            .fallbackToDestructiveMigration(dropAllTables = true)
            .build()
    }
    single { get<QamqorDatabase>().petFactDao() }

    single<PostRepository> { RoomPostRepository(get(), androidContext()) }
    single<SettingsRepository> { DataStoreSettingsRepository(androidContext()) }
    single {
        ProfilePhotoStore(
            dir = File(androidContext().filesDir, "profile"),
            authority = "${androidContext().packageName}.fileprovider",
        )
    }
    single {
        PostPhotoStore(
            dir = File(androidContext().filesDir, "post_photos"),
            authority = "${androidContext().packageName}.fileprovider",
        )
    }
    single<PhotoDecoder> { AndroidPhotoDecoder() }
    single<AuthRepository> { FirebaseAuthRepository(get(), get(), get()) }
    single<CloudPostsRepository> { FirestorePostsRepository(get(), get()) }
    single<PushTokenRepository> { FirestorePushTokenRepository(get(), get(), get()) }
    single<AnalyticsTracker> { FirebaseAnalyticsTracker(get()) }
    single<PetFactsRepository> { PetFactsRepositoryImpl(get(), get(), get()) }

    factory { GetFeedUseCase(get()) }
    factory { ToggleFavoriteUseCase(get()) }
    factory { SavePostUseCase(get(), get(), get()) }
    factory { DeletePostUseCase(get(), get(), get()) }
    factory { ToggleResolvedUseCase(get(), get(), get()) }
    factory { GetPetFactsUseCase(get()) }

    viewModel { FeedViewModel(get(), get(), get()) }
    viewModel { PetFactsViewModel(get(), get()) }
    viewModel { FavoritesViewModel(get(), get()) }
    viewModel { ProfileViewModel(get(), get(), get(), get(), get(), get(), get()) }
    viewModel { SetupViewModel(get(), get()) }
    viewModel { CreateViewModel(get(), get(), get(), get(), get()) }
    viewModel { CloudDetailViewModel(get(), get(), get(), get()) }
    viewModel { DetailViewModel(get(), get(), get(), get()) }
    viewModel { AppShellViewModel(get(), get(), get(), get(), get()) }
}
