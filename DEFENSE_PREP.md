# Qamqor — Final Project Audit & Defense Preparation Guide

> **Course:** Android Development, Fall 2026 (KBTU, SITE)  
> **Project:** Qamqor (`com.example.qamqorapp`) — Lost, Found & Rehoming Pets in Almaty  
> **Grading:** 40 points total — **Part A: Project (30 pts)** + **Part B: Live Questions (10 pts)**

---

## 0. Executive Readiness Scorecard

| Section                             | Max Pts | Current Status              | Notes                                                                                                                                                                     |
| ----------------------------------- | ------: | --------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **1. Architecture (AR-1..AR-10)**   |       8 | **Ready (10/10)**           | All 4 layers, pure `domain/`, 7 repo pairs, 6 use cases, Koin DI + `KoinModulesTest`, `PushService` in manifest.                                                          |
| **2. Functionality (FN-1..FN-14)**  |      11 | **Ready (13/14) · 1 check** | All code implemented. Before defense: verify `firestore.rules` is deployed in Firebase Console + test clean APK install on fresh emulator.                                |
| **3. UI/UX (UI-1..UI-10)**          |       7 | **Ready (10/10)**           | Custom M3 terracotta/cream theme, Light & Dark mode, Zilla Slab + Inter fonts, `Scaffold` + `TopAppBar`, `LazyColumn`/`LazyRow` keys, animations, accessibility.          |
| **4. Code Quality (CQ-1..CQ-4)**    |       2 | **Ready (4/4)**             | 0 `!!`, 0 `GlobalScope`/`runBlocking`, 0 lint errors (`lint-results-debug.txt`), 25/25 unit tests passing, EN + RU `strings.xml`.                                         |
| **5. Docs & Delivery (DD-1..DD-7)** |       2 | **Action Needed (4/7)**     | **Fix before submission:** clean git working tree (commit deletion of stray files), add 2-min demo video link to `README.md`, upload `app-debug.apk` to a GitHub Release. |
| **Part B: Live Questions**          |      10 | **Study Sections 4–6**      | Covers tap-to-layer trace, Lectures 1–13 mapped to your exact code, and tough code-review questions.                                                                      |

### 4 Urgent Pre-Submission Checklist Items (Do These First!)

1. **Clean up your Git repo (`DD-1`):**
   - Your `git status` currently shows 4 unrelated files previously committed inside `app/` (including `.torrent`, `.pdf`, `.docx`) that are deleted locally **but not yet committed as deleted**, plus Word temp lock files (`~$c-qamqor.docx`, `~$mqor_Final_Documentation.docx`) and `M SIS6_KOIN.md`.
   - Close Microsoft Word, delete any `~$*.docx` temp files, and make a clean commit removing those stray files:
     ```bash
     git add -u app/
     git commit -m "chore: remove unrelated files from app directory"
     ```
   - *(Optional)* Add `~$*.docx` to `.gitignore` and decide whether to commit or remove `DEFENSE_PREP.md` before final push.
2. **Record a 2-minute demo video & paste the link in `README.md` (`DD-5`):**
   - `README.md` line 11 still has the placeholder `_[Add your YouTube / Google Drive demo link here before submission]_`.
   - Use the timed script in **Section 2** below to record a crisp 2-minute screen recording, upload it (YouTube Unlisted or Google Drive with "Anyone with link can view"), and update `README.md`.
3. **Create a GitHub Release with `app-debug.apk` (`DD-6` & `FN-1`):**
   - Rebuild fresh: `./gradlew assembleDebug` → `app/build/outputs/apk/debug/app-debug.apk`.
   - Test installing that exact APK on a **wiped / clean emulator** (`adb install app/build/outputs/apk/debug/app-debug.apk`) and run through sign-up/sign-in → CRUD → Facts → Camera → Theme.
   - Upload `app-debug.apk` to GitHub → **Releases → Draft a new release** (e.g., tag `v1.0-final`).
4. **Verify Firebase Console (`FN-13`, `FN-14`):**
   - Confirm **Email/Password** provider is enabled in Firebase Authentication.
   - Confirm the exact rules from `firestore.rules` are **published** in Firebase Console → Firestore → Rules, and test two cases in **Rules Playground** before defense:
     - Authenticated as `uid = "alice"`, read/write `/users/alice/posts/p1` → **Allow**.
     - Authenticated as `uid = "bob"`, read/write `/users/alice/posts/p1` → **Deny**.
     - Unauthenticated, read `/users/alice/posts/p1` → **Deny**.

---

## 1. Step-by-Step Requirements Playbook

For every requirement below, you have: **Status**, **Exact File(s) to Open**, and **What to Say / Do** when the professor asks to verify it.

---

### Section 1 · Architecture (8 points)

#### `AR-1` (Must) — Code split into `presentation/`, `domain/`, `data/`, `di/`
- **Status:** PASS
- **Open:** Project tree under `app/src/main/java/com/example/qamqorapp/`
- **What to say:**
  > "The project follows Clean Architecture with four top-level feature packages: `presentation/` for Compose UI and ViewModels, `domain/` for pure Kotlin models, repository interfaces, and use cases, `data/` for Room, DataStore, Retrofit, Firestore, mappers, and repository implementations, and `di/` for Koin modules."

#### `AR-2` (Must) — Dependency rule: pure `domain/`
- **Status:** PASS (verified 0 forbidden imports across all files in `domain/`)
- **Open:** Search `android.`, `androidx.`, `retrofit2.`, `com.google.firebase.` scoped to `app/src/main/java/com/example/qamqorapp/domain/` — returns 0 matches.
- **What to say:**
  > "`domain/` depends only on the Kotlin standard library and `kotlinx.coroutines.flow.Flow`. It has zero Android, Room, Retrofit, Firebase, or Koin imports, so business rules are framework-independent and unit-testable on the JVM."

#### `AR-3` (Must) — Repository interfaces in `domain/`, implementations in `data/`
- **Status:** PASS (7 interface/implementation pairs)
- **Open one pair side by side:**
  - `domain/repository/PostRepository.kt` ↔ `data/repository/RoomPostRepository.kt`
  - *(or)* `domain/repository/PetFactsRepository.kt` ↔ `data/repository/PetFactsRepositoryImpl.kt`
  - *(or)* `domain/repository/CloudPostsRepository.kt` ↔ `data/repository/FirestorePostsRepository.kt`
- **All 7 pairs:**
  1. `PostRepository` → `RoomPostRepository`
  2. `CloudPostsRepository` → `FirestorePostsRepository`
  3. `PetFactsRepository` → `PetFactsRepositoryImpl`
  4. `SettingsRepository` → `DataStoreSettingsRepository`
  5. `AuthRepository` → `FirebaseAuthRepository`
  6. `PushTokenRepository` → `FirestorePushTokenRepository`
  7. `AnalyticsTracker` → `FirebaseAnalyticsTracker`
- **What to say:**
  > "This is Dependency Inversion (the D in SOLID): the domain layer defines contracts like `PostRepository` and `CloudPostsRepository`, and the data layer implements them. ViewModels and use cases only know the interfaces, which also lets us swap in fakes in unit tests."

#### `AR-4` (Should) — Use cases hold business logic and ViewModels call them
- **Status:** PASS (6 use cases in `domain/usecase/`)
- **Open:** `domain/usecase/SavePostUseCase.kt` and `presentation/create/CreateViewModel.kt` (lines 149–166)
- **All 6 use cases:**
  - `SavePostUseCase` — trims inputs, fills author from local profile, decides create vs update, syncs Firestore + Room, logs Firebase Analytics.
  - `DeletePostUseCase` — deletes from Firestore (if `cloudId` exists) + local Room + logs analytics.
  - `ToggleResolvedUseCase` — flips `isResolved` in Firestore + Room + logs analytics when solved.
  - `GetFeedUseCase` — trims query and delegates filtered feed stream.
  - `ToggleFavoriteUseCase` — toggles favorite state in `PostRepository`.
  - `GetPetFactsUseCase` — loads pet facts for active language.
- **What to say:**
  > "`SavePostUseCase` is a great example of non-trivial business logic: it trims all fields, resolves the author name from the local profile if blank, branches between creating a new post or updating an existing one, keeps Firestore and Room in sync, and logs an analytics event."

#### `AR-5` (Must) — One ViewModel per screen exposing one read-only `StateFlow<UiState>`
- **Status:** PASS (9 ViewModels, each exposing exactly one `val uiState: StateFlow<...>`)
- **Open:** `presentation/feed/FeedViewModel.kt` (lines 61–62) or `presentation/facts/PetFactsViewModel.kt` (lines 30–31) or `presentation/profile/ProfileViewModel.kt` (lines 91–113)
- **What to say:**
  > "Every screen has its own ViewModel exposing a single immutable `val uiState: StateFlow<UiState>`. Backing `MutableStateFlow` properties (`_uiState`, `retryTrigger`, etc.) are always `private` so the UI can only observe state and never mutate it directly."

#### `AR-6` (Must) — Unidirectional Data Flow (UDF)
- **Status:** PASS
- **Open two screens:** `presentation/feed/FeedScreen.kt` (lines 49–91) and `presentation/facts/PetFactsScreen.kt` (lines 48–65)
- **What to say:**
  > "Every screen uses a Route/Screen split: `FeedRoute` obtains `FeedViewModel` via `koinViewModel()`, collects `uiState` with `collectAsStateWithLifecycle()`, and passes plain data down and event lambdas up to the stateless `FeedScreen`. No composable ever touches a repository, DAO, Retrofit API, or `Firebase.*`."

#### `AR-7` (Must) — All dependencies from Koin modules, zero manual construction in UI
- **Status:** PASS (verified by `KoinModulesTest.verifyKoinGraph()`)
- **Open:** `di/AppModule.kt`, `di/NetworkModule.kt`, `di/FirebaseModule.kt`, `QamqorApp.kt` (lines 24–33), and `app/src/test/.../KoinModulesTest.kt`
- **What to say:**
  > "Dependencies are wired across three Koin modules started in `QamqorApp.onCreate()`: `firebaseModule` (Auth, Firestore, Analytics, Messaging), `networkModule` (Json, OkHttp with logging interceptor, two named Retrofit instances using `named("cat")` and `named("dog")`, and APIs), and `appModule` (Room DB, DAOs, DataStore, repositories as `single`, use cases as `factory`, and ViewModels with `viewModel {}`). We even run `verify()` in `KoinModulesTest` to catch missing bindings at test time."

#### `AR-8` (Should) — DTOs and Room entities mapped to domain models
- **Status:** PASS (0 Entity/DTO imports in `presentation/`)
- **Open:** `data/mapper/PostMapper.kt`, `data/mapper/PetFactMapper.kt`, `data/mapper/ProfileMapper.kt`
- **What to say:**
  > "Room entities (`PostEntity`, `ProfileEntity`, `PetFactEntity`) and remote DTOs (`CloudPostDto`, `CatFactDto`, `DogFactDto`) stay strictly inside `data/`. Extension mappers (`toDomain()`, `toEntity()`, `toCloudDto()`) translate them at the repository boundary so the UI only ever renders pure `Post`, `UserProfile`, and `PetFact` models."

#### `AR-9` (Must) — Single-Activity app hosting only `NavHost`
- **Status:** PASS
- **Open:** `MainActivity.kt` (lines 12–60)
- **What to say:**
  > "Qamqor is a Single-Activity app. `MainActivity` enables edge-to-edge system bars, logs the six Android Activity lifecycle callbacks (`onCreate` through `onDestroy`) for lifecycle verification, and calls `setContent { AppShell() }`, which hosts our `Scaffold` and `NavHost`. There is zero business logic in `MainActivity`."

#### `AR-10` (Should) — A Service registered in the Manifest
- **Status:** PASS
- **Open:** `app/src/main/AndroidManifest.xml` (lines 35–41) and `push/PushService.kt`
- **What to say:**
  > "`PushService` extends `FirebaseMessagingService` and is registered in `AndroidManifest.xml` with `android:exported="false"` and the `com.google.firebase.MESSAGING_EVENT` intent filter. It receives FCM token refreshes (saving them to Firestore via injected `PushTokenRepository`) and incoming push messages (displaying a notification via `util/Notifications.kt`)."

---

### Section 2 · Functionality (11 points)

#### `FN-1` (Must) — Clean APK install & end-to-end main flow with no crash
- **Status:** ACTION CHECK BEFORE DEFENSE (APK exists at `app/build/outputs/apk/debug/app-debug.apk`, 25.6 MB — test fresh install on wiped emulator)
- **How to demo:** Install APK on clean emulator → sign up/sign in → browse Feed → open Detail → create/edit/solve/delete post → open Facts (online + airplane mode) → take profile photo → switch theme & kill/reopen app.

#### `FN-2` (Must) — Full CRUD on main data (Room + Firestore)
- **Status:** PASS
- **Where in code:**
  - **Create:** `CreateScreen.kt` → `CreateViewModel.submit()` → `SavePostUseCase` → `FirestorePostsRepository.add()` + `RoomPostRepository.saveLocalPost()`
  - **Read:** `FeedScreen` (`PostDao.observeFeed`), `DetailScreen` (`PostDao.observePost` / `FirestorePostsRepository.post`), `FavoritesScreen` (`PostDao.observeFavorites`), `ProfileScreen` (`FirestorePostsRepository.myPosts`)
  - **Update:** Edit post via `Routes.EDIT` (`CreateScreen` preloaded via `CreateViewModel.loadExistingPost`), Mark Solved/Active (`ToggleResolvedUseCase`), Toggle Favorite (`ToggleFavoriteUseCase`), Edit Profile (`EditProfileDialog`)
  - **Delete:** `DeletePostUseCase` triggered via `ConfirmDialog` on `ProfileScreen` (`MyPostRow`) or `DetailScreen` (top bar trash icon)
- **How to demo:** Tap `+` FAB → create a post → open Profile → see it live under **My Posts** → tap **Edit** icon → change name & save → tap **Check** icon (mark Solved) → tap **Trash** icon → confirm Delete.

#### `FN-3` (Must) — At least 4 screens with Navigation Compose + route argument
- **Status:** PASS (7 screens / 9 routes, 3 routes pass arguments)
- **Open:** `presentation/navigation/AppShell.kt` (lines 152–251) and `presentation/navigation/BottomBar.kt` (lines 42–56)
- **Routes:** `setup`, `feed`, `favorites`, `facts`, `profile`, `create`, plus 3 parameterized routes:
  - `detail/{postId}` (`NavType.LongType`) → read via `SavedStateHandle` in `DetailViewModel.kt:42`
  - `mypost/{postId}` (`NavType.StringType`) → read via `SavedStateHandle` in `CloudDetailViewModel.kt:33`
  - `edit/{postId}` (`NavType.StringType`) → read via `SavedStateHandle` in `CreateViewModel.kt:54`
- **What to say:**
  > "We have 7 distinct screens across 9 routes. Bottom navigation preserves tab state with `saveState = true`, `launchSingleTop = true`, and `restoreState = true`. Three routes pass typed `postId` arguments that ViewModels extract directly from `SavedStateHandle`."

#### `FN-4` (Must) — At least one REST API call through Retrofit with JSON parsing
- **Status:** PASS (2 public REST APIs + Retrofit 2 + `kotlinx.serialization`)
- **Open:** `data/remote/PetFactsApi.kt`, `data/remote/dto/PetFactsDto.kt`, `di/NetworkModule.kt`
- **Endpoints:**
  - `GET https://catfact.ninja/facts?limit=5` → `CatFactsResponse`
  - `GET https://dogapi.dog/api/v2/facts?limit=5` → `DogFactsResponse`
- **Important Demo Tip:** Make sure the app language is set to **English (`EN`)** when demonstrating Retrofit, because in Russian (`RU`) `PetFactsRepositoryImpl` loads bundled `LocalPetFacts.russian` instead of calling the English-only APIs.

#### `FN-5` (Must) — Every data screen has Loading, Empty, and Error + Retry states
- **Status:** PASS
- **Open:** `presentation/components/Chrome.kt` (`LoadingState`, `EmptyState`, `ErrorState`) + `FeedScreen.kt` (168–207), `FavoritesScreen.kt` (83–116), `PetFactsScreen.kt` (124–156), `DetailScreen.kt` (257–277), `ProfileScreen.kt` (442–497)
- **How to demo Error + Retry live:**
  1. **On Pet Facts (real network error):** On a fresh install (empty cache) in English, enable Airplane mode → open **Facts** → shows Error state + Retry → disable Airplane mode → tap **Retry** → loads facts!
  2. **On Feed & Favorites (built-in debug toggle):** Go to **Profile → Settings → Simulate network error → On** → switch to **Feed** or **Favorites** → shows Error state + **Retry** button → turn Simulate error **Off** → tap **Retry** → data loads!
  3. **Empty state:** Search `"zzzzz"` on Feed (shows EmptyState with Clear filters button), or remove all Favorites.

#### `FN-6` (Must) — Room stores local data (entity, DAO, database), DAO returns `Flow`
- **Status:** PASS
- **Open:** `data/local/QamqorDatabase.kt`, `data/local/entity/PostEntity.kt`, `data/local/dao/PostDao.kt`, `data/local/dao/PetFactDao.kt`
- **What to say:**
  > "`QamqorDatabase` (version 3, with explicit `MIGRATION_1_2` and `MIGRATION_2_3`) stores three entities: `PostEntity`, `ProfileEntity`, and `PetFactEntity`. `PostDao` exposes reactive `Flow<List<PostEntity>>`, `Flow<PostEntity?>`, and `Flow<Int>` queries, so any insert/update/delete immediately updates the UI without manual reloads. Favorite toggles and local posts survive killing and reopening the app."

#### `FN-7` (Must) — DataStore saves at least one user setting
- **Status:** PASS (saves Theme, Language, and camera-asked flag)
- **Open:** `data/repository/DataStoreSettingsRepository.kt`
- **How to demo:** Profile → switch Appearance to **Dark** (or Language to **RU**) → swipe-kill app from Recents → reopen → theme and language persist immediately!

#### `FN-8` (Should) — Caching: API data cached in Room and shown offline
- **Status:** PASS (also covered by unit test `PetFactsRepositoryImplTest`)
- **Open:** `data/repository/PetFactsRepositoryImpl.kt` (lines 40–60) and `presentation/facts/PetFactsScreen.kt` (lines 94–117)
- **How to demo (in English!):**
  1. While online, open **Facts** tab → loads 5 cat + 5 dog facts from Retrofit and writes them into Room (`pet_facts` table via `@Transaction replaceForLanguage`).
  2. Turn ON **Airplane mode**.
  3. Tap the Refresh icon (or kill & reopen the app and go to Facts).
  4. The facts still appear from Room cache, plus an animated amber banner: **"Offline mode · showing cached facts"** with a **Retry** button!

#### `FN-9` (Must) — State survives rotation and lifecycle
- **Status:** PASS
- **Open:** `CreateViewModel.kt`, `CreateScreen.kt` (line 346 `rememberSaveable`), `ProfileScreen.kt` (lines 109–112, 276–278), `DetailScreen.kt` (line 135), `Dialogs.kt` (lines 106–108)
- **How to demo:** Open **Create Post** (`+`), type a pet name & phone number, rotate the emulator to landscape → all typed values remain intact because form state lives in `CreateViewModel` (`StateFlow<CreateUiState>`), and open dialogs/dropdowns use `rememberSaveable`.

#### `FN-10` (Must) — Coroutines in `viewModelScope`, right dispatcher for I/O, no `GlobalScope`/`runBlocking`
- **Status:** PASS (verified 0 `GlobalScope` and 0 `runBlocking` in `app/src/main`)
- **Open:** `FeedViewModel.kt`, `RoomPostRepository.kt` (`withContext(Dispatchers.IO)` / `.flowOn(Dispatchers.IO)`), `PetFactsRepositoryImpl.kt` (lines 28, 51–52), `ProfileViewModel.kt` (injectable `ioDispatcher: CoroutineDispatcher = Dispatchers.IO`)
- **What to say:**
  > "All UI coroutines are scoped to `viewModelScope` so they cancel automatically when the ViewModel clears. Blocking disk/Room/network work switches to `Dispatchers.IO`, and every `catch` rethrows `CancellationException` so structured concurrency is never broken. Neither `GlobalScope` nor `runBlocking` is used anywhere."

#### `FN-11` (Must) — Data-layer `Flow` becomes `StateFlow` (`stateIn`), errors caught
- **Status:** PASS
- **Open:** `FavoritesViewModel.kt` (lines 37–47) or `ProfileViewModel.kt` (lines 72–113) or `DetailViewModel.kt` (lines 53–79)
- **What to say:**
  > "Cold repository Flows are transformed with `flatMapLatest`, `combine`, `map`, `onStart`, and `.catch { ... }`, then converted to hot `StateFlow` via `.stateIn(scope = viewModelScope, started = SharingStarted.WhileSubscribed(5_000), initialValue = ...)`. The 5-second timeout keeps upstream flows alive across short configuration changes like rotation, while stopping Firestore listeners when the app goes to background."

#### `FN-12` (Must) — Device feature with runtime permission (Deny explanation + Allow works)
- **Status:** PASS (Camera with `CAMERA` permission + bonus `POST_NOTIFICATIONS` on Android 13+)
- **Open:** `presentation/profile/ProfileScreen.kt` (lines 109–255), `data/local/ProfilePhotoStore.kt`, `data/local/PhotoDecoder.kt`, `AndroidManifest.xml` (lines 5–10, 51–59), `res/xml/file_paths.xml`
- **How to demo:**
  1. In Profile, tap **Take photo** (or the avatar).
  2. When Android asks for Camera permission, tap **Deny** → our custom explanation `AlertDialog` appears (`photo_rationale_title` / `photo_rationale_body`).
  3. Tap **Allow** on the rationale dialog → system prompt appears again → tap **While using the app** → Android Camera opens → snap photo → avatar updates immediately and persists on disk via `FileProvider` + atomic file commit in `ProfilePhotoStore`!
  4. *(If denied twice permanently)*: a second dialog explains and offers **Open Settings** (`Settings.ACTION_APPLICATION_DETAILS_SETTINGS`).

#### `FN-13` (Must) — Firebase Auth: sign up, sign in, sign out, session kept after restart
- **Status:** PASS
- **Open:** `data/repository/FirebaseAuthRepository.kt`, `presentation/setup/SetupViewModel.kt`, `presentation/navigation/AppShellViewModel.kt` (lines 52–59, 78–85)
- **How to demo:**
  1. Sign up with a new email + 6+ char password (or sign in with existing account).
  2. Swipe-kill the app from Recents and reopen → `AppShellViewModel` checks `auth.isLoggedIn` (`FirebaseAuth.currentUser != null`) and routes straight to `Routes.FEED` (session preserved).
  3. Go to **Profile → Sign out** → clears FCM token, signs out of Firebase Auth, deletes local profile/avatar, and navigates back to `Routes.SETUP` with back stack cleared (`popUpTo(0) { inclusive = true }`).

#### `FN-14` (Must) — Firestore under `users/{uid}` with owner-only security rules (no test mode)
- **Status:** PASS in code (verify rules are published in Firebase Console!)
- **Open:** `data/repository/FirestorePostsRepository.kt` (lines 23–26), `data/repository/FirestorePushTokenRepository.kt` (lines 56–61), `firestore.rules`
- **What to say:**
  > "User data is isolated under `users/{userId}` (for the device `fcmToken`) and `users/{userId}/posts/{postId}` (for user announcements). In `firestore.rules`, every operation checks `isOwner(userId)` (`request.auth != null && request.auth.uid == userId`), validates allowed/required fields, enum values, string lengths, and server timestamps, and ends with an explicit default deny (`match /{document=**} { allow read, write: if false; }`)."

---

### Section 3 · UI/UX (7 points)

| ID | Priority | Status | Exact Files to Show & What to Say |
|---|---|---|---|
| **UI-1** | Must | PASS | All screens in `presentation/` are 100% Jetpack Compose (`Column`, `Row`, `Box`, `Text`, `Button`, `Image`, `Modifier`). No XML Activity/Fragment layouts. |
| **UI-2** | Must | PASS | `LazyColumn` with stable `key`s (`key = { it.id }` in `FeedScreen.kt:199`, `FavoritesScreen.kt:108`, `PetFactsScreen.kt:140`; `key = { it.cloudId ?: it.id.toString() }` in `ProfileScreen.kt:484`), `LazyRow` with stable `key`s in `Filters.kt:125-163`, and `Scaffold` + `TopAppBar` via `QamqorTopBar` (`Chrome.kt:47`). |
| **UI-3** | Must | PASS | `presentation/theme/Theme.kt`, `Color.kt`, `Type.kt` — custom terracotta (`#AE4E2A`), amber (`#D99A3B`), warm cream (`#F7EFDF`) palette with custom **Zilla Slab** headings and **Inter** body fonts (`MaterialTheme.typography` used everywhere, no default M3 purple). |
| **UI-4** | Should | PASS | `Dimens.kt` centralizes spacing & component sizes (`ContentPadding = 16`, `CardSpacing = 12`, `TouchTarget = 48`). Shared components (`QamqorTopBar`, `PostCard`, `QamqorField`, `SelectableChip`, `EmptyState`, `ErrorState`, `LoadingState`). Custom app name `"Qamqor"` and paw adaptive icon (`res/drawable/ic_launcher_foreground.xml`). |
| **UI-5** | Should | PASS | Full Dark color scheme (`BgDark = #1C140D`, `PanelDark = #251B12`, `InkDark = #F3E9DA`) with adaptive status tag contrast (`LostInkDark`, `FoundInkDark`, `AdoptInkDark`). Switchable via System theme OR Profile → Appearance. |
| **UI-6** | Should | PASS | `LazyColumn` and `verticalScroll(rememberScrollState())` on `SetupScreen`, `CreateScreen`, `DetailScreen`, `ProfileScreen`, `EmptyState`, `ErrorState`, plus `imePadding()` & `navigationBarsPadding()` so landscape never cuts off content. |
| **UI-7** | Should | PASS | `contentDescription` on all action icons (`cd_create_post`, `cd_clear_search`, `cd_bookmark`, `cd_remove_bookmark`, `detail_back`, `edit_post`, `profile_delete`, `photo_avatar_description`), `Dimens.TouchTarget = 48.dp` on all `IconButton`s/buttons, and `contentDescription = null` on decorative icons. |
| **UI-8** | Should | PASS | Inline error messages under fields (`QamqorField.kt:145-152`), proper `KeyboardType` (`Email`, `Password`, `Phone`), `SnackbarHost` in `AppShell.kt:131`, and `EmptyState` with 64dp circular icon + title + body (`Chrome.kt:128-193`). |
| **UI-9** | Nice | PASS | `AnimatedVisibility` (field validation errors, auth/publish errors, search clear button, offline facts banner), `animateContentSize()` (`PostCard`, `PetFactCard`, `MyPostRow`), and `fadeIn`/`fadeOut` `NavHost` screen transitions (`AppShell.kt:155-158`). |
| **UI-10** | Must | PASS | Strict state hoisting (`*Route` ↔ stateless `*Screen`). `remember` / `rememberSaveable` only used for local UI state (dialog visibility, dropdown expanded, camera rationale state) — never for business data. |

---

### Section 4 · Code Quality (2 points)

| ID | Priority | Status | Evidence & How to Verify |
|---|---|---|---|
| **CQ-1** | Must | PASS | Idiomatic Kotlin throughout: `data class` models/UiStates, `sealed interface` (`PetFactsUiState`, `MyPostsUiState`, `FeedResult`), collection operators (`map`, `filter`, `count`, `firstOrNull`, `sortedByDescending`), immutable `val` by default, expression-body functions, `when` exhaustiveness. |
| **CQ-2** | Must | PASS | **0 occurrences of `!!`** in `app/src/main/` (search `!!` in Android Studio to prove live). Safe calls (`?.`), Elvis (`?:`), `.orEmpty()`, and `.let {}` used everywhere. |
| **CQ-3** | Should | PASS | Clear intention-revealing names (`FeedViewModel`, `SavePostUseCase`, `RoomPostRepository`, `PetFactsRepositoryImpl`), Single Responsibility Principle (Route vs Screen vs ViewModel vs UseCase vs Repository vs Mapper), zero duplicated UI blocks. |
| **CQ-4** | Should | PASS | `app/build/reports/lint-results-debug.txt` confirms **0 errors** (20 non-blocking warnings: 19 dependency update notices + 1 `ExifInterface` suggestion in `PhotoDecoder.kt`). Zero commented-out dead code. All user-facing text externalized in `res/values/strings.xml` and `res/values-ru/strings.xml`. **Bonus:** 25/25 JVM unit tests passing! |

---

### Section 5 · Documentation & Delivery (2 points)

| ID | Priority | Status | Check / Action |
|---|---|---|---|
| **DD-1** | Must | **FIX** | Good milestone commit history (SIS 3 → SIS 4 → SIS 6 → SIS 7 → Final), **but commit the deletion of the 4 stray files in `app/` and delete `~$*.docx` temp files before submission!** |
| **DD-2** | Must | PASS | `README.md` covers app idea, features, Firebase + REST API setup, build commands, and libraries table. |
| **DD-3** | Must | PASS | `README.md` lines 52–167 include the ASCII layer diagram, full package tree, and tap-to-layer trace. |
| **DD-4** | Should | PASS | 7 screenshots in `screenshots/` embedded in `README.md` (3 in dark mode: `03-feed-dark.png`, `06-facts-dark.png`, `07-profile-dark.png`). |
| **DD-5** | Should | **FIX** | Record a 2-minute demo video and replace placeholder in `README.md` line 11. |
| **DD-6** | Must | **FIX** | Upload freshly built `app-debug.apk` to a **GitHub Release** and verify clean emulator install. |
| **DD-7** | Should | PASS | Complete skills table mapping every rubric ID (`AR-1`..`DD-7`) to exact files is in `README.md` lines 228–270. |

---

## 2. Timed 2-Minute Live Demo Script (For Defense & Video)

> **Before starting:** Make sure language is **English (`EN`)**, Simulator has camera configured, and Firebase Console is open in a browser tab (Auth + Firestore + Rules Playground).

1. **0:00–0:20 · Auth & Session (`FN-1`, `FN-13`):**
   - Launch freshly installed app → lands on **Sign In (`SetupScreen`)**.
   - Show validation (tap Sign In empty → inline errors appear).
   - Register or sign in with test account → enters **Feed**.
2. **0:20–0:40 · Feed, Search, Filters, Navigation Argument (`FN-3`, `UI-2`):**
   - Tap status segment (`Lost`), tap chip (`Dogs`), type a search query (explain 300ms debounce).
   - Tap a post card → opens **Detail** (`detail/{postId}`) → tap **Bookmark** (Snackbar feedback) → go back and open **Favorites** tab.
3. **0:40–1:05 · Full CRUD + Rotation (`FN-2`, `FN-9`, `UI-6`, `FN-14`):**
   - Tap `+` FAB → open **Create Post** → fill pet name & phone → **rotate emulator to landscape** (state survives!) → rotate back → pick District → tap **Publish**.
   - Open **Profile** → see new post live under **My Posts** (Firestore `users/{uid}/posts`).
   - Tap **Edit** → update name → Save; tap **Check** → mark Solved; tap **Delete** → confirm dialog.
   - *(In live defense)* Quickly show the Firestore document under `users/{uid}/posts` in Firebase Console.
4. **1:05–1:30 · REST API + Offline Room Cache + Error/Retry (`FN-4`, `FN-5`, `FN-8`):**
   - Open **Facts** tab (while online & in EN) → Retrofit fetches Cat & Dog facts and caches in Room.
   - Turn ON **Airplane mode** → tap Refresh → cached facts still render with **"Offline mode · showing cached facts"** banner + Retry!
   - *(Optional for Error+Retry)* Toggle Profile → **Simulate network error: On** → open Feed → shows Error + Retry → turn Off → tap Retry.
   - Turn OFF Airplane mode.
5. **1:30–1:50 · Camera Runtime Permission (`FN-12`):**
   - In **Profile**, tap **Take photo** → tap **Deny** on system prompt → rationale dialog appears explaining why camera is needed → tap **Allow** → grant permission → capture photo → avatar updates!
6. **1:50–2:00 · DataStore Settings & Persistence (`FN-6`, `FN-7`, `FN-13`, `UI-5`):**
   - Switch Appearance to **Dark** (and/or Language to **RU**).
   - Kill app from Recents → reopen → opens straight into **Feed** (Auth session kept), **Dark theme** kept (DataStore), and **favorites/posts** kept (Room).

---

## 3. Trace One Tap Through Every Layer (Memorize This!)

Instructors almost ALWAYS ask: *"Pick one button tap and trace it from the UI all the way to the database/network and back to the screen."* Memorize **both** of these:

### Trace A — Tapping the Star (Favorite) on a Feed Card (Room Flow)
1. **UI Component:** `PostCard` (`presentation/components/PostCard.kt:162`) → `BookmarkButton` invokes `onToggleFavorite()`.
2. **Stateless Screen:** `FeedScreen` (`presentation/feed/FeedScreen.kt:203`) emits `onFavouriteClick(post)` upward (UDF).
3. **Route:** `FeedRoute` (`presentation/feed/FeedScreen.kt:67`) calls `viewModel.onFavouriteClick(post)` and triggers a Snackbar via `onShowMessage(...)`.
4. **ViewModel:** `FeedViewModel.onFavouriteClick(post)` (`presentation/feed/FeedViewModel.kt:127`) launches a coroutine in `viewModelScope` and calls `toggleFavorite(post)`.
5. **Domain Use Case:** `ToggleFavoriteUseCase.invoke(post)` (`domain/usecase/ToggleFavoriteUseCase.kt:9`) calls `repository.toggleFavorite(post)` (interface in `domain/repository/PostRepository.kt`).
6. **Data Repository:** `RoomPostRepository.toggleFavorite(post)` (`data/repository/RoomPostRepository.kt:87`) switches to `Dispatchers.IO` (`withContext(Dispatchers.IO)`) and runs `posts.setFavorite(post.id, !post.isFavorite)`.
7. **Room DAO & DB:** `PostDao.setFavorite(...)` (`data/local/dao/PostDao.kt:65`) updates SQLite. Because `PostDao.observeFeed(...)` returns `Flow<List<PostEntity>>`, Room automatically re-queries and emits the updated list.
8. **Mapper:** `RoomPostRepository.feed(...)` maps `List<PostEntity>` → `List<Post>` using `PostEntity.toDomain()` (`data/mapper/PostMapper.kt:10`).
9. **Back to ViewModel & UI:** `FeedViewModel.observeFeed()` collects the new `List<Post>` and updates `_uiState` (`MutableStateFlow`), exposed as read-only `StateFlow<FeedUiState>`. `FeedRoute` collects it with `collectAsStateWithLifecycle()`, and Compose recomposes only the changed `PostCard` (matched by `key = { it.id }`) with a filled amber star.

### Trace B — Tapping "Publish" on Create Post (Use Case + Firestore + Room + Analytics)
1. `CreateScreen` (`CreateScreen.kt:152`) calls `onSubmit()`.
2. `CreateRoute` (`CreateScreen.kt:89`) forwards to `CreateViewModel.submit()`.
3. `CreateViewModel.submit()` (`CreateViewModel.kt:134`) validates `name`, `phone` (≥10 digits), and `district`. If invalid, sets inline error flags in `_uiState`. If valid, sets `isSaving = true` and launches in `viewModelScope`.
4. Calls `SavePostUseCase(post)` (`domain/usecase/SavePostUseCase.kt:13`).
5. `SavePostUseCase` trims fields, fills `author` from `localPosts.currentProfile()`, creates the post in `cloudPosts.add(newPost)` (`FirestorePostsRepository` maps via `toCloudDto()` and writes to `users/{uid}/posts/{autoId}`), saves a local mirror via `localPosts.saveLocalPost(...)` (`RoomPostRepository` maps via `toEntity()` to `PostDao.insert`), and logs `analytics.logPostCreated(...)`.
6. `CreateViewModel` sets `published = true`; `LaunchedEffect(state.published)` in `CreateRoute` consumes the flag, shows a Snackbar, and calls `navController.popBackStack()`.

---

## 4. Part B · Live Questions Prep (Lectures 1–13 Mapped to Qamqor)

### Lecture 1 — Kotlin Fundamentals & Null Safety
- **Q: Where do you use `data class`, `sealed interface`, and Kotlin null safety?**
  - **A:** Domain models (`Post`, `UserProfile`, `PetFact`) and UI states (`FeedUiState`, `CreateUiState`, `ProfileUiState`) are `data class`es so we get immutable `.copy()` and structural `equals()` (crucial for Compose skipping and `StateFlow` conflation). `PetFactsUiState` and `MyPostsUiState` are `sealed interface`s so `when` branches are compiler-checked exhaustive. We have zero `!!` operators—every nullable value uses `?.`, `?:`, `.orEmpty()`, or `.let`.
- **Q: Why `val` over `var` in `UiState`?**
  - **A:** `StateFlow` compares old and new values using `equals()`. If you mutate a `var` list or property in place, the reference stays the same and Compose/StateFlow will not detect a change. Immutable `val` + `.copy()` guarantees predictable recomposition and thread safety.

### Lecture 2 — Project Anatomy, Gradle & Activity Lifecycle
- **Q: What happens to your Activity and ViewModel when the user rotates the screen?**
  - **A:** Android calls `onPause → onStop → onDestroy` on the old `MainActivity` and creates a new instance (`onCreate → onStart → onResume`), which we log in `MainActivity.kt` under tag `QamqorLifecycle`. However, `ViewModel` instances are stored in `ViewModelStore` across configuration changes, so `FeedViewModel` / `CreateViewModel` survive without `onCleared()` being called, keeping form fields and loaded lists intact. Small local UI state (open dialog flags, dropdowns) survives via `rememberSaveable` (saved into `Bundle`).
- **Q: What happens on process death vs rotation?**
  - **A:** On rotation, ViewModels survive in memory. On process death, ViewModels are destroyed, but `SavedStateHandle` (navigation `postId`), `rememberSaveable`, Room (`qamqor.db`), DataStore (`settings_prefs`), and Firebase Auth session all restore state when the user returns.

### Lecture 3 — Activities & Services
- **Q: Why Single-Activity architecture instead of multiple Activities?**
  - **A:** Navigation Compose manages all screens inside one `NavHost` hosted by `MainActivity`, giving shared UI chrome (`QamqorBottomBar`, `SnackbarHost`), smoother transitions, shared ViewModels (`AppShellViewModel`), and lower memory/lifecycle overhead.
- **Q: How does your `Service` work?**
  - **A:** `PushService` extends `FirebaseMessagingService` and is declared in `AndroidManifest.xml` with `exported="false"` (only the system/FCM invokes it via `com.google.firebase.MESSAGING_EVENT`). On token refresh it saves the FCM token under `users/{uid}.fcmToken` in Firestore; on `onMessageReceived` it displays a notification on our channel created in `QamqorApp.onCreate()`.

### Lecture 4 — Jetpack Compose Basics & State
- **Q: What is state hoisting, and why do you split `*Route` and `*Screen`?**
  - **A:** State hoisting moves state out of a composable to its caller, replacing it with `(state, onEvent)` parameters. Splitting `FeedRoute` (holds `koinViewModel()`) from `FeedScreen` (pure function of `FeedUiState` + lambdas) makes screens stateless, reusable, easy to preview (`FeedPreviews.kt`), and compatible with Compose screenshot tests (`ProfileSettingsScreenshotTest.kt`).
- **Q: Difference between `remember`, `rememberSaveable`, and `ViewModel`?**
  - **A:** `remember` survives recomposition only (lost on rotation). `rememberSaveable` survives recomposition AND configuration changes/process death via `Bundle` (used for dialog flags like `showDeleteConfirm`). `ViewModel` holds screen business state and survives rotation with coroutine lifecycle (`viewModelScope`).

### Lecture 5 — Layouts & Navigation Compose
- **Q: Why do `LazyColumn` and `LazyRow` need `key = { it.id }`?**
  - **A:** Without stable keys, Compose tracks items by list index. When an item is inserted, filtered, or deleted, Compose would unnecessarily recompose every shifted row and lose item-local animations/state. Stable keys (`post.id`, `post.cloudId`, `fact.id`) let Compose diff efficiently.
- **Q: How does your bottom navigation prevent duplicating screens on the back stack?**
  - **A:** In `AppShell.kt:139-145`, we use `popUpTo(navController.graph.findStartDestination().id) { saveState = true }`, `launchSingleTop = true`, and `restoreState = true`.
- **Q: How are route arguments passed and read?**
  - **A:** Routes like `detail/{postId}` declare `navArgument("postId") { type = NavType.LongType }`. Navigation Compose puts `"postId"` into the destination's `SavedStateHandle`, which Koin automatically injects into `DetailViewModel(savedStateHandle)`.

### Lecture 6 — MVVM, UDF, `StateFlow`, Lifecycle Awareness
- **Q: Why `collectAsStateWithLifecycle()` instead of `collectAsState()`?**
  - **A:** `collectAsStateWithLifecycle()` stops collecting the `StateFlow` when the UI goes below `STARTED` (e.g., app backgrounded). Combined with `SharingStarted.WhileSubscribed(5_000)` in our ViewModels, this pauses Room/Firestore listeners in the background to save battery and network quota.
- **Q: Why expose `StateFlow` instead of `MutableStateFlow` or `LiveData`?**
  - **A:** Exposing read-only `StateFlow` (`asStateFlow()` or `stateIn()`) enforces encapsulation—UI can only read state. Unlike `LiveData`, `StateFlow` is pure Kotlin (works in `domain/` and JVM unit tests), always has an initial value, and integrates natively with Flow operators (`combine`, `flatMapLatest`, `debounce`).

### Lecture 7 — Room, DataStore & Caching
- **Q: How does Room handle schema changes in Qamqor?**
  - **A:** `QamqorDatabase` is at version 3 with explicit SQL migrations: `MIGRATION_1_2` adds `isSeed` to `posts`, and `MIGRATION_2_3` adds `cloudId` to `posts` and creates the `pet_facts` table.
- **Q: Why DataStore instead of SharedPreferences?**
  - **A:** Preferences DataStore is asynchronous (Kotlin Coroutines + `Flow`), does not block the main thread, handles `IOException` safely via `.catch { emit(emptyPreferences()) }`, and guarantees transactional consistency via `dataStore.edit {}`.
- **Q: Explain your offline caching strategy for Pet Facts (`FN-8`).**
  - **A:** Network-first with Room fallback (`PetFactsRepositoryImpl.kt`): try fetching Cat & Dog facts via Retrofit → inside a Room `@Transaction` (`replaceForLanguage`), replace cached rows for that language and return them (`isFromCache = false`). If the network fails, query `petFactDao.getByLanguage(language)`. If cached rows exist, return them with `isFromCache = true` (showing the offline banner); only if the cache is also empty do we throw the exception to show `PetFactsUiState.Error`.

### Lecture 8 — Networking (Retrofit + JSON) & Coroutines
- **Q: How does Retrofit parse JSON in Qamqor?**
  - **A:** `NetworkModule.kt` configures `kotlinx.serialization.json.Json { ignoreUnknownKeys = true }` with `retrofit-kotlinx-serialization` converter (`asConverterFactory`), and DTOs (`CatFactsResponse`, `DogFactsResponse`) are annotated with `@Serializable`. `ignoreUnknownKeys = true` prevents crashes if the remote API adds extra fields.
- **Q: Why do you have two Retrofit instances in `NetworkModule`?**
  - **A:** Because Cat Facts uses base URL `https://catfact.ninja/` and Dog Facts uses `https://dogapi.dog/`. Both share a single `OkHttpClient` (15s timeouts + `HttpLoggingInterceptor` enabled only in `BuildConfig.DEBUG`) and are distinguished in Koin with `named("cat")` and `named("dog")` qualifiers.

### Lecture 9 — Clean Architecture, Repository, Use Cases, DI (Koin)
- **Q: Why Koin? Difference between `single`, `factory`, and `viewModel`?**
  - **A:** Koin is a lightweight Kotlin DSL DI framework with no annotation-processing compile overhead.
    - `single`: one shared instance for the app lifetime (Room DB, OkHttp, Retrofit, Repositories, Firebase).
    - `factory`: new instance each time it's requested (stateless Use Cases like `SavePostUseCase`).
    - `viewModel`: scoped to the Android `ViewModelStoreOwner` (NavBackStackEntry / Activity), surviving rotation and automatically receiving `SavedStateHandle`.

### Lecture 10 — Coroutine Scopes, Dispatchers & Flow Operators
- **Q: Explain `FeedViewModel`'s Flow pipeline (`combine`, `debounce`, `flatMapLatest`, `catch`).**
  - **A:** `FeedViewModel` combines query+filters (`distinctUntilChanged`) with `retryTrigger`, applies `debounce(300)` so typing fast doesn't spam queries on every keystroke, uses `flatMapLatest` so a new search cancels the previous query stream automatically, prepends `FeedResult.Loading` via `onStart`, and converts exceptions into `FeedResult.Error` via `catch` so the outer stream stays alive for retries.
- **Q: Why do you always `catch (e: CancellationException) { throw e }` before `catch (e: Exception)`?**
  - **A:** In Kotlin Coroutines, cancelling a coroutine throws `CancellationException`. If a broad `catch (e: Exception)` swallows it, structured concurrency breaks and cancelled jobs keep running. Rethrowing `CancellationException` lets cancellation propagate cleanly.

### Lecture 11 — Device Features & Runtime Permissions
- **Q: Walk through your Camera permission state machine.**
  - **A:** On tap: check hardware (`FEATURE_CAMERA_ANY`) → check `checkSelfPermission(CAMERA)`:
    1. If granted → create `FileProvider` URI on `Dispatchers.IO` and launch `ActivityResultContracts.TakePicture()`.
    2. If `shouldShowRequestPermissionRationale()` is true → show explanation `AlertDialog` first.
    3. Otherwise → record `asked_camera = true` in DataStore and launch `ActivityResultContracts.RequestPermission()`.
    4. If user denies: if rationale is true → show explanation dialog; if rationale is false AND we already asked before → user selected "Don't ask again" (permanently denied) → show dialog with button to `ACTION_APPLICATION_DETAILS_SETTINGS`.
- **Q: Why do you use `FileProvider` instead of passing a `file://` URI to the camera?**
  - **A:** Since Android 7 (API 24), passing `file://` across apps throws `FileUriExposedException`. `FileProvider` generates a secure `content://` URI scoped to our `file_paths.xml` directory with temporary grant permission.
- **Q: Why does `ProfilePhotoStore` write to `avatar_tmp.jpg` and rename to `avatar.jpg`?**
  - **A:** Atomic commit: if the user cancels the camera or the app crashes mid-capture, the previous `avatar.jpg` is untouched and `discardCapture()` cleans up `avatar_tmp.jpg`.

### Lecture 12 — Firebase (Auth, Firestore, Security Rules, FCM, Analytics)
- **Q: How does Firestore real-time observation work in `FirestorePostsRepository`?**
  - **A:** `userPosts().snapshots()` (from Firebase KTX) wraps Firestore's `addSnapshotListener` in a Kotlin `callbackFlow`. Whenever a post is added, edited, resolved, or deleted—even from another device or the Firebase Console—`myPosts()` immediately emits a fresh `List<Post>` mapped from `CloudPostDto`.
- **Q: How do you protect Firestore against unauthorized access or bad data?**
  - **A:** In `firestore.rules`: `isOwner(userId)` checks `request.auth != null && request.auth.uid == userId`; `isValidPost()` enforces `hasOnly` (no extra arbitrary fields), `hasAll` (required fields), enum whitelists (`LOST`/`FOUND`/`ADOPT`, `DOG`/`CAT`/`OTHER`), string length limits, and `createdAt == request.time` on create; and `match /{document=**}` explicitly denies everything else.

### Lecture 13 — Testing & Quality
- **Q: What tests do you have?**
  - **A:** 25 passing JVM unit tests (`./gradlew testDebugUnitTest`):
    - `KoinModulesTest` (1 test) — verifies entire DI graph.
    - `PetFactsRepositoryImplTest` (2 tests) — verifies Retrofit→Room caching, offline fallback, and error on empty cache.
    - `FeedViewModelTest` (5 tests), `ProfileViewModelTest` (5 tests), `SetupViewModelTest` (6 tests) — test state transitions with fake repositories + `kotlinx-coroutines-test`.
    - `ProfilePhotoStoreTest` (5 tests) — atomic commit/discard/delete.
    - Plus Compose Preview Screenshot Tests (`ProfileSettingsScreenshotTest.kt`) covering Light/Dark and EN/RU!

---

## 5. Tough / Deep-Dive Code-Review Questions (Be Ready for These!)

If the professor inspects your code closely, these are the 6 smartest questions they might ask — and the exact honest, confident answers that earn full marks:

1. **Q: Why does `ProfileViewModel` / `AppShellViewModel` import `data.local.ProfilePhotoStore` directly?**
   - **A:** `ProfilePhotoStore` is a small Android file-storage helper for the avatar JPEG and `FileProvider` URI—not a database entity or network DTO. If we wanted even stricter Clean Architecture purity, we would extract a `ProfilePhotoRepository` interface into `domain/repository/` and bind `ProfilePhotoStore` to it in `AppModule`.
2. **Q: Why do `AuthError.kt` and `CloudError.kt` in `presentation/` import Firebase exception classes?**
   - **A:** They are helper mappers that translate raw exceptions into localized `@StringRes` messages—no Composable calls Firebase directly, and `domain/` has zero Firebase imports. To decouple `presentation/` completely from Firebase SDK exception types, we could define a sealed `DomainError` in `domain/` and map Firebase exceptions inside `data/repository/`.
3. **Q: Why does `RoomPostRepository.kt` import `presentation.localizedFor`?**
   - **A:** Only in `reseedDemo(language)` so the bundled demo seed posts re-localize when the user switches EN ↔ RU. Architecturally, `localizedFor` is a pure `Context` extension that belongs in `util/` rather than `presentation/`.
4. **Q: Why don't `FirestorePostsRepository.add()`, `update()`, and `delete()` call `.await()`?**
   - **A:** Firestore has built-in offline persistence: calling `ref.set(...)` without `.await()` writes immediately to Firestore's local cache and queues the network sync in the background, so creating/editing posts doesn't hang indefinitely when offline. The trade-off is that server-side security rule rejections won't throw directly inside the `try/catch` of `submit()`; adding `.await()` (with a timeout) would surface immediate server errors when online.
5. **Q: Why do you have both `DetailViewModel` and `CloudDetailViewModel`?**
   - **A:** Feed and Favorites display local Room posts identified by `Long` primary key (`detail/{postId}`), while Profile's **My Posts** streams directly from Firestore documents identified by `String` document ID (`mypost/{postId}`). Both share the exact same stateless `DetailScreen` composable and `DetailUiState`!
6. **Q: In `AppShellViewModel` and `DataStoreSettingsRepository`, why `SharingStarted.Eagerly` instead of `WhileSubscribed(5_000)`?**
   - **A:** Theme mode, language, and login status are app-wide global states needed immediately at startup before the first frame renders (avoiding a light→dark flash). Screen-scoped flows like `FavoritesViewModel`, `DetailViewModel`, and `ProfileViewModel` use `WhileSubscribed(5_000)` so their streams stop when the screen isn't visible.

---

## 6. Quick Command Reference Before Defense

```bash
# 1. Build fresh Debug APK (for GitHub Release + clean emulator install)
./gradlew assembleDebug

# 2. Run all 25 unit tests (including Koin graph verification & Room cache test)
./gradlew testDebugUnitTest

# 3. Run Android Lint (verify 0 errors)
./gradlew lintDebug

# 4. Install APK on a clean emulator via ADB
adb install -r app/build/outputs/apk/debug/app-debug.apk

# 5. Watch lifecycle logs during rotation demo
adb logcat -s QamqorLifecycle FeedViewModel DetailViewModel ProfileViewModel FCM
```
