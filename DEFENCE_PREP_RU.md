# Qamqor — Полный аудит проекта и шпаргалка к защите

> **Курс:** Android Development, Осень 2026 (KBTU, SITE)  
> **Проект:** Qamqor (`com.example.qamqorapp`) — Потерянные, найденные и пристраиваемые питомцы в Алматы  
> **Оценивание:** всего 40 баллов — **Часть A: Проект (30 баллов)** + **Часть B: Устные вопросы на защите (10 баллов)**

---

## 0. Сводная таблица готовности

| Раздел                              | Макс. балл | Текущий статус               | Комментарий                                                                                                                                                                     |
| ----------------------------------- | ---------: | ---------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **1. Архитектура (AR-1..AR-10)**    |          8 | **Готово (10/10)**           | Все 4 слоя, чистый `domain/`, 7 пар репозиториев, 6 Use Cases, Koin DI + `KoinModulesTest`, `PushService` в манифесте.                                                         |
| **2. Функциональность (FN-1..14)**  |         11 | **Готово (13/14) · 1 проверка** | Весь код реализован. Перед защитой: проверить публикацию `firestore.rules` в Firebase Console + чистую установку APK на чистый эмулятор.                                        |
| **3. UI/UX (UI-1..UI-10)**          |          7 | **Готово (10/10)**           | Кастомная M3-тема (терракота/крем), Light & Dark, шрифты Zilla Slab + Inter, `Scaffold` + `TopAppBar`, ключи в `LazyColumn`/`LazyRow`, анимации, доступность (a11y).           |
| **4. Качество кода (CQ-1..CQ-4)**   |          2 | **Готово (4/4)**             | 0 `!!`, 0 `GlobalScope`/`runBlocking`, 0 ошибок Lint (`lint-results-debug.txt`), 25/25 unit-тестов проходят, строки вынесены в EN + RU `strings.xml`.                           |
| **5. Документация и сдача (DD-1..7)** |        2 | **Осталось доделать (5/7)**  | Демо-видео уже добавлено в `README.md`! **Осталось перед сдачей:** закоммитить очистку лишних файлов и `README.md`, загрузить `app-debug.apk` в GitHub Release.                 |
| **Часть B: Устные вопросы**         |         10 | **Выучить разделы 3–5**      | Трассировка нажатия по всем слоям, лекции 1–13 на примере вашего кода и каверзные вопросы с code review.                                                                       |

### 4 срочных пункта перед сдачей (сделать в первую очередь!)

1. **Привести в порядок Git-репозиторий (`DD-1`):**
   - В `git status` сейчас висят незакоммиченные удаления 4 посторонних файлов из `app/` (`.torrent`, `.pdf`, `.docx`), а также удалённые `SIS5_CHEATSHEET.md`, `SIS6_KOIN.md` и обновлённый `README.md`.
   - Сделайте чистый коммит с удалением лишних файлов и обновлением `README.md`:
     ```bash
     git add -u app/ SIS5_CHEATSHEET.md SIS6_KOIN.md
     git add README.md
     git commit -m "chore: clean up stray files and add demo video link to README"
     git push
     ```
   - *(По желанию)* Решите, нужно ли пушить файлы подготовки (`DEFENSE_PREP.md`, `DEFENCE_PREP_RU.md`) в репозиторий или лучше оставить их локально / добавить в `.gitignore`.
2. **Проверить доступ к демо-видео (`DD-5` — уже добавлено в `README.md`):**
   - Ссылка уже добавлена в `README.md` (строка 11): `https://drive.google.com/file/d/1qgIGKivJsZm-Awli-iU0sIBxYPKC2qWY/view?usp=drive_link`.
   - Обязательно убедитесь в Google Drive, что для файла открыт доступ **«Все, у кого есть ссылка» → «Читатель»**, иначе преподаватель не сможет открыть видео.
3. **Создать GitHub Release с `app-debug.apk` (`DD-6` и `FN-1`):**
   - При необходимости пересоберите свежий APK: `./gradlew assembleDebug` → `app/build/outputs/apk/debug/app-debug.apk`.
   - Проверьте установку именно этого APK на **чистом эмуляторе** (`adb install -r app/build/outputs/apk/debug/app-debug.apk`) и пройдите основной сценарий: регистрация/вход → CRUD → Факты → Камера → Тема.
   - Загрузите `app-debug.apk` в GitHub → **Releases → Draft a new release** (например, тег `v1.0.0`).
4. **Проверить Firebase Console (`FN-13`, `FN-14`):**
   - Убедитесь, что в Firebase Authentication включён провайдер **Email/Password**.
   - Убедитесь, что точные правила из `firestore.rules` **опубликованы** в Firebase Console → Firestore → Rules, и заранее проверьте 3 кейса в **Rules Playground**:
     - Авторизован как `uid = "alice"`, чтение/запись `/users/alice/posts/p1` → **Allow**.
     - Авторизован как `uid = "bob"`, чтение/запись `/users/alice/posts/p1` → **Deny**.
     - Не авторизован, чтение `/users/alice/posts/p1` → **Deny**.

---

## 1. Пошаговый разбор требований рубрики (что открывать и что говорить)

Для каждого критерия ниже указаны: **Статус**, **Какие файлы открыть** и **Что сказать / показать** преподавателю.

---

### Раздел 1 · Архитектура (8 баллов)

#### `AR-1` (Must) — Разделение кода на `presentation/`, `domain/`, `data/`, `di/`
- **Статус:** ГОТОВО
- **Открыть:** Дерево пакетов в `app/src/main/java/com/example/qamqorapp/`
- **Что сказать:**
  > «Проект построен по Clean Architecture с четырьмя верхнеуровневыми пакетами: `presentation/` для экранов Compose и ViewModel, `domain/` для чистых Kotlin-моделей, интерфейсов репозиториев и use cases, `data/` для Room, DataStore, Retrofit, Firestore, мапперов и реализаций репозиториев, и `di/` для модулей Koin».

#### `AR-2` (Must) — Правило зависимостей: чистый слой `domain/`
- **Статус:** ГОТОВО (0 запрещённых импортов во всех файлах `domain/`)
- **Открыть:** Поиск по папке `app/src/main/java/com/example/qamqorapp/domain/` по строкам `android.`, `androidx.`, `retrofit2.`, `com.google.firebase.` — 0 совпадений.
- **Что сказать:**
  > «Слой `domain/` зависит только от стандартной библиотеки Kotlin и `kotlinx.coroutines.flow.Flow`. В нём нет ни одного импорта Android, Room, Retrofit, Firebase или Koin — бизнес-логика полностью независима от фреймворков и легко тестируется на JVM».

#### `AR-3` (Must) — Интерфейсы репозиториев в `domain/`, реализации в `data/`
- **Статус:** ГОТОВО (7 пар интерфейс/реализация)
- **Открыть пару рядом (split view):**
  - `domain/repository/PostRepository.kt` ↔ `data/repository/RoomPostRepository.kt`
  - *(или)* `domain/repository/PetFactsRepository.kt` ↔ `data/repository/PetFactsRepositoryImpl.kt`
  - *(или)* `domain/repository/CloudPostsRepository.kt` ↔ `data/repository/FirestorePostsRepository.kt`
- **Все 7 пар:**
  1. `PostRepository` → `RoomPostRepository`
  2. `CloudPostsRepository` → `FirestorePostsRepository`
  3. `PetFactsRepository` → `PetFactsRepositoryImpl`
  4. `SettingsRepository` → `DataStoreSettingsRepository`
  5. `AuthRepository` → `FirebaseAuthRepository`
  6. `PushTokenRepository` → `FirestorePushTokenRepository`
  7. `AnalyticsTracker` → `FirebaseAnalyticsTracker`
- **Что сказать:**
  > «Это принцип инверсии зависимостей (D из SOLID): `domain` задаёт контракты (`PostRepository`, `CloudPostsRepository` и др.), а `data` реализует их. ViewModel и Use Cases зависят только от интерфейсов, благодаря чему в unit-тестах мы легко подменяем их фейками».

#### `AR-4` (Should) — Use Cases содержат бизнес-логику, а ViewModel вызывают их
- **Статус:** ГОТОВО (6 Use Cases в `domain/usecase/`)
- **Открыть:** `domain/usecase/SavePostUseCase.kt` и `presentation/create/CreateViewModel.kt` (строки 149–166)
- **Все 6 Use Cases:**
  - `SavePostUseCase` — обрезает пробелы в полях (`trim`), подставляет имя автора из локального профиля, определяет создание или редактирование, синхронизирует Firestore и Room, логирует событие в Firebase Analytics.
  - `DeletePostUseCase` — удаляет пост из Firestore (если есть `cloudId`) и из локального Room, логирует аналитику.
  - `ToggleResolvedUseCase` — переключает флаг `isResolved` в Firestore + Room и логирует событие при решении объявления.
  - `GetFeedUseCase` — нормализует поисковый запрос и возвращает отфильтрованный поток ленты.
  - `ToggleFavoriteUseCase` — переключает статус избранного в `PostRepository`.
  - `GetPetFactsUseCase` — загружает факты о питомцах для выбранного языка.
- **Что сказать:**
  > «`SavePostUseCase` — хороший пример нетривиальной бизнес-логики: он очищает поля от пробелов, подставляет имя автора из локального профиля, выбирает ветку создания или обновления, синхронизирует облачный Firestore и локальную БД Room, а затем отправляет событие в Analytics».

#### `AR-5` (Must) — По одной ViewModel на экран с одним read-only `StateFlow<UiState>`
- **Статус:** ГОТОВО (9 ViewModel, каждая наружу отдаёт ровно один `val uiState: StateFlow<...>`)
- **Открыть:** `presentation/feed/FeedViewModel.kt` (строки 61–62), `presentation/facts/PetFactsViewModel.kt` (строки 30–31) или `presentation/profile/ProfileViewModel.kt` (строки 91–113)
- **Что сказать:**
  > «У каждого экрана своя ViewModel, которая наружу экспонирует единственный неизменяемый `val uiState: StateFlow<UiState>`. Внутренние `MutableStateFlow` (`_uiState`, `retryTrigger` и т.д.) всегда `private`, поэтому UI может только подписываться на состояние и не может мутировать его напрямую».

#### `AR-6` (Must) — Однонаправленный поток данных (UDF)
- **Статус:** ГОТОВО
- **Открыть два экрана:** `presentation/feed/FeedScreen.kt` (строки 49–91) и `presentation/facts/PetFactsScreen.kt` (строки 48–65)
- **Что сказать:**
  > «Каждый экран разделён на Route и Screen: `FeedRoute` получает `FeedViewModel` через `koinViewModel()`, собирает `uiState` через `collectAsStateWithLifecycle()` и передаёт данные вниз, а события (лямбды) наверх в stateless `FeedScreen`. Ни один Composable не обращается напрямую к репозиториям, DAO, Retrofit или `Firebase.*`».

#### `AR-7` (Must) — Все зависимости из Koin-модулей, без ручного создания в UI
- **Статус:** ГОТОВО (подтверждено тестом `KoinModulesTest.verifyKoinGraph()`)
- **Открыть:** `di/AppModule.kt`, `di/NetworkModule.kt`, `di/FirebaseModule.kt`, `QamqorApp.kt` (строки 24–33) и `app/src/test/.../KoinModulesTest.kt`
- **Что сказать:**
  > «Зависимости описаны в трёх Koin-модулях, запускаемых в `QamqorApp.onCreate()`: `firebaseModule` (Auth, Firestore, Analytics, Messaging), `networkModule` (Json, OkHttp с логированием, два именованных Retrofit-клиента через `named("cat")` и `named("dog")` и API-интерфейсы) и `appModule` (Room DB, DAO, DataStore, репозитории как `single`, use cases как `factory`, ViewModel через `viewModel {}`). Кроме того, `KoinModulesTest` вызывает `verify()` и проверяет граф зависимостей на этапе тестов».

#### `AR-8` (Should) — Маппинг DTO и Room Entity в domain-модели
- **Статус:** ГОТОВО (0 импортов Entity/DTO в `presentation/`)
- **Открыть:** `data/mapper/PostMapper.kt`, `data/mapper/PetFactMapper.kt`, `data/mapper/ProfileMapper.kt`
- **Что сказать:**
  > «Room-сущности (`PostEntity`, `ProfileEntity`, `PetFactEntity`) и сетевые DTO (`CloudPostDto`, `CatFactDto`, `DogFactDto`) не выходят за пределы слоя `data/`. Extension-мапперы (`toDomain()`, `toEntity()`, `toCloudDto()`) преобразуют их на границе репозиториев, так что UI работает только с чистыми моделями `Post`, `UserProfile` и `PetFact`».

#### `AR-9` (Must) — Single-Activity приложение, хостящее только `NavHost`
- **Статус:** ГОТОВО
- **Открыть:** `MainActivity.kt` (строки 12–60)
- **Что сказать:**
  > «Qamqor — это Single-Activity приложение. `MainActivity` включает edge-to-edge отображение, логирует все 6 колбэков жизненного цикла Activity (`onCreate`–`onDestroy`) для демонстрации lifecycle и вызывает `setContent { AppShell() }`, где находятся `Scaffold` и `NavHost`. Бизнес-логики в `MainActivity` нет».

#### `AR-10` (Should) — Сервис, зарегистрированный в `AndroidManifest.xml`
- **Статус:** ГОТОВО
- **Открыть:** `app/src/main/AndroidManifest.xml` (строки 35–41) и `push/PushService.kt`
- **Что сказать:**
  > «`PushService` наследуется от `FirebaseMessagingService` и зарегистрирован в `AndroidManifest.xml` с `android:exported="false"` и intent-filter `com.google.firebase.MESSAGING_EVENT`. Он обрабатывает обновление FCM-токена (сохраняет его в Firestore через инжектированный `PushTokenRepository`) и входящие push-уведомления (показывает системное уведомление через `util/Notifications.kt`)».

---

### Раздел 2 · Функциональность (11 баллов)

#### `FN-1` (Must) — Чистая установка APK и сквозной сценарий без крашей
- **Статус:** ПРОВЕРИТЬ ПЕРЕД ЗАЩИТОЙ (APK лежит в `app/build/outputs/apk/debug/app-debug.apk`, ~25.6 МБ — прогнать чистую установку на очищенном эмуляторе)
- **Как показать:** Установить APK → регистрация/вход → Лента → Детали → Создать/Редактировать/Решить/Удалить пост → Факты (онлайн + режим полёта) → Фото с камеры → Смена темы и перезапуск приложения.

#### `FN-2` (Must) — Полный CRUD над основными данными (Room + Firestore)
- **Статус:** ГОТОВО
- **Где в коде:**
  - **Create:** `CreateScreen.kt` → `CreateViewModel.submit()` → `SavePostUseCase` → `FirestorePostsRepository.add()` + `RoomPostRepository.saveLocalPost()`
  - **Read:** `FeedScreen` (`PostDao.observeFeed`), `DetailScreen` (`PostDao.observePost` / `FirestorePostsRepository.post`), `FavoritesScreen` (`PostDao.observeFavorites`), `ProfileScreen` (`FirestorePostsRepository.myPosts`)
  - **Update:** Редактирование через `Routes.EDIT` (`CreateScreen` предзаполняется в `CreateViewModel.loadExistingPost`), отметка «Решено/Активно» (`ToggleResolvedUseCase`), Избранное (`ToggleFavoriteUseCase`), редактирование профиля (`EditProfileDialog`)
  - **Delete:** `DeletePostUseCase` через диалог подтверждения `ConfirmDialog` в `ProfileScreen` (`MyPostRow`) или `DetailScreen` (иконка корзины в TopAppBar)
- **Как показать:** Нажать FAB `+` → создать объявление → открыть Профиль → увидеть его в **Моих объявлениях** → нажать **Редактировать** → изменить кличку и сохранить → нажать **Галочку** (Решено) → нажать **Корзину** → подтвердить удаление.

#### `FN-3` (Must) — Не менее 4 экранов на Navigation Compose с передачей аргументов
- **Статус:** ГОТОВО (7 экранов / 9 маршрутов, 3 маршрута с аргументами)
- **Открыть:** `presentation/navigation/AppShell.kt` (строки 152–251) и `presentation/navigation/BottomBar.kt` (строки 42–56)
- **Маршруты:** `setup`, `feed`, `favorites`, `facts`, `profile`, `create`, плюс 3 маршрута с параметрами:
  - `detail/{postId}` (`NavType.LongType`) → читается через `SavedStateHandle` в `DetailViewModel.kt:42`
  - `mypost/{postId}` (`NavType.StringType`) → читается через `SavedStateHandle` в `CloudDetailViewModel.kt:33`
  - `edit/{postId}` (`NavType.StringType`) → читается через `SavedStateHandle` в `CreateViewModel.kt:54`
- **Что сказать:**
  > «У нас 7 экранов и 9 маршрутов. Нижняя навигация сохраняет состояние вкладок через `saveState = true`, `launchSingleTop = true` и `restoreState = true`. Три маршрута передают типизированный `postId`, который ViewModel достаёт напрямую из `SavedStateHandle`».

#### `FN-4` (Must) — Хотя бы один REST API запрос через Retrofit с парсингом JSON
- **Статус:** ГОТОВО (2 публичных REST API + Retrofit 2 + `kotlinx.serialization`)
- **Открыть:** `data/remote/PetFactsApi.kt`, `data/remote/dto/PetFactsDto.kt`, `di/NetworkModule.kt`
- **Эндпоинты:**
  - `GET https://catfact.ninja/facts?limit=5` → `CatFactsResponse`
  - `GET https://dogapi.dog/api/v2/facts?limit=5` → `DogFactsResponse`
- **Важный совет для демо:** При показе Retrofit язык приложения должен стоять **English (`EN`)**, потому что в русском режиме (`RU`) `PetFactsRepositoryImpl` подгружает встроенные русские факты `LocalPetFacts.russian` вместо англоязычных API.

#### `FN-5` (Must) — Состояния Loading, Empty и Error + Retry на каждом экране данных
- **Статус:** ГОТОВО
- **Открыть:** `presentation/components/Chrome.kt` (`LoadingState`, `EmptyState`, `ErrorState`) + `FeedScreen.kt` (168–207), `FavoritesScreen.kt` (83–116), `PetFactsScreen.kt` (124–156), `DetailScreen.kt` (257–277), `ProfileScreen.kt` (442–497)
- **Как показать Error + Retry вживую:**
  1. **На экране Фактов (реальная сетевая ошибка):** При пустом кэше (чистая установка) и языке EN включить режим полёта → открыть **Facts** → отобразится Error + кнопка Retry → выключить режим полёта → нажать **Retry** → факты загрузятся.
  2. **На Ленте и Избранном (встроенный debug-переключатель):** Зайти в **Профиль → Настройки → Симулировать ошибку сети (Simulate network error) → Вкл** → перейти в **Ленту** или **Избранное** → отобразится Error + **Повторить** → выключить переключатель → нажать **Повторить** → данные вернутся.
  3. **Пустое состояние (Empty):** Ввести `"zzzzz"` в поиске по Ленте (появится `EmptyState` с кнопкой сброса фильтров) или убрать все посты из Избранного.

#### `FN-6` (Must) — Room хранит локальные данные (Entity, DAO, Database), DAO возвращает `Flow`
- **Статус:** ГОТОВО
- **Открыть:** `data/local/QamqorDatabase.kt`, `data/local/entity/PostEntity.kt`, `data/local/dao/PostDao.kt`, `data/local/dao/PetFactDao.kt`
- **Что сказать:**
  > «`QamqorDatabase` (версия 3, с явными миграциями `MIGRATION_1_2` и `MIGRATION_2_3`) хранит три таблицы: `PostEntity`, `ProfileEntity` и `PetFactEntity`. `PostDao` возвращает реактивные `Flow<List<PostEntity>>`, `Flow<PostEntity?>` и `Flow<Int>`, поэтому любые изменения в базе мгновенно обновляют UI без ручного перезапроса. Избранное и локальные посты сохраняются после закрытия приложения».

#### `FN-7` (Must) — DataStore сохраняет хотя бы одну настройку пользователя
- **Статус:** ГОТОВО (сохраняет Тему, Язык и флаг первого запроса камеры)
- **Открыть:** `data/repository/DataStoreSettingsRepository.kt`
- **Как показать:** Профиль → переключить тему на **Тёмную** (или язык на **RU**) → полностью закрыть приложение из списка недавних → открыть снова → тема и язык сохранились.

#### `FN-8` (Should) — Кэширование: данные API кэшируются в Room и показываются офлайн
- **Статус:** ГОТОВО (также покрыто unit-тестом `PetFactsRepositoryImplTest`)
- **Открыть:** `data/repository/PetFactsRepositoryImpl.kt` (строки 40–60) и `presentation/facts/PetFactsScreen.kt` (строки 94–117)
- **Как показать (на языке EN!):**
  1. С включённым интернетом открыть вкладку **Facts** → загрузятся 5 фактов о кошках и 5 о собаках через Retrofit и сохранятся в Room (`pet_facts` через `@Transaction replaceForLanguage`).
  2. Включить **Режим полёта (Airplane mode)**.
  3. Нажать кнопку обновления (или перезапустить приложение и снова открыть Facts).
  4. Факты отображаются из кэша Room, а сверху появляется анимированный янтарный баннер: **«Offline mode · showing cached facts»** с кнопкой **Retry**.

#### `FN-9` (Must) — Состояние переживает поворот экрана и жизненный цикл
- **Статус:** ГОТОВО
- **Открыть:** `CreateViewModel.kt`, `CreateScreen.kt` (строка 346 `rememberSaveable`), `ProfileScreen.kt` (строки 109–112, 276–278), `DetailScreen.kt` (строка 135), `Dialogs.kt` (строки 106–108)
- **Как показать:** Открыть **Создать объявление (`+`)**, ввести кличку и номер телефона, повернуть эмулятор в ландшафт → все введённые данные на месте, так как состояние формы хранится в `CreateViewModel` (`StateFlow<CreateUiState>`), а открытые диалоги и выпадающие списки — в `rememberSaveable`.

#### `FN-10` (Must) — Корутины в `viewModelScope`, правильный диспатчер для I/O, нет `GlobalScope`/`runBlocking`
- **Статус:** ГОТОВО (0 вхождений `GlobalScope` и `runBlocking` в `app/src/main`)
- **Открыть:** `FeedViewModel.kt`, `RoomPostRepository.kt` (`withContext(Dispatchers.IO)` / `.flowOn(Dispatchers.IO)`), `PetFactsRepositoryImpl.kt` (строки 28, 51–52), `ProfileViewModel.kt` (инжектируемый `ioDispatcher: CoroutineDispatcher = Dispatchers.IO`)
- **Что сказать:**
  > «Все UI-корутины запускаются в `viewModelScope` и автоматически отменяются при уничтожении ViewModel. Работа с диском, Room и сетью переводится на `Dispatchers.IO`, а в каждом `catch` мы пробрасываем `CancellationException`, чтобы не ломать structured concurrency. `GlobalScope` и `runBlocking` нигде не используются».

#### `FN-11` (Must) — `Flow` из data-слоя преобразуется в `StateFlow` (`stateIn`), ошибки перехватываются
- **Статус:** ГОТОВО
- **Открыть:** `FavoritesViewModel.kt` (строки 37–47), `ProfileViewModel.kt` (строки 72–113) или `DetailViewModel.kt` (строки 53–79)
- **Что сказать:**
  > «Холодные Flow из репозиториев преобразуются через `flatMapLatest`, `combine`, `map`, `onStart` и `.catch { ... }`, а затем переводятся в горячий `StateFlow` через `.stateIn(scope = viewModelScope, started = SharingStarted.WhileSubscribed(5_000), initialValue = ...)`. Задержка в 5 секунд сохраняет подписки при кратковременном повороте экрана, но останавливает слушатели Firestore, когда приложение уходит в фон».

#### `FN-12` (Must) — Аппаратная функция устройства с runtime permission (пояснение при отказе + работа при разрешении)
- **Статус:** ГОТОВО (Камера с разрешением `CAMERA` + бонус `POST_NOTIFICATIONS` для Android 13+)
- **Открыть:** `presentation/profile/ProfileScreen.kt` (строки 109–255), `data/local/ProfilePhotoStore.kt`, `data/local/PhotoDecoder.kt`, `AndroidManifest.xml` (строки 5–10, 51–59), `res/xml/file_paths.xml`
- **Как показать:**
  1. В Профиле нажать **Сделать фото** (или на аватар).
  2. В системном диалоге разрешения камеры нажать **Запретить (Deny)** → появится наш кастомный диалог с объяснением (`photo_rationale_title` / `photo_rationale_body`).
  3. Нажать **Разрешить** в этом диалоге → снова появится системный запрос → выбрать **При использовании приложения** → откроется камера → сделать снимок → аватар сразу обновится и сохранится на диск через `FileProvider` + атомарную запись в `ProfilePhotoStore`.
  4. *(Если отказать дважды навсегда)*: откроется второй диалог с кнопкой **Открыть настройки** (`Settings.ACTION_APPLICATION_DETAILS_SETTINGS`).

#### `FN-13` (Must) — Firebase Auth: регистрация, вход, выход, сохранение сессии после перезапуска
- **Статус:** ГОТОВО
- **Открыть:** `data/repository/FirebaseAuthRepository.kt`, `presentation/setup/SetupViewModel.kt`, `presentation/navigation/AppShellViewModel.kt` (строки 52–59, 78–85)
- **Как показать:**
  1. Зарегистрироваться с новым email и паролем (6+ символов) или войти в существующий аккаунт.
  2. Свайпнуть и убить приложение из Recents → открыть снова → `AppShellViewModel` проверяет `auth.isLoggedIn` (`FirebaseAuth.currentUser != null`) и сразу открывает `Routes.FEED` (сессия сохранилась).
  3. Зайти в **Профиль → Выйти** → удаляется FCM-токен, выполняется выход из Firebase Auth, очищается локальный профиль/аватар, происходит переход на `Routes.SETUP` с полной очисткой back stack (`popUpTo(0) { inclusive = true }`).

#### `FN-14` (Must) — Firestore под `users/{uid}` с правилами доступа только для владельца (не test mode)
- **Статус:** ГОТОВО в коде (убедиться, что правила опубликованы в Firebase Console!)
- **Открыть:** `data/repository/FirestorePostsRepository.kt` (строки 23–26), `data/repository/FirestorePushTokenRepository.kt` (строки 56–61), `firestore.rules`
- **Что сказать:**
  > «Данные пользователей изолированы по путям `users/{userId}` (для `fcmToken`) и `users/{userId}/posts/{postId}` (для объявлений). В `firestore.rules` каждая операция проверяет `isOwner(userId)` (`request.auth != null && request.auth.uid == userId`), валидирует список разрешённых и обязательных полей, значения enum, максимальные длины строк и серверный `request.time`, а в конце стоит явный запрет по умолчанию (`match /{document=**} { allow read, write: if false; }`)».

---

### Раздел 3 · UI/UX (7 баллов)

| ID | Приоритет | Статус | Какие файлы показать и что сказать |
|---|---|---|---|
| **UI-1** | Must | ГОТОВО | Все экраны в `presentation/` написаны на 100% на Jetpack Compose (`Column`, `Row`, `Box`, `Text`, `Button`, `Image`, `Modifier`). XML-разметки для Activity/Fragment нет. |
| **UI-2** | Must | ГОТОВО | `LazyColumn` со стабильными ключами (`key = { it.id }` в `FeedScreen.kt:199`, `FavoritesScreen.kt:108`, `PetFactsScreen.kt:140`; `key = { it.cloudId ?: it.id.toString() }` в `ProfileScreen.kt:484`), `LazyRow` с ключами в `Filters.kt:125-163`, `Scaffold` + `TopAppBar` через `QamqorTopBar` (`Chrome.kt:47`). |
| **UI-3** | Must | ГОТОВО | `presentation/theme/Theme.kt`, `Color.kt`, `Type.kt` — кастомная палитра: терракота (`#AE4E2A`), янтарь (`#D99A3B`), тёплый крем (`#F7EFDF`) + шрифты **Zilla Slab** для заголовков и **Inter** для текста (везде используется `MaterialTheme.typography`, без стандартного фиолетового M3). |
| **UI-4** | Should | ГОТОВО | `Dimens.kt` хранит единые отступы и размеры (`ContentPadding = 16`, `CardSpacing = 12`, `TouchTarget = 48`). Переиспользуемые компоненты (`QamqorTopBar`, `PostCard`, `QamqorField`, `SelectableChip`, `EmptyState`, `ErrorState`, `LoadingState`). Кастомное название «Qamqor» и адаптивная иконка-лапка (`res/drawable/ic_launcher_foreground.xml`). |
| **UI-5** | Should | ГОТОВО | Полноценная тёмная тема (`BgDark = #1C140D`, `PanelDark = #251B12`, `InkDark = #F3E9DA`) с адаптивным контрастом статусов (`LostInkDark`, `FoundInkDark`, `AdoptInkDark`). Переключается системной темой или в Профиле. |
| **UI-6** | Should | ГОТОВО | `LazyColumn` и `verticalScroll(rememberScrollState())` на `SetupScreen`, `CreateScreen`, `DetailScreen`, `ProfileScreen`, `EmptyState`, `ErrorState`, плюс `imePadding()` и `navigationBarsPadding()`, чтобы в альбомной ориентации ничего не обрезалось. |
| **UI-7** | Should | ГОТОВО | `contentDescription` у всех интерактивных иконок (`cd_create_post`, `cd_clear_search`, `cd_bookmark`, `cd_remove_bookmark`, `detail_back`, `edit_post`, `profile_delete`, `photo_avatar_description`), `Dimens.TouchTarget = 48.dp` для кнопок/иконок, и `contentDescription = null` у декоративных иконок. |
| **UI-8** | Should | ГОТОВО | Inline-ошибки под полями ввода (`QamqorField.kt:145-152`), правильные `KeyboardType` (`Email`, `Password`, `Phone`), `SnackbarHost` в `AppShell.kt:131`, и `EmptyState` с круглой иконкой 64dp + заголовком + описанием (`Chrome.kt:128-193`). |
| **UI-9** | Nice | ГОТОВО | `AnimatedVisibility` (ошибки валидации, ошибки входа/публикации, кнопка очистки поиска, офлайн-баннер фактов), `animateContentSize()` (`PostCard`, `PetFactCard`, `MyPostRow`) и переходы `fadeIn`/`fadeOut` в `NavHost` (`AppShell.kt:155-158`). |
| **UI-10** | Must | ГОТОВО | Строгий state hoisting (`*Route` ↔ stateless `*Screen`). `remember` / `rememberSaveable` используются только для локального UI-состояния (открытие диалогов, выпадающих списков, диалогов камеры), никогда — для бизнес-данных. |

---

### Раздел 4 · Качество кода (2 балла)

| ID | Приоритет | Статус | Доказательства и проверка |
|---|---|---|---|
| **CQ-1** | Must | ГОТОВО | Идиоматичный Kotlin: `data class` для моделей и UiState, `sealed interface` (`PetFactsUiState`, `MyPostsUiState`, `FeedResult`), операторы коллекций (`map`, `filter`, `count`, `firstOrNull`, `sortedByDescending`), `val` по умолчанию, expression-body функции, исчерпывающие `when`. |
| **CQ-2** | Must | ГОТОВО | **0 вхождений `!!`** в `app/src/main/` (можно прямо на защите найти `!!` в Android Studio). Везде используются `?.`, `?:`, `.orEmpty()` и `.let {}`. |
| **CQ-3** | Should | ГОТОВО | Понятные имена (`FeedViewModel`, `SavePostUseCase`, `RoomPostRepository`, `PetFactsRepositoryImpl`), принцип единственной ответственности (Route / Screen / ViewModel / UseCase / Repository / Mapper), отсутствие дублирования UI. |
| **CQ-4** | Should | ГОТОВО | `app/build/reports/lint-results-debug.txt` подтверждает **0 ошибок** (только неблокирующие предупреждения об обновлениях зависимостей + 1 подсказка `ExifInterface` в `PhotoDecoder.kt`). Нет закомментированного «мёртвого» кода. Весь текст вынесен в `res/values/strings.xml` и `res/values-ru/strings.xml`. **Бонус:** 25/25 JVM unit-тестов проходят! |

---

### Раздел 5 · Документация и сдача (2 балла)

| ID | Приоритет | Статус | Проверка / действие |
|---|---|---|---|
| **DD-1** | Must | **ДОДЕЛАТЬ** | Хорошая история коммитов по этапам (SIS 3 → SIS 4 → SIS 6 → SIS 7 → Final), **нужно только закоммитить удаление 4 лишних файлов из `app/` и обновлённый `README.md` перед сдачей**. |
| **DD-2** | Must | ГОТОВО | В `README.md` описаны идея, функции, настройка Firebase и REST API, команды сборки и таблица библиотек. |
| **DD-3** | Must | ГОТОВО | В `README.md` (строки 52–167) есть ASCII-схема слоёв, полное дерево пакетов и трассировка одного нажатия. |
| **DD-4** | Should | ГОТОВО | 7 скриншотов в `screenshots/` встроены в `README.md` (3 из них в тёмной теме: `03-feed-dark.png`, `06-facts-dark.png`, `07-profile-dark.png`). |
| **DD-5** | Should | ГОТОВО | Ссылка на 2-минутное демо-видео на Google Drive добавлена в `README.md` (строка 11). Проверить доступ «по ссылке». |
| **DD-6** | Must | **ДОДЕЛАТЬ** | Загрузить `app-debug.apk` в **GitHub Release** (`v1.0.0`) и проверить чистую установку на эмулятор. |
| **DD-7** | Should | ГОТОВО | Полная таблица соответствия критериям рубрики (`AR-1`..`DD-7`) с путями к файлам добавлена в `README.md` (строки 228–270). |

---

## 2. Тайминг живой демонстрации на 2 минуты (на защите)

> **Перед началом:** убедитесь, что выбран язык **English (`EN`)**, у эмулятора работает камера, а в браузере открыта вкладка Firebase Console (Auth + Firestore + Rules Playground).

1. **0:00–0:20 · Авторизация и сессия (`FN-1`, `FN-13`):**
   - Запустить приложение → открывается экран входа **Sign In (`SetupScreen`)**.
   - Показать валидацию (нажать Sign In с пустыми полями → появляются inline-ошибки).
   - Зарегистрироваться или войти в тестовый аккаунт → попадаем в **Feed**.
2. **0:20–0:40 · Лента, поиск, фильтры и передача аргументов (`FN-3`, `UI-2`):**
   - Нажать сегмент статуса (`Lost`), чип вида (`Dogs`), ввести запрос в поиск (упомянуть `debounce(300)`).
   - Нажать на карточку объявления → открывается **Detail** (`detail/{postId}`) → нажать **Звёздочку** (появится Snackbar) → вернуться назад и открыть вкладку **Favorites**.
3. **0:40–1:05 · Полный CRUD + поворот экрана (`FN-2`, `FN-9`, `UI-6`, `FN-14`):**
   - Нажать FAB `+` → открыть **Create Post** → заполнить кличку и телефон → **повернуть эмулятор в ландшафт** (данные сохранились!) → повернуть обратно → выбрать район → нажать **Publish**.
   - Открыть **Profile** → показать новый пост в **My Posts** (реалтайм из Firestore `users/{uid}/posts`).
   - Нажать **Edit** → поменять кличку → сохранить; нажать **Галочку** → отметить Решено; нажать **Корзину** → подтвердить удаление.
   - *(На живой защите)* Быстро показать документ в `users/{uid}/posts` в Firebase Console.
4. **1:05–1:30 · REST API + офлайн-кэш Room + Error/Retry (`FN-4`, `FN-5`, `FN-8`):**
   - Открыть вкладку **Facts** (онлайн, язык EN) → Retrofit загружает факты о кошках и собаках и кэширует их в Room.
   - Включить **Режим полёта (Airplane mode)** → нажать Refresh → кэшированные факты всё равно отображаются с баннером **«Offline mode · showing cached facts»** и кнопкой **Retry**.
   - *(Опционально для Error + Retry)* В Профиле включить **Simulate network error: On** → открыть Ленту → виден экран ошибки + Retry → выключить переключатель → нажать Retry.
   - Выключить режим полёта.
5. **1:30–1:50 · Камера и Runtime Permission (`FN-12`):**
   - В **Profile** нажать **Take photo** → в системном окне нажать **Deny** → появляется диалог-объяснение → нажать **Allow** → выдать разрешение → сделать фото → аватар обновился!
6. **1:50–2:00 · Настройки DataStore и персистентность (`FN-6`, `FN-7`, `FN-13`, `UI-5`):**
   - Переключить тему на **Dark** (и/или язык на **RU**).
   - Убить приложение из Recents → открыть снова → приложение сразу открывает **Feed** (сессия Auth сохранена), **тёмная тема** сохранена (DataStore), а **избранное и посты** на месте (Room).

---

## 3. Трассировка одного нажатия через все слои (выучить наизусть!)

Преподаватели почти всегда просят: *«Выбери нажатие на кнопку и проследи путь данных от UI до базы/сети и обратно на экран»*. Выучите **оба** примера:

### Сценарий A — Нажатие на звёздочку (Избранное) на карточке в Ленте (Room Flow)
1. **UI-компонент:** `PostCard` (`presentation/components/PostCard.kt:162`) → `BookmarkButton` вызывает `onToggleFavorite()`.
2. **Stateless-экран:** `FeedScreen` (`presentation/feed/FeedScreen.kt:203`) передаёт событие `onFavouriteClick(post)` наверх (UDF).
3. **Route:** `FeedRoute` (`presentation/feed/FeedScreen.kt:67`) вызывает `viewModel.onFavouriteClick(post)` и показывает Snackbar через `onShowMessage(...)`.
4. **ViewModel:** `FeedViewModel.onFavouriteClick(post)` (`presentation/feed/FeedViewModel.kt:127`) запускает корутину в `viewModelScope` и вызывает `toggleFavorite(post)`.
5. **Domain Use Case:** `ToggleFavoriteUseCase.invoke(post)` (`domain/usecase/ToggleFavoriteUseCase.kt:9`) вызывает `repository.toggleFavorite(post)` (интерфейс в `domain/repository/PostRepository.kt`).
6. **Data Repository:** `RoomPostRepository.toggleFavorite(post)` (`data/repository/RoomPostRepository.kt:87`) переключается на `Dispatchers.IO` (`withContext(Dispatchers.IO)`) и вызывает `posts.setFavorite(post.id, !post.isFavorite)`.
7. **Room DAO и БД:** `PostDao.setFavorite(...)` (`data/local/dao/PostDao.kt:65`) обновляет строку в SQLite. Поскольку `PostDao.observeFeed(...)` возвращает `Flow<List<PostEntity>>`, Room сам перезапрашивает данные и эмитит обновлённый список.
8. **Mapper:** `RoomPostRepository.feed(...)` переводит `List<PostEntity>` в `List<Post>` с помощью `PostEntity.toDomain()` (`data/mapper/PostMapper.kt:10`).
9. **Обратно во ViewModel и UI:** `FeedViewModel.observeFeed()` получает новый `List<Post>` и обновляет `_uiState` (`MutableStateFlow`), который наружу виден как read-only `StateFlow<FeedUiState>`. `FeedRoute` собирает его через `collectAsStateWithLifecycle()`, и Compose перерисовывает только изменившуюся карточку `PostCard` (благодаря `key = { it.id }`) с закрашенной янтарной звездой.

### Сценарий B — Нажатие «Опубликовать» (Publish) на экране создания поста (Use Case + Firestore + Room + Analytics)
1. `CreateScreen` (`CreateScreen.kt:152`) вызывает `onSubmit()`.
2. `CreateRoute` (`CreateScreen.kt:89`) пробрасывает вызов в `CreateViewModel.submit()`.
3. `CreateViewModel.submit()` (`CreateViewModel.kt:134`) валидирует `name`, `phone` (≥10 цифр) и `district`. При ошибке выставляет флаги ошибок в `_uiState`. Если всё валидно — ставит `isSaving = true` и запускает корутину в `viewModelScope`.
4. Вызывается `SavePostUseCase(post)` (`domain/usecase/SavePostUseCase.kt:13`).
5. `SavePostUseCase` делает `trim()` полей, подставляет `author` из `localPosts.currentProfile()`, создаёт документ в `cloudPosts.add(newPost)` (`FirestorePostsRepository` маппит через `toCloudDto()` и пишет в `users/{uid}/posts/{autoId}`), сохраняет локальную копию через `localPosts.saveLocalPost(...)` (`RoomPostRepository` маппит через `toEntity()` в `PostDao.insert`) и логирует `analytics.logPostCreated(...)`.
6. `CreateViewModel` выставляет `published = true`; `LaunchedEffect(state.published)` в `CreateRoute` сбрасывает флаг, показывает Snackbar и вызывает `navController.popBackStack()`.

---

## 4. Часть B · Подготовка к устным вопросам (Лекции 1–13 на примере Qamqor)

### Лекция 1 — Основы Kotlin и Null Safety
- **В: Где вы используете `data class`, `sealed interface` и null safety?**
  - **О:** Domain-модели (`Post`, `UserProfile`, `PetFact`) и UI-состояния (`FeedUiState`, `CreateUiState`, `ProfileUiState`) — это `data class`, чтобы иметь неизменяемый `.copy()` и структурный `equals()` (это критично для оптимизации перерисовок в Compose и фильтрации дублей в `StateFlow`). `PetFactsUiState` и `MyPostsUiState` — `sealed interface`, чтобы компилятор проверял полноту веток `when`. Операторов `!!` в коде ноль — везде используются `?.`, `?:`, `.orEmpty()` и `.let`.
- **В: Почему в `UiState` нужно использовать `val`, а не `var`?**
  - **О:** `StateFlow` сравнивает старое и новое значение через `equals()`. Если мутировать `var`-поле или список на месте, ссылка останется прежней, и `StateFlow`/Compose не увидят изменений. Иммутабельные `val` + `.copy()` гарантируют предсказуемую рекомпозицию и потокобезопасность.

### Лекция 2 — Анатомия проекта, Gradle и жизненный цикл Activity
- **В: Что происходит с Activity и ViewModel при повороте экрана?**
  - **О:** Android вызывает `onPause → onStop → onDestroy` у старой `MainActivity` и создаёт новый экземпляр (`onCreate → onStart → onResume`), что мы логируем в `MainActivity.kt` под тегом `QamqorLifecycle`. При этом `ViewModel` хранится в `ViewModelStore` и переживает смену конфигурации без вызова `onCleared()`, сохраняя введённые поля формы и загруженные списки. Мелкое UI-состояние (открытые диалоги, выпадающие списки) сохраняется через `rememberSaveable` (в `Bundle`).
- **В: В чём разница между поворотом экрана и process death (убийством процесса системой)?**
  - **О:** При повороте ViewModel остаётся в памяти. При process death ViewModel уничтожается, но аргумент маршрута в `SavedStateHandle` (`postId`), `rememberSaveable`, Room (`qamqor.db`), DataStore (`settings_prefs`) и сессия Firebase Auth восстанавливают состояние при возврате пользователя.

### Лекция 3 — Activities и Services
- **В: Почему выбрана Single-Activity архитектура вместо нескольких Activity?**
  - **О:** Navigation Compose управляет всеми экранами внутри одного `NavHost` в `MainActivity`. Это даёт общий каркас UI (`QamqorBottomBar`, `SnackbarHost`), плавные переходы, общую `AppShellViewModel` и меньшие накладные расходы на память и lifecycle.
- **В: Как работает ваш `Service`?**
  - **О:** `PushService` наследуется от `FirebaseMessagingService` и прописан в `AndroidManifest.xml` с `exported="false"` (его вызывает только система/FCM по `com.google.firebase.MESSAGING_EVENT`). При обновлении токена он сохраняет FCM-токен в `users/{uid}.fcmToken` в Firestore, а в `onMessageReceived` показывает уведомление в канале, созданном в `QamqorApp.onCreate()`.

### Лекция 4 — Основы Jetpack Compose и State
- **В: Что такое state hoisting и зачем вы делите экраны на `*Route` и `*Screen`?**
  - **О:** State hoisting — это вынос состояния из Composable наверх к вызывающему коду, заменяя его на параметры `(state, onEvent)`. Разделение на `FeedRoute` (получает `koinViewModel()`) и `FeedScreen` (чистая функция от `FeedUiState` и лямбд) делает экраны stateless, переиспользуемыми, удобными для `@Preview` (`FeedPreviews.kt`) и для скриншот-тестов (`ProfileSettingsScreenshotTest.kt`).
- **В: Разница между `remember`, `rememberSaveable` и `ViewModel`?**
  - **О:** `remember` переживает только рекомпозицию (сбрасывается при повороте). `rememberSaveable` переживает рекомпозицию, поворот экрана и process death через `Bundle` (используем для флагов диалогов вроде `showDeleteConfirm`). `ViewModel` хранит бизнес-состояние экрана, переживает поворот и даёт `viewModelScope` для корутин.

### Лекция 5 — Верстка и Navigation Compose
- **В: Зачем в `LazyColumn` и `LazyRow` указывать `key = { it.id }`?**
  - **О:** Без стабильных ключей Compose отслеживает элементы по индексу в списке. При вставке, фильтрации или удалении Compose пришлось бы перерисовывать все смещённые элементы и терять их локальные анимации. Стабильные ключи (`post.id`, `post.cloudId`, `fact.id`) позволяют эффективно вычислять разницу.
- **В: Как нижняя навигация предотвращает дублирование экранов в back stack?**
  - **О:** В `AppShell.kt:139-145` используются `popUpTo(navController.graph.findStartDestination().id) { saveState = true }`, `launchSingleTop = true` и `restoreState = true`.
- **В: Как передаются и читаются аргументы маршрута?**
  - **О:** Маршруты вроде `detail/{postId}` объявляют `navArgument("postId") { type = NavType.LongType }`. Navigation Compose кладёт `"postId"` в `SavedStateHandle` этого экрана, а Koin автоматически передаёт `SavedStateHandle` в `DetailViewModel`.

### Лекция 6 — MVVM, UDF, `StateFlow`, Lifecycle Awareness
- **В: Почему `collectAsStateWithLifecycle()`, а не обычный `collectAsState()`?**
  - **О:** `collectAsStateWithLifecycle()` останавливает сбор `StateFlow`, когда UI опускается ниже состояния `STARTED` (например, приложение свернули). В связке с `SharingStarted.WhileSubscribed(5_000)` во ViewModel это ставит на паузу слушатели Room и Firestore в фоне, экономя батарею и трафик.
- **В: Почему `StateFlow`, а не `MutableStateFlow` или `LiveData`?**
  - **О:** Read-only `StateFlow` (`asStateFlow()` или `stateIn()`) обеспечивает инкапсуляцию — UI не может менять состояние напрямую. В отличие от `LiveData`, `StateFlow` — чистый Kotlin (работает в `domain/` и JVM-тестах), всегда имеет начальное значение и нативно дружит с операторами Flow (`combine`, `flatMapLatest`, `debounce`).

### Лекция 7 — Room, DataStore и кэширование
- **В: Как Room обрабатывает изменения схемы базы в Qamqor?**
  - **О:** `QamqorDatabase` имеет версию 3 с явными SQL-миграциями: `MIGRATION_1_2` добавляет колонку `isSeed` в `posts`, а `MIGRATION_2_3` добавляет `cloudId` в `posts` и создаёт таблицу `pet_facts`.
- **В: Почему DataStore вместо SharedPreferences?**
  - **О:** Preferences DataStore работает асинхронно (корутины + `Flow`), не блокирует главный поток, безопасно обрабатывает `IOException` через `.catch { emit(emptyPreferences()) }` и гарантирует транзакционность в `dataStore.edit {}`.
- **В: Объясните стратегию офлайн-кэширования фактов (`FN-8`).**
  - **О:** Стратегия Network-first с откатом на Room (`PetFactsRepositoryImpl.kt`): сначала пытаемся загрузить факты через Retrofit → внутри `@Transaction` в Room (`replaceForLanguage`) заменяем кэш для текущего языка и возвращаем свежие данные (`isFromCache = false`). Если сеть упала, читаем `petFactDao.getByLanguage(language)`. Если в кэше есть данные — возвращаем их с `isFromCache = true` (показывается офлайн-баннер); и только если кэш тоже пуст, пробрасываем ошибку для показа `PetFactsUiState.Error`.

### Лекция 8 — Сеть (Retrofit + JSON) и Корутины
- **В: Как Retrofit парсит JSON в Qamqor?**
  - **О:** В `NetworkModule.kt` настроен `kotlinx.serialization.json.Json { ignoreUnknownKeys = true }` с конвертером `retrofit-kotlinx-serialization` (`asConverterFactory`), а DTO (`CatFactsResponse`, `DogFactsResponse`) помечены `@Serializable`. Флаг `ignoreUnknownKeys = true` защищает от падений, если внешний API добавит новые поля.
- **В: Зачем в `NetworkModule` два экземпляра Retrofit?**
  - **О:** Потому что у API фактов о кошках базовый URL `https://catfact.ninja/`, а у фактов о собаках — `https://dogapi.dog/`. Оба используют один общий `OkHttpClient` (таймауты 15 сек + `HttpLoggingInterceptor` только в `BuildConfig.DEBUG`) и различаются в Koin через квалификаторы `named("cat")` и `named("dog")`.

### Лекция 9 — Clean Architecture, Repository, Use Cases, DI (Koin)
- **В: Почему Koin? В чём разница между `single`, `factory` и `viewModel`?**
  - **О:** Koin — лёгкий Kotlin DSL для DI без накладных расходов на кодогенерацию при сборке.
    - `single`: один общий экземпляр на всё время жизни приложения (Room DB, OkHttp, Retrofit, репозитории, Firebase).
    - `factory`: новый экземпляр при каждом запросе (stateless Use Cases вроде `SavePostUseCase`).
    - `viewModel`: привязан к `ViewModelStoreOwner` (экрану навигации / Activity), переживает поворот и автоматически получает `SavedStateHandle`.

### Лекция 10 — Скоупы корутин, диспатчеры и операторы Flow
- **В: Объясните цепочку Flow в `FeedViewModel` (`combine`, `debounce`, `flatMapLatest`, `catch`).**
  - **О:** `FeedViewModel` объединяет строку поиска и фильтры (`distinctUntilChanged`) с `retryTrigger`, применяет `debounce(300)` чтобы при быстром вводе не слать запрос на каждую букву, использует `flatMapLatest` чтобы новый запрос отменял предыдущий поток, добавляет `FeedResult.Loading` через `onStart` и переводит исключения в `FeedResult.Error` через `catch`, чтобы внешний Flow оставался живым для повторной попытки.
- **В: Зачем всегда писать `catch (e: CancellationException) { throw e }` перед `catch (e: Exception)`?**
  - **О:** В корутинах отмена задачи работает через выброс `CancellationException`. Если широкий `catch (e: Exception)` проглотит его, нарушится structured concurrency и отменённые задачи продолжат выполняться. Повторный `throw e` позволяет отмене корректно распространяться.

### Лекция 11 — Функции устройства и Runtime Permissions
- **В: Объясните машину состояний разрешения на камеру.**
  - **О:** При нажатии: проверяем наличие камеры (`FEATURE_CAMERA_ANY`) → проверяем `checkSelfPermission(CAMERA)`:
    1. Если выдано → создаём URI через `FileProvider` на `Dispatchers.IO` и запускаем `ActivityResultContracts.TakePicture()`.
    2. Если `shouldShowRequestPermissionRationale()` == `true` → сначала показываем объясняющий `AlertDialog`.
    3. Иначе → записываем `asked_camera = true` в DataStore и запускаем `ActivityResultContracts.RequestPermission()`.
    4. Если пользователь отказал: при `rationale == true` показываем объясняющий диалог; при `rationale == false` И если уже спрашивали ранее → пользователь нажал «Больше не спрашивать» (постоянный отказ) → показываем диалог с кнопкой перехода в `ACTION_APPLICATION_DETAILS_SETTINGS`.
- **В: Почему используется `FileProvider`, а не `file://` URI?**
  - **О:** Начиная с Android 7 (API 24) передача `file://` другому приложению бросает `FileUriExposedException`. `FileProvider` выдаёт безопасный `content://` URI с временными правами доступа, ограниченный папкой из `file_paths.xml`.
- **В: Зачем `ProfilePhotoStore` сначала пишет в `avatar_tmp.jpg`, а потом переименовывает в `avatar.jpg`?**
  - **О:** Атомарная запись: если пользователь отменил съёмку или произошёл сбой, старый `avatar.jpg` не повредится, а `discardCapture()` удалит временный `avatar_tmp.jpg`.

### Лекция 12 — Firebase (Auth, Firestore, Security Rules, FCM, Analytics)
- **В: Как работает реалтайм-наблюдение за Firestore в `FirestorePostsRepository`?**
  - **О:** Метод `userPosts().snapshots()` (из Firebase KTX) оборачивает `addSnapshotListener` в `callbackFlow`. При любом добавлении, редактировании, решении или удалении поста — даже с другого устройства или из консоли Firebase — `myPosts()` сразу эмитит обновлённый `List<Post>`, смаппленный из `CloudPostDto`.
- **В: Как Firestore защищён от чужого доступа и некорректных данных?**
  - **О:** В `firestore.rules`: функция `isOwner(userId)` проверяет `request.auth != null && request.auth.uid == userId`; `isValidPost()` проверяет `hasOnly` (запрет лишних полей), `hasAll` (обязательные поля), допустимые значения enum (`LOST`/`FOUND`/`ADOPT`, `DOG`/`CAT`/`OTHER`), лимиты длины строк и `createdAt == request.time` при создании; а `match /{document=**}` явно запрещает всё остальное.

### Лекция 13 — Тестирование и качество кода
- **В: Какие тесты есть в проекте?**
  - **О:** 25 проходящих JVM unit-тестов (`./gradlew testDebugUnitTest`):
    - `KoinModulesTest` (1 тест) — проверяет весь граф Koin DI.
    - `PetFactsRepositoryImplTest` (2 теста) — проверяет кэширование Retrofit → Room, офлайн-фолбэк и ошибку при пустом кэше.
    - `FeedViewModelTest` (5 тестов), `ProfileViewModelTest` (5 тестов), `SetupViewModelTest` (6 тестов) — проверяют переходы состояний с фейковыми репозиториями и `kotlinx-coroutines-test`.
    - `ProfilePhotoStoreTest` (5 тестов) — атомарный commit/discard/delete фото.
    - Плюс Compose Preview Screenshot Tests (`ProfileSettingsScreenshotTest.kt`) для Light/Dark и EN/RU!

---

## 5. Каверзные вопросы с Code Review (будьте готовы!)

Если преподаватель будет внимательно смотреть код, вот 6 самых острых вопросов — и честные, уверенные ответы на них:

1. **В: Почему `ProfileViewModel` / `AppShellViewModel` напрямую импортируют `data.local.ProfilePhotoStore`?**
   - **О:** `ProfilePhotoStore` — это небольшая Android-утилита для работы с файлом аватара и `FileProvider` URI, а не сущность БД или сетевой DTO. Если делать Clean Architecture ещё строже, можно вынести интерфейс `ProfilePhotoRepository` в `domain/repository/` и связать его с `ProfilePhotoStore` в `AppModule`.
2. **В: Почему `AuthError.kt` и `CloudError.kt` в `presentation/` импортируют классы исключений Firebase?**
   - **О:** Это вспомогательные мапперы, которые переводят исключения в локализованные `@StringRes` сообщения — ни один Composable не вызывает Firebase напрямую, а в `domain/` вообще нет импортов Firebase. Чтобы полностью отвязать `presentation/` от SDK Firebase, можно завести `sealed interface DomainError` в `domain/` и маппить исключения Firebase внутри `data/repository/`.
3. **В: Почему `RoomPostRepository.kt` импортирует `presentation.localizedFor`?**
   - **О:** Только в методе `reseedDemo(language)`, чтобы встроенные демо-посты переводились при смене языка EN ↔ RU. Архитектурно `localizedFor` — это чистое расширение для `Context`, и его логичнее перенести из `presentation/` в `util/`.
4. **В: Почему `FirestorePostsRepository.add()`, `update()` и `delete()` не вызывают `.await()`?**
   - **О:** У Firestore есть встроенный офлайн-кэш: вызов `ref.set(...)` без `.await()` сразу записывает данные в локальный кэш Firestore и ставит синхронизацию в очередь, благодаря чему создание/редактирование поста не зависает без интернета. Компромисс в том, что серверная ошибка Security Rules не попадёт сразу в `try/catch` метода `submit()`; добавление `.await()` с таймаутом позволило бы ловить серверные ошибки сразу при наличии сети.
5. **В: Зачем нужны сразу две ViewModel: `DetailViewModel` и `CloudDetailViewModel`?**
   - **О:** Лента и Избранное показывают локальные посты из Room по числовому ключу `Long` (`detail/{postId}`), а раздел **Мои объявления** в Профиле читает документы напрямую из Firestore по строковому ID (`mypost/{postId}`). При этом обе ViewModel переиспользуют один и тот же stateless-экран `DetailScreen` и один `DetailUiState`!
6. **В: Почему в `AppShellViewModel` и `DataStoreSettingsRepository` используется `SharingStarted.Eagerly`, а не `WhileSubscribed(5_000)`?**
   - **О:** Тема, язык и статус авторизации — это глобальные состояния всего приложения, которые нужны мгновенно при запуске ещё до первого кадра (чтобы не было мигания светлой темы перед тёмной). А потоки отдельных экранов (`FavoritesViewModel`, `DetailViewModel`, `ProfileViewModel`) используют `WhileSubscribed(5_000)`, чтобы останавливать подписки, когда экран скрыт.

---

## 6. Шпаргалка команд перед защитой

```bash
# 1. Собрать свежий Debug APK (для GitHub Release и чистой установки)
./gradlew assembleDebug

# 2. Запустить все 25 unit-тестов (включая проверку графа Koin и кэша Room)
./gradlew testDebugUnitTest

# 3. Прогнать Android Lint (проверить, что 0 ошибок)
./gradlew lintDebug

# 4. Установить APK на чистый эмулятор через ADB
adb install -r app/build/outputs/apk/debug/app-debug.apk

# 5. Смотреть логи жизненного цикла при повороте экрана
adb logcat -s QamqorLifecycle FeedViewModel DetailViewModel ProfileViewModel FCM
```
