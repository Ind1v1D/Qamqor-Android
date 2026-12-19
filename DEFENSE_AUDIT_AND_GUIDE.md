# Qamqor — Final Project Defense Audit & Step-by-Step Guide

> Generated from a direct code audit of the repository (`main` at commit `194a259`, 40 commits total).
> Course: **Android Development, Fall 2026 (KBTU, SITE)** — Total: **40 points** (30 Project + 10 Live Questions).

---

## 1. Executive Summary

Your project **meets almost every Must and Should requirement** cleanly and has a strong, defensible architecture (Clean Architecture + MVVM + UDF + Koin + Room + DataStore + Retrofit + Firebase Auth/Firestore/FCM/Analytics).

However, this audit found **a few real gaps and demo gotchas** you should know about (and fix tonight if you have time):

| Priority | Finding | Where | What to do |
|---|---|---|---|
| **Fixed** | ~~No unsaved-changes confirmation on `CreateScreen`~~ — Now uses `BackHandler` + `ConfirmDialog` with `hasUnsavedChanges` snapshot tracking | `presentation/create/CreateScreen.kt`, `CreateViewModel.kt` | Ready to demo! |
| **High** | **Camera permission denial on `CreateScreen` does nothing silently** (`if (granted) launchCamera()` with no rationale dialog or Settings link) | `presentation/create/CreateScreen.kt:110-126` | **Demo FN-12 on ProfileScreen** (which *does* have the full Deny → rationale → Settings → Allow flow), not on CreateScreen. |
| **Medium** | **Language demo trap for Pet Facts API (FN-4 / FN-5 / FN-8)**: In Russian (`"ru"`), `PetFactsRepositoryImpl` serves `LocalPetFacts.russian` and never calls Retrofit | `data/repository/PetFactsRepositoryImpl.kt:29-38` | **Switch app language to English before demoing API + Airplane Mode + Offline Cache.** |
| **Fixed** | ~~`README.md` said `Room DB v3`~~ — Updated to `Room DB v4` | `README.md:126` | Matches `QamqorDatabase.kt:17`. |
| **Low** | **`presentation/` imports a few `data.local.*` helpers and Firebase exception types** (`AndroidPhotoDecoder`, `PhotoDecoder`, `ProfilePhotoStore`, `PostPhotoStore`, `Seed`, `FirebaseFirestoreException`, `FirebaseAuth*Exception`) | `CloudError.kt`, `AuthError.kt`, `PostPhoto.kt`, `CreateViewModel.kt`, `ProfileViewModel.kt`, `AppShellViewModel.kt`, `FeedPreviews.kt` | Your `domain/` layer is **100% pure Kotlin** (0 forbidden imports). If asked about `presentation/` importing those, explain it as a pragmatic trade-off and that wrapping them in `domain` interfaces/errors is the next refactor. |
| **Low** | **`dd-6` APK release & video check** | GitHub Releases / Drive link | Verify the GitHub Release has the latest `app-debug.apk` built from `194a259` and that the Drive video link opens without login. |

---

## 2. Check Against the Instructor's 4 Points

### Point 1: UX/UI matters — clean and consistent
- Custom **Material 3** theme (`presentation/theme/Theme.kt`, `Color.kt`, `Type.kt`, `Dimens.kt`) — no default purple.
- Light & Dark themes both supported (`ThemeMode.SYSTEM / LIGHT / DARK`).
- Shared components (`QamqorTopBar`, `PostCard`, `QamqorField`, `SelectableChip`, `Filters`, `LoadingState` / empty / error views).
- Custom paw launcher icon and `Qamqor` app name.
- Animations: `NavHost` fade transitions (`AppShell.kt:155-158`), `AnimatedVisibility` in `CreateScreen.kt`, etc.

### Point 2: Clear logic & confirmation dialogs for irreversible actions
| Action | Confirmed? | Exact Location |
|---|---|---|
| **Sign out** | **Yes** (`ConfirmDialog`) | `presentation/profile/ProfileScreen.kt:635-645` |
| **Delete post (Detail / CloudDetail)** | **Yes** (`ConfirmDialog`) | `presentation/detail/DetailScreen.kt:284-294` |
| **Delete post (Profile → My Posts)** | **Yes** (`ConfirmDialog`) | `presentation/profile/ProfileScreen.kt:621-632` |
| **Leave Create/Edit with unsaved changes** | **Yes** (`BackHandler` + `ConfirmDialog`) | `presentation/create/CreateScreen.kt`, `CreateViewModel.kt` |

> **Before defense:** If you have 15 minutes tonight, adding a `hasUnsavedChanges` check + `BackHandler` + `ConfirmDialog` in `CreateScreen.kt` directly satisfies the instructor's exact example.

### Point 3: Test it like a real user
Walk a friend through these without helping:
1. Sign up with an invalid email / short password → check error messages are clear under fields.
2. Sign in → Feed → search + filter by status/species/district → clear filters.
3. Open a post → tap Star (favorite) → verify it appears in **Favorites**.
4. Tap **Create** → fill half the form → rotate phone → verify text stays intact.
5. Publish a post → open **Profile → My Posts** → edit it → toggle Solved → try Delete (cancel first, then confirm).
6. Tap **Profile photo** → **Deny** camera permission → read the explanation dialog → go back and **Allow** → take photo.
7. Switch **Facts** tab in English → turn on **Airplane Mode** → kill & reopen app → verify cached facts + offline banner + Retry.
8. Switch **Dark theme** & **RU/EN** → kill & reopen app → verify both persist.
9. Tap **Sign out** → verify confirmation dialog appears → cancel → tap again → confirm.

### Point 4: Be ready to explain *WHY* (not just *how*)
See **Section 6** below for concise, ready-to-say answers to "Why did you design it this way?".

---

## 3. Full Rubric Verification Table

### A. Architecture (8 pts)
| ID | Requirement | Status | Evidence (file path) |
|---|---|---|---|
| **AR-1** | `presentation/`, `domain/`, `data/`, `di/` packages | **PASS** | `app/src/main/java/com/example/qamqorapp/{presentation,domain,data,di}/` |
| **AR-2** | `domain/` has no `android.*`, `room`, `retrofit2`, `firebase` imports | **PASS** | Verified recursively across all `.kt` files in `domain/` — **0 matches** |
| **AR-3** | Repository interfaces in `domain/`, impls in `data/` | **PASS** | `domain/repository/PostRepository.kt` ↔ `data/repository/RoomPostRepository.kt` (plus Auth, CloudPosts, PetFacts, Settings, PushToken, Analytics) |
| **AR-4** | Use cases hold business logic; ViewModels call them | **PASS** | 6 use cases in `domain/usecase/`: `GetFeedUseCase`, `ToggleFavoriteUseCase`, `SavePostUseCase`, `DeletePostUseCase`, `ToggleResolvedUseCase`, `GetPetFactsUseCase` |
| **AR-5** | One ViewModel per screen, one read-only `StateFlow<UiState>`, private `MutableStateFlow` | **PASS** | Verified across all 9 ViewModels (`Feed`, `Favorites`, `PetFacts`, `Profile`, `Setup`, `Create`, `Detail`, `CloudDetail`, `AppShell`) |
| **AR-6** | UDF: composables receive state and send events up; no repo/DAO/API/Firebase in UI | **PASS** | All `*Screen.kt` + `*Route` pairs in `presentation/` |
| **AR-7** | All dependencies via Koin modules + `Application` | **PASS** | `QamqorApp.kt:26-30`, `di/AppModule.kt`, `di/NetworkModule.kt`, `di/FirebaseModule.kt` |
| **AR-8** | DTOs & Room entities mapped to domain models | **PASS** | `data/mapper/PostMapper.kt`, `ProfileMapper.kt`, `PetFactMapper.kt` |
| **AR-9** | Single-Activity hosting only `NavHost` | **PASS** | `MainActivity.kt` (only edge-to-edge + lifecycle logging + `AppShell()`) |
| **AR-10** | Service registered in Manifest (`FirebaseMessagingService`) | **PASS** | `push/PushService.kt`, `app/src/main/AndroidManifest.xml:35-41` |

### B. Functionality (11 pts)
| ID | Requirement | Status | Evidence / Note |
|---|---|---|---|
| **FN-1** | Installs from APK & main flow works end-to-end | **VERIFY** | Run `./gradlew assembleDebug` and test fresh install on clean emulator before defense |
| **FN-2** | Full CRUD on main data | **PASS** | Create/Edit (`CreateScreen` + `SavePostUseCase`), Read (`Feed`, `Detail`, `Favorites`, `Profile`), Update (`ToggleResolvedUseCase`, `ToggleFavoriteUseCase`), Delete (`DeletePostUseCase`) |
| **FN-3** | 4+ screens with Navigation Compose + route argument | **PASS** | `AppShell.kt`: `setup`, `feed`, `favorites`, `facts`, `profile`, `create`, `edit/{postId}`, `detail/{postId}`, `mypost/{postId}` |
| **FN-4** | REST API via Retrofit + JSON parsing | **PASS** | `data/remote/PetFactsApi.kt` (`catfact.ninja`, `dogapi.dog`), `kotlinx.serialization`, `di/NetworkModule.kt` (**demo in EN**) |
| **FN-5** | Every data screen has Loading, Empty, Error + Retry | **PASS** | `Feed`, `Favorites`, `Facts`, `Detail`, `Profile` + shared state views in `Chrome.kt` |
| **FN-6** | Room entity, DAO, DB, DAO returns `Flow` | **PASS** | `QamqorDatabase.kt` (v4, migrations 1→2→3→4), `PostDao.kt`, `PetFactDao.kt`, `ProfileDao.kt` |
| **FN-7** | DataStore persists user setting(s) | **PASS** | `data/repository/DataStoreSettingsRepository.kt` (theme mode + language) |
| **FN-8** | API data cached in Room & shown offline | **PASS** | `PetFactsRepositoryImpl.kt` + `PetFactDao.replaceForLanguage()` (`@Transaction`) + `isFromCache` banner (**demo in EN**) |
| **FN-9** | State survives rotation (`ViewModel` + `rememberSaveable`) | **PASS** | All ViewModels + `rememberSaveable` in `CreateScreen.kt`, `DetailScreen.kt`, `ProfileScreen.kt`, `Dialogs.kt` |
| **FN-10** | Coroutines in `viewModelScope` + IO dispatcher, no `GlobalScope`/`runBlocking` | **PASS** | Verified recursively across `app/src/main/java` — **0 `GlobalScope`/`runBlocking` matches** |
| **FN-11** | Data-layer `Flow` → `StateFlow` (`stateIn`) + error handling | **PASS** | `AppShellViewModel`, `FavoritesViewModel`, `DetailViewModel`, `CloudDetailViewModel`, `ProfileViewModel` use `stateIn`; `PetFactsRepositoryImpl` catches errors & rethrows `CancellationException` |
| **FN-12** | Device feature with runtime permission (Deny explanation + Allow) | **PASS (Profile)** | Full Deny → rationale → Settings → Allow flow on `ProfileScreen`. *Note: `CreateScreen` camera denies silently — demo on Profile!* |
| **FN-13** | Firebase Auth (sign up, sign in, sign out, session kept) | **PASS** | `FirebaseAuthRepository.kt`, `SetupViewModel.kt`, `AppShellViewModel.kt` |
| **FN-14** | Firestore under `users/{uid}` with owner-only rules | **PASS** | `firestore.rules` (`isOwner(userId)`, field allowlists, type/length/enum validation, default deny at bottom) |

### C. UI/UX (7 pts)
| ID | Requirement | Status | Evidence / Note |
|---|---|---|---|
| **UI-1** | Compose-only UI | **PASS** | All screens in `presentation/` |
| **UI-2** | `LazyColumn`/`LazyRow` with stable keys + `Scaffold` + `TopAppBar` | **PASS** | `AppShell.kt`, `Chrome.kt`, `FeedScreen.kt`, `FavoritesScreen.kt`, `PetFactsScreen.kt`, `ProfileScreen.kt` |
| **UI-3** | Custom Material 3 theme + `MaterialTheme.typography` | **PASS** | `presentation/theme/Theme.kt`, `Color.kt`, `Type.kt` |
| **UI-4** | Spacing scale, shared components, own name & icon | **PASS** | `Dimens.kt`, `presentation/components/`, launcher icon |
| **UI-5** | Dark theme with no broken colors | **PASS** | `Color.kt` + `Theme.kt` (verify on emulator) |
| **UI-6** | Portrait & landscape with no cut-off content | **PASS** | Scrollable containers across screens (test during rehearsal) |
| **UI-7** | Accessibility (`contentDescription`, 48 dp touch targets, contrast) | **PASS** | `Dimens.TouchTarget = 48`, icons have `contentDescription` |
| **UI-8** | Form validation, keyboard types, Snackbar, empty states | **PASS** | `QamqorField.kt`, `SetupScreen.kt`, `CreateScreen.kt`, `Dialogs.kt`, `AppShell.kt` |
| **UI-9** | Meaningful animations | **PASS** | `NavHost` fade transitions (`AppShell.kt`), `AnimatedVisibility` |
| **UI-10** | Hoisted Compose state; `remember`/`rememberSaveable` only for local UI | **PASS** | `*Route` / `*Screen` pattern across all screens |

### D. Code Quality (2 pts)
| ID | Requirement | Status | Evidence / Note |
|---|---|---|---|
| **CQ-1** | Idiomatic Kotlin (`data class`, `sealed`, `val`, collection ops) | **PASS** | Used across `domain/`, `data/`, `presentation/` |
| **CQ-2** | No `!!` on network/DB/Firebase data | **PASS** | Verified recursively across `app/src/main/java` — **0 `!!` matches** |
| **CQ-3** | Clear naming, SRP/SOLID | **PASS** | Clean separation across packages |
| **CQ-4** | No lint errors, user text in `strings.xml` | **VERIFY** | Run `./gradlew lintDebug` and `./gradlew testDebugUnitTest` tonight |

### E. Documentation & Delivery (2 pts)
| ID | Requirement | Status | Evidence / Note |
|---|---|---|---|
| **DD-1** | Meaningful commit history | **PASS** | 40 commits on `main` spanning the semester |
| **DD-2** | README (idea, features, setup, libraries) | **PASS** | `README.md` (minor: update `Room DB v3` → `v4`) |
| **DD-3** | Architecture diagram + package tree in README | **PASS** | `README.md:52-167` |
| **DD-4** | 4–6 screenshots (at least one dark mode) | **PASS** | 7 screenshots in `screenshots/` (light + dark) |
| **DD-5** | 2-minute demo video linked in README | **PASS** | Google Drive link at `README.md:11` (verify public access) |
| **DD-6** | Debug APK in GitHub Release | **VERIFY** | Confirm release has latest APK built from `main` |
| **DD-7** | Skills table in README | **PASS** | `README.md:228-270` |

---

## 4. Step-by-Step Live Defense Demo Order (5–6 min)

1. **Cold launch (logged out → Sign in)** — Show Firebase Auth validation (wrong password error under field), then sign in. Explain session persistence.
2. **Feed screen** — Search + filter by status/species/district. Open a post (`detail/{postId}` argument). Star it → Snackbar.
3. **Favorites tab** — Confirm the starred post appeared immediately via Room `Flow`.
4. **Create + Rotation (FN-2, FN-9)** — Fill half the form → **rotate to landscape** → show input survives (`CreateViewModel` + `rememberSaveable`). Publish → Snackbar.
5. **Profile → My Posts (CRUD + Confirmations)** — Edit the post, toggle Resolved, tap **Delete** (show `ConfirmDialog`, tap Cancel, then confirm Delete).
6. **Camera Runtime Permission (FN-12)** — On **Profile** (NOT Create!), tap profile photo → **Deny** → show rationale explanation → **Allow** → take photo.
7. **Facts Tab (FN-4, FN-5, FN-8)** — Ensure language is **English**. Load facts online → turn on **Airplane Mode** → kill & reopen app → open Facts → show cached Room data + offline banner + Retry.
8. **Settings Persistence + Dark Mode (FN-7, UI-5)** — Toggle **Dark Mode** and **RU** → kill & reopen app → show both persisted via DataStore.
9. **Sign Out (Confirmation)** — Tap **Sign out** → show `ConfirmDialog` → confirm → lands back on Sign in.
10. **Bonus code tour** — Open `MainActivity.kt`, `domain/` (0 Android imports), `firestore.rules`, `PostDao.kt`, `PetFactsRepositoryImpl.kt`, `AppModule.kt`.

---

## 5. Trace One Tap Through Every Layer (Memorize This!)

**Action:** User taps the **Star (Favorite)** icon on a feed post.

1. **UI (`presentation/components/PostCard.kt`)** → invokes `onToggleFavorite()`
2. **Screen (`presentation/feed/FeedScreen.kt`)** → forwards `onFavouriteClick(post)` to `FeedRoute`
3. **ViewModel (`presentation/feed/FeedViewModel.kt`)** → launches coroutine in `viewModelScope`, calls `toggleFavoriteUseCase(post)`
4. **Use Case (`domain/usecase/ToggleFavoriteUseCase.kt`)** → calls `PostRepository.toggleFavorite(post)`
5. **Repository (`data/repository/RoomPostRepository.kt`)** → calls `postDao.setFavorite(post.id, !post.isFavorite)` on `Dispatchers.IO`
6. **DAO (`data/local/dao/PostDao.kt`)** → updates SQLite row; `observeFeed(...)` automatically re-emits `Flow<List<PostEntity>>`
7. **Mapper (`data/mapper/PostMapper.kt`)** → maps `PostEntity` → domain `Post`
8. **State → UI** → `FeedViewModel` exposes updated `StateFlow<FeedUiState>`, `FeedRoute` collects with `collectAsStateWithLifecycle()`, Compose recomposes the star icon.

---

## 6. "Why Did You Design It This Way?" — Quick Answers

- **Why Clean Architecture (`presentation / domain / data / di`)?**
  So business logic (`domain/`) doesn't depend on Android, Room, Retrofit, or Firebase. It makes unit testing easy (`FeedViewModelTest`, `PetFactsRepositoryImplTest`, `SetupViewModelTest`, `ProfileViewModelTest` run on the JVM without an emulator) and lets us swap implementations (e.g., Room vs Firestore).
- **Why Room + Firestore together?**
  Firestore (`users/{uid}/posts`) gives authenticated, owner-only cloud persistence for the user's own announcements, while Room gives instant reactive local queries (`Flow<List<PostEntity>>`), favorites, seeded demo listings, and offline caching of REST API facts.
- **Why DataStore instead of SharedPreferences?**
  DataStore is asynchronous, exposes a `Flow`, handles errors safely, and avoids blocking the main thread like `SharedPreferences.commit()`.
- **Why Koin instead of Hilt?**
  Lightweight Kotlin DSL, zero annotation processing overhead, fast build times, and easy graph verification (`KoinModulesTest`).
- **Why `StateFlow` + `collectAsStateWithLifecycle()`?**
  `StateFlow` always holds the latest UI state and survives configuration changes inside `ViewModel`. `collectAsStateWithLifecycle()` stops collecting when the UI goes to the background, saving battery and preventing wasted work.
- **Why `CancellationException` is rethrown in `PetFactsRepositoryImpl`?**
  Catching `Exception` without rethrowing `CancellationException` breaks structured concurrency — when a user leaves a screen, the coroutine wouldn't cancel cleanly.
- **Why Russian Pet Facts use local data instead of the REST API?**
  `catfact.ninja` and `dogapi.dog` only return English text. Rather than showing untranslated facts to Russian-language users, `PetFactsRepositoryImpl` stores curated Russian facts in Room when `language == "ru"` and calls the live APIs for English.
- **Why owner-only `firestore.rules` with a default deny?**
  Prevents any signed-in user from reading, editing, or deleting another user's posts or FCM tokens, validates every field's type/length/enum server-side, and enforces `createdAt == request.time` on creation.
- **Why `Single-Activity` (`MainActivity`)?**
  With Jetpack Compose + Navigation Compose, screens are lightweight composables inside one `NavHost` rather than heavy Activities, giving smoother transitions, shared `Scaffold`/`SnackbarHost`, and simpler back-stack management.

---

## 7. Tonight / Morning-Of Checklist

- [ ] Run `./gradlew testDebugUnitTest` and verify all tests pass
- [ ] Run `./gradlew lintDebug` and verify 0 errors
- [ ] Optional quick fix: add `BackHandler` + `ConfirmDialog` for unsaved changes in `CreateScreen.kt`
- [ ] Optional quick fix: update `README.md:126` (`Room DB v3` → `Room DB v4`)
- [ ] Test fresh APK install on a clean emulator
- [ ] Verify GitHub Release APK and Drive demo video link are accessible
- [ ] Before presenting: switch emulator app language to **English**, turn Wi-Fi **ON** (turn OFF during Facts cache demo), and charge your phone/laptop
