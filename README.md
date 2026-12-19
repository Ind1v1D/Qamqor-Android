# Qamqor 🐾

**Qamqor** is an Android app for **lost, found, and rehoming pets in Almaty**. Users can browse local announcements, search and filter by status/species/district, save favorites, publish/edit/resolve/delete their own announcements synced with Cloud Firestore, read cat & dog facts loaded from REST APIs with offline Room caching, take a profile photo with the device camera, and switch between Light/Dark themes and English/Russian languages.

Built with **Kotlin**, **Jetpack Compose (Material 3)**, **Clean Architecture (Presentation / Domain / Data / DI)**, **Koin**, **Room**, **Preferences DataStore**, **Retrofit**, and **Firebase (Auth, Firestore, FCM, Analytics)**.

---

## Demo Video

- **2-minute demo video:** [Watch Demo Video on Google Drive](https://drive.google.com/file/d/1qgIGKivJsZm-Awli-iU0sIBxYPKC2qWY/view?usp=drive_link)
- **Debug APK:** Built via `./gradlew assembleDebug` → `app/build/outputs/apk/debug/app-debug.apk` (attach to a GitHub Release).

---

## Screenshots

| Launch Logo (Light) | Feed (Light) | Feed (Dark) |
|---|---|---|
| ![Splash Light](screenshots/01-splash-light.png) | ![Feed Light](screenshots/02-feed-light.png) | ![Feed Dark](screenshots/03-feed-dark.png) |

| Post Detail (Light) | Create / Edit Post (Light) | Profile & My Posts (Dark) |
|---|---|---|
| ![Detail Light](screenshots/04-detail-light.png) | ![Create Light](screenshots/05-create-light.png) | ![Profile Dark](screenshots/07-profile-dark.png) |

| Pet Facts Offline Cache (Dark) |
|---|
| ![Pet Facts Dark](screenshots/06-facts-dark.png) |

---

## Features

- **Firebase Authentication:** Email & password sign-up, sign-in, sign-out, and automatic session persistence across app restarts.
- **Full CRUD on Pet Posts (Room + Firestore):**
  - **Create:** Publish a new lost, found, or rehoming announcement with status, species, emoji, name, breed, Almaty district, phone, and description (saved to Firestore `users/{uid}/posts` and local Room).
  - **Read:** Browse the live Feed with debounced search, status segments, species & district filter chips, Post Details screen, Favorites screen, and My Posts live stream in Profile.
  - **Update:** Edit any of your published posts, mark posts as solved/active, and toggle favorites.
  - **Delete:** Delete your posts with a confirmation dialog (removed from both Firestore and Room).
- **REST API + Room Offline Caching:** Fetches cat facts (`https://catfact.ninja/facts?limit=5`) and dog facts (`https://dogapi.dog/api/v2/facts?limit=5`) via Retrofit + `kotlinx.serialization`, caches them in Room (`pet_facts` table), and displays the cached facts offline with a banner and Retry action.
- **Device Feature with Runtime Permission:** Profile photo capture using Android Camera (`ActivityResultContracts.TakePicture` + `FileProvider`) with full `CAMERA` runtime permission flow (Deny shows a rationale explanation dialog, permanently denied links to App Settings, Allow opens the camera).
- **Push Notifications & Analytics:** `PushService` (`FirebaseMessagingService`) registered in `AndroidManifest.xml` handles FCM tokens and notifications; Firebase Analytics tracks screen views and post actions.
- **Persistent Settings (DataStore):** Theme (System / Light / Dark) and Language (EN / RU) are saved with Jetpack Preferences DataStore and survive app restarts.
- **UI/UX Polish:** Custom Material 3 terracotta & cream theme (Light & Dark), custom launcher icon, `Scaffold` + `TopAppBar`, `LazyColumn`/`LazyRow` with stable keys, inline form validation, `SnackbarHost` feedback, Loading / Empty / Error + Retry states on every data screen, 48 dp touch targets, and portrait/landscape support.

---

## Architecture

Qamqor follows **Clean Architecture** with **MVVM** and **Unidirectional Data Flow (UDF)**:

```text
┌─────────────────────────────────────────────────────────────────────────┐
│                          presentation/ (UI)                             │
│  Screens (*Screen.kt) ──events──► ViewModels (*ViewModel.kt)            │
│  ◄──StateFlow<UiState>──          (one StateFlow<UiState> per screen)   │
└──────────────────────────────────┬──────────────────────────────────────┘
                                   │ calls
                                   ▼
┌─────────────────────────────────────────────────────────────────────────┐
│                    domain/ (Pure Kotlin — zero Android)                 │
│  Use Cases (GetFeedUseCase, ToggleFavoriteUseCase, SavePostUseCase,     │
│             DeletePostUseCase, ToggleResolvedUseCase, GetPetFactsUseCase)│
│  Models (Post, UserProfile, PetFact, Enums)                             │
│  Repository Interfaces (PostRepository, CloudPostsRepository, ...)      │
└──────────────────────────────────▲──────────────────────────────────────┘
                                   │ implements
┌──────────────────────────────────┴──────────────────────────────────────┐
│                             data/                                       │
│  Repository Impls + Mappers (Entity/DTO <-> Domain Model)               │
│  ├── local/   Room DB (qamqor.db: posts, profile, pet_facts) + DAOs     │
│  ├── local/   DataStore (settings_prefs) + ProfilePhotoStore            │
│  └── remote/  Retrofit APIs (catfact.ninja, dogapi.dog) + Firestore/Auth│
└─────────────────────────────────────────────────────────────────────────┘
        ▲
        │ wires all dependencies
┌───────┴─────────────────────────────────────────────────────────────────┐
│                              di/ (Koin)                                 │
│  AppModule.kt · NetworkModule.kt · FirebaseModule.kt                    │
└─────────────────────────────────────────────────────────────────────────┘
```

### Package Tree

```text
com.example.qamqorapp/
├── MainActivity.kt                  # Single Activity hosting AppShell()
├── QamqorApp.kt                     # Application: startKoin, notification channel, demo seed
├── push/
│   └── PushService.kt               # FirebaseMessagingService (registered in AndroidManifest)
├── util/
│   ├── Names.kt
│   ├── Notifications.kt
│   └── RelativeTime.kt
├── di/
│   ├── AppModule.kt                 # Room, DataStore, Repositories, Use Cases, ViewModels
│   ├── NetworkModule.kt             # OkHttp, Json, Retrofit, CatFactsApi, DogFactsApi
│   └── FirebaseModule.kt            # Firebase Auth, Firestore, Analytics, Messaging
├── domain/                          # Pure Kotlin (no android.*, room, retrofit, firebase)
│   ├── model/
│   │   ├── Enums.kt                 # PostStatus, Species, District, ThemeMode
│   │   ├── PetFact.kt               # PetFact, PetFactsResult
│   │   ├── Post.kt                  # Main domain model
│   │   └── UserProfile.kt
│   ├── repository/
│   │   ├── AnalyticsTracker.kt
│   │   ├── AuthRepository.kt
│   │   ├── CloudPostsRepository.kt
│   │   ├── PetFactsRepository.kt
│   │   ├── PostRepository.kt
│   │   ├── PushTokenRepository.kt
│   │   └── SettingsRepository.kt
│   └── usecase/
│       ├── DeletePostUseCase.kt
│       ├── GetFeedUseCase.kt
│       ├── GetPetFactsUseCase.kt
│       ├── SavePostUseCase.kt
│       ├── ToggleFavoriteUseCase.kt
│       └── ToggleResolvedUseCase.kt
├── data/
│   ├── local/
│   │   ├── Converters.kt
│   │   ├── LocalPetFacts.kt
│   │   ├── PhotoDecoder.kt
│   │   ├── ProfilePhotoStore.kt
│   │   ├── QamqorDatabase.kt        # Room DB v4 (posts, profile, pet_facts)
│   │   ├── Seed.kt
│   │   ├── dao/
│   │   │   ├── PetFactDao.kt
│   │   │   ├── PostDao.kt
│   │   │   └── ProfileDao.kt
│   │   └── entity/
│   │       ├── PetFactEntity.kt
│   │       ├── PostEntity.kt
│   │       └── ProfileEntity.kt
│   ├── mapper/
│   │   ├── PetFactMapper.kt
│   │   ├── PostMapper.kt
│   │   └── ProfileMapper.kt
│   ├── remote/
│   │   ├── PetFactsApi.kt           # CatFactsApi, DogFactsApi
│   │   └── dto/
│   │       ├── CloudPostDto.kt
│   │       └── PetFactsDto.kt
│   └── repository/
│       ├── DataStoreSettingsRepository.kt
│       ├── FirebaseAnalyticsTracker.kt
│       ├── FirebaseAuthRepository.kt
│       ├── FirestorePostsRepository.kt
│       ├── FirestorePushTokenRepository.kt
│       ├── PetFactsRepositoryImpl.kt
│       └── RoomPostRepository.kt
└── presentation/
    ├── CloudError.kt
    ├── Localization.kt
    ├── components/                  # QamqorTopBar, PostCard, Filters, QamqorField, Empty/Error/Loading
    ├── dialogs/                     # ConfirmDialog, EditProfileDialog
    ├── navigation/                  # AppShell (Scaffold + NavHost + SnackbarHost), AppShellViewModel, BottomBar
    ├── theme/                       # Color, Dimens, Type, Theme, StatusBarIcons
    ├── setup/                       # SetupScreen, SetupViewModel, AuthError
    ├── feed/                        # FeedScreen, FeedViewModel, FeedPreviews
    ├── detail/                      # DetailScreen, DetailViewModel, CloudDetailViewModel
    ├── create/                      # CreateScreen (Create & Edit), CreateViewModel
    ├── favorites/                   # FavoritesScreen, FavoritesViewModel
    ├── facts/                       # PetFactsScreen, PetFactsViewModel
    └── profile/                     # ProfileScreen, ProfileViewModel
```

### Trace One Tap Through Every Layer

Tapping the star icon on a feed card:

1. `PostCard` (`presentation/components/PostCard.kt`) invokes `onToggleFavorite()`
2. `FeedScreen` (`presentation/feed/FeedScreen.kt`) passes `onFavouriteClick(post)` up to `FeedRoute`
3. `FeedViewModel.onFavouriteClick(post)` (`presentation/feed/FeedViewModel.kt`) launches in `viewModelScope` and calls `ToggleFavoriteUseCase(post)`
4. `ToggleFavoriteUseCase` (`domain/usecase/ToggleFavoriteUseCase.kt`) calls `PostRepository.toggleFavorite(post)`
5. `RoomPostRepository` (`data/repository/RoomPostRepository.kt`) runs `posts.setFavorite(post.id, !post.isFavorite)` on `Dispatchers.IO`
6. `PostDao.observeFeed(...)` (`data/local/dao/PostDao.kt`) re-emits `Flow<List<PostEntity>>`, mapped via `toDomain()` to `List<Post>`
7. `FeedViewModel` updates `_uiState` (`MutableStateFlow`), exposed as read-only `StateFlow<FeedUiState>`
8. `FeedRoute` collects with `collectAsStateWithLifecycle()` and `FeedScreen` recomposes with the updated star icon and shows a Snackbar.

---

## Setup & Build Instructions

### Prerequisites
- Android Studio (Ladybug / Meerkat or newer) with JDK 17+
- Android SDK (`minSdk 24`, `targetSdk 37`)

### 1. Firebase Setup
1. Create a Firebase project in the [Firebase Console](https://console.firebase.google.com/).
2. Register an Android app with package name `com.example.qamqorapp`.
3. Download `google-services.json` and place it in `app/google-services.json`.
4. Enable **Authentication → Email/Password** sign-in provider.
5. Enable **Cloud Firestore** and publish the owner-only security rules from [`firestore.rules`](firestore.rules) (stored under `users/{userId}` and `users/{userId}/posts/{postId}`).
6. *(Optional)* Enable **Cloud Messaging (FCM)** and **Analytics** in Firebase Console.

### 2. REST APIs
No API keys are required! The Facts screen uses two public HTTPS endpoints:
- `https://catfact.ninja/facts?limit=5`
- `https://dogapi.dog/api/v2/facts?limit=5`

### 3. Build, Test, Lint & Run
```bash
./gradlew assembleDebug      # Build debug APK (app/build/outputs/apk/debug/app-debug.apk)
./gradlew installDebug       # Install on a connected device or emulator
./gradlew testDebugUnitTest  # Run JVM unit tests (Feed, Setup, Profile, PetFacts cache, Koin graph)
./gradlew lintDebug          # Run Android Lint (0 errors)
```

---

## Libraries Used

| Category | Library |
|---|---|
| UI | Jetpack Compose (Material 3, Foundation, Icons), Activity Compose |
| Navigation | Navigation Compose (`androidx.navigation:navigation-compose`) |
| Lifecycle & State | Lifecycle ViewModel Compose, `collectAsStateWithLifecycle`, Kotlin Coroutines & Flow |
| DI | Koin (`io.insert-koin:koin-android`, `koin-androidx-compose`, `koin-test`) |
| Local Storage | Room (`room-runtime`, `room-ktx`, `room-compiler` via KSP), Preferences DataStore (`datastore-preferences`) |
| Networking | Retrofit 2, OkHttp Logging Interceptor, `kotlinx.serialization` JSON converter |
| Cloud / Backend | Firebase BoM (Auth, Cloud Firestore, Cloud Messaging, Analytics), `kotlinx-coroutines-play-services` |
| Testing | JUnit 4, `kotlinx-coroutines-test`, Koin Verify Test, Compose Preview Screenshot Testing |

---

## Grading Rubric & Skills Table

| ID | Requirement | Implementation File(s) |
|---|---|---|
| **AR-1** | Split into `presentation/`, `domain/`, `data/`, `di/` | `app/src/main/java/com/example/qamqorapp/{presentation,domain,data,di}/` |
| **AR-2** | Clean `domain/` (no `android.*`, Room, Retrofit, Firebase imports) | All files under `domain/model/`, `domain/repository/`, `domain/usecase/` |
| **AR-3** | Repository interfaces in `domain/`, implementations in `data/` | `domain/repository/PostRepository.kt` ↔ `data/repository/RoomPostRepository.kt` (and CloudPosts, PetFacts, Settings, Auth, PushToken) |
| **AR-4** | Use cases hold business logic and ViewModels call them | `domain/usecase/GetFeedUseCase.kt`, `ToggleFavoriteUseCase.kt`, `SavePostUseCase.kt`, `DeletePostUseCase.kt`, `ToggleResolvedUseCase.kt`, `GetPetFactsUseCase.kt` |
| **AR-5** | One ViewModel per screen exposing one read-only `StateFlow<UiState>` | `presentation/feed/FeedViewModel.kt`, `presentation/profile/ProfileViewModel.kt`, `presentation/create/CreateViewModel.kt`, `presentation/facts/PetFactsViewModel.kt`, `presentation/favorites/FavoritesViewModel.kt`, `presentation/detail/DetailViewModel.kt`, `presentation/setup/SetupViewModel.kt` |
| **AR-6** | Unidirectional Data Flow (no repo/DAO/API/Firebase calls in composables) | All `*Screen.kt` + `*Route` composables in `presentation/` |
| **AR-7** | All dependencies provided via Koin modules | `di/AppModule.kt`, `di/NetworkModule.kt`, `di/FirebaseModule.kt`, `QamqorApp.kt` |
| **AR-8** | DTOs & Room entities mapped to domain models | `data/mapper/PostMapper.kt`, `ProfileMapper.kt`, `PetFactMapper.kt` |
| **AR-9** | Single-Activity app hosting only NavHost | `MainActivity.kt`, `presentation/navigation/AppShell.kt` |
| **AR-10** | `FirebaseMessagingService` registered in Manifest | `push/PushService.kt`, `app/src/main/AndroidManifest.xml` |
| **FN-1** | Clean APK install & end-to-end main flow | `app/build/outputs/apk/debug/app-debug.apk` |
| **FN-2** | Full CRUD (Create, Read, Update/Edit, Delete) | `presentation/create/CreateScreen.kt`, `domain/usecase/SavePostUseCase.kt`, `DeletePostUseCase.kt`, `ToggleResolvedUseCase.kt`, `presentation/profile/ProfileScreen.kt`, `presentation/detail/DetailScreen.kt` |
| **FN-3** | 4+ screens with Navigation Compose & arguments | `presentation/navigation/AppShell.kt`, `BottomBar.kt` (`detail/{postId}`, `mypost/{postId}`, `edit/{postId}`) |
| **FN-4** | REST API with Retrofit + JSON parsing | `data/remote/PetFactsApi.kt`, `data/remote/dto/PetFactsDto.kt`, `di/NetworkModule.kt` |
| **FN-5** | Loading, Empty, Error + Retry on every data screen | `FeedScreen.kt`, `FavoritesScreen.kt`, `PetFactsScreen.kt`, `DetailScreen.kt`, `ProfileScreen.kt`, `Chrome.kt` |
| **FN-6** | Room database (entities, DAOs returning `Flow`) | `data/local/QamqorDatabase.kt`, `data/local/dao/PostDao.kt`, `ProfileDao.kt`, `PetFactDao.kt` |
| **FN-7** | DataStore persists user settings (theme & language) | `data/repository/DataStoreSettingsRepository.kt`, `domain/repository/SettingsRepository.kt` |
| **FN-8** | Caching: API data cached in Room & shown offline | `data/repository/PetFactsRepositoryImpl.kt`, `data/local/entity/PetFactEntity.kt`, `data/local/dao/PetFactDao.kt`, `presentation/facts/PetFactsScreen.kt` |
| **FN-9** | State survives rotation (`ViewModel` + `rememberSaveable`) | All ViewModels + `rememberSaveable` in `CreateScreen.kt`, `ProfileScreen.kt`, `DetailScreen.kt`, `Dialogs.kt` |
| **FN-10** | Coroutines in `viewModelScope` + `Dispatchers.IO`, no `GlobalScope`/`runBlocking` | All ViewModels and repositories in `data/repository/` |
| **FN-11** | Data-layer `Flow` → `StateFlow` (`stateIn`) with `catch` / `try-catch` | `DetailViewModel.kt`, `CloudDetailViewModel.kt`, `FavoritesViewModel.kt`, `ProfileViewModel.kt`, `DataStoreSettingsRepository.kt` |
| **FN-12** | Camera feature with runtime permission (Deny explanation + Allow) | `presentation/profile/ProfileScreen.kt`, `data/local/ProfilePhotoStore.kt`, `data/local/PhotoDecoder.kt` |
| **FN-13** | Firebase Auth (sign up, sign in, sign out, session kept) | `data/repository/FirebaseAuthRepository.kt`, `presentation/setup/SetupViewModel.kt`, `presentation/navigation/AppShellViewModel.kt` |
| **FN-14** | Firestore under `users/{uid}` with owner-only security rules | `data/repository/FirestorePostsRepository.kt`, `data/repository/FirestorePushTokenRepository.kt`, `firestore.rules` |
| **UI-1** | Jetpack Compose (`Column`, `Row`, `Box`, `Text`, `Button`, `Image`, `Modifier`) | All screens in `presentation/` |
| **UI-2** | `LazyColumn`/`LazyRow` with stable keys + `Scaffold` + `TopAppBar` | `Chrome.kt`, `FeedScreen.kt`, `FavoritesScreen.kt`, `PetFactsScreen.kt`, `ProfileScreen.kt`, `Filters.kt` |
| **UI-3** | Custom Material 3 theme + `MaterialTheme.typography` | `presentation/theme/Theme.kt`, `Color.kt`, `Type.kt` |
| **UI-4** | Consistent spacing, shared components, custom app name & paw icon | `presentation/theme/Dimens.kt`, `presentation/components/`, `res/drawable/ic_launcher_foreground.xml` |
| **UI-5** | Dark theme with no broken colors | `presentation/theme/Color.kt`, `Theme.kt` |
| **UI-6** | Portrait & landscape support without cut-off | Scrollable containers in `SetupScreen.kt`, `DetailScreen.kt`, `CreateScreen.kt`, `ProfileScreen.kt`, `Chrome.kt` |
| **UI-7** | Accessibility (`contentDescription`, 48 dp touch targets, contrast) | `Chrome.kt`, `PostCard.kt`, `ProfileScreen.kt`, `FeedScreen.kt`, `Color.kt` |
| **UI-8** | Form validation, keyboard types, Snackbars, empty states with icon + text | `QamqorField.kt`, `CreateScreen.kt`, `SetupScreen.kt`, `Dialogs.kt`, `AppShell.kt`, `Chrome.kt` |
| **UI-9** | Meaningful animations (`AnimatedVisibility`, `animateContentSize`, screen transitions) | `AppShell.kt`, `QamqorField.kt`, `FeedScreen.kt`, `PetFactsScreen.kt`, `PostCard.kt`, `ProfileScreen.kt` |
| **UI-10** | Hoisted Compose state & local `rememberSaveable` only for UI state | All `*Route` / `*Screen` pairs in `presentation/` |
| **CQ-1** | Idiomatic Kotlin (`data class`, `sealed interface`, `val`, collection operators) | Across `domain/`, `data/`, `presentation/` |
| **CQ-2** | Null safety (zero `!!` in `app/src/main`) | Verified across codebase |
| **CQ-3** | Clear naming, single responsibility, clean structure | All packages and classes |
| **CQ-4** | Zero lint errors (`./gradlew lintDebug`), all text in `strings.xml` | `res/values/strings.xml`, `res/values-ru/strings.xml` |
| **DD-1..7** | Git history, README, diagram, screenshots, APK, skills table | `README.md`, `screenshots/`, `git log` |
