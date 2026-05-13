# TVMazeApp

Android-приложение, реализующее лабораторные работы 1–3:
доступ к публичному REST API **TVMaze** (`api.tvmaze.com/search/shows`), кэширование,
отложенная загрузка через WorkManager, уведомления, deep-links, и share target.

## Технологический стек

| Слой                | Технологии |
|---------------------|------------|
| Архитектура         | Clean Architecture + MVVM |
| DI                  | Hilt |
| Сеть                | Retrofit + OkHttp + Gson, заголовок `User-Agent: TVMazeApp/1.0` |
| Локальное хранилище | Room |
| Корутины            | kotlinx-coroutines (Dispatchers через Hilt-биндинги) |
| Фоновая работа      | WorkManager + Hilt Worker Factory |
| UI                  | Jetpack Compose, Navigation-Compose, Material 3 |
| Тесты               | JUnit4, MockK, Truth, Turbine, Compose UI Test, Hilt Testing, Room Testing |

## Структура проекта

```
app/src/main/java/com/example/tvmazeapp/
├── data/
│   ├── local/               # Room: AppDatabase, DAO, Entity, Converters
│   ├── remote/              # Retrofit: TVMazeApi, DTO, UserAgentInterceptor
│   ├── repository/          # ShowRepositoryImpl, SearchHistoryRepositoryImpl
│   ├── mapper/              # DTO ↔ Entity ↔ Domain
│   └── worker/              # DataFetchWorker, WorkScheduler, NotificationActionReceiver
├── domain/
│   ├── model/               # Show, SearchHistoryEntry, Resource
│   ├── repository/          # Интерфейсы (контракты)
│   └── usecase/             # SearchShowsUseCase, ValidateQueryUseCase, …
├── presentation/
│   ├── di/                  # NetworkModule, DatabaseModule, RepositoryModule
│   ├── navigation/          # AppNavGraph + Routes (deep-links подключены здесь)
│   └── ui/
│       ├── MainActivity.kt  # Обработка ACTION_VIEW и ACTION_SEND
│       ├── component/       # Переиспользуемые Composable
│       ├── screen/
│       │   ├── search/      # SearchScreen + SearchViewModel + SearchUiState
│       │   ├── detail/      # DetailScreen + DetailViewModel + DetailUiState
│       │   └── history/     # HistoryScreen + HistoryViewModel
│       └── theme/
├── notification/            # AppNotifier — каналы и PendingIntent'ы
└── util/                    # NetworkMonitor, QueryParams, ShareUtil

app/src/test/        — Unit-тесты (Repository, UseCase, ViewModel)
app/src/androidTest/ — UI-тесты (Hilt + Compose) и Room-инструментальные
```

## Соответствие пунктам задания

### Часть 1 — REST API + чистая архитектура

* `TVMazeApi.searchShows(q)` — параметризованный GET-запрос (`/search/shows?q=...`).
* `ShowRepository.searchShowsWithFallback(query)`: сеть → кэш Room. Если оффлайн — данные читаются из Room.
* `Hilt` подключает граф `SingletonComponent`; `WorkerModule` предоставляет `HiltWorkerFactory`.
* Корутины + Flow повсюду; ViewModels работают с `viewModelScope`.
* Юнит-тесты: `ShowRepositoryImplTest`, `SearchShowsUseCaseTest`, `ValidateQueryUseCaseTest`,
  `SearchHistoryRepositoryImplTest`, `EnqueueOfflineSearchUseCaseTest`, `SearchViewModelTest`.
* UI-тесты: `SearchScreenUiTest` (Hilt + `createAndroidComposeRule`), `DeepLinkAndShareUiTest`,
  `DatabaseInstrumentationTest`.
* Навигация — `Navigation-Compose` (`AppNavGraph.kt`).

### Часть 2 — Отложенные данные + уведомления

* Таблица `search_history` (см. `SearchHistoryEntity`) с полями
  `id`, `query_params` (JSON), `timestamp`, `status` (`PENDING`/`IN_PROGRESS`/`SUCCESS`/`FAILED`),
  `result_id`, `error_message`.
* Когда устройство оффлайн, `SearchViewModel` вызывает `EnqueueOfflineSearchUseCase`
  (создаёт `PENDING`-запись) и `WorkScheduler.enqueueDataFetch(historyId)`.
* `DataFetchWorker` запускается с `Constraints.NetworkType.CONNECTED`, выполняет
  тот же `ShowRepository`, обновляет статус, на `IOException` возвращает `Result.retry()`
  c `BackoffPolicy.EXPONENTIAL`. После 3 неудач — `FAILED`.
* `AppNotifier`:
  * Успех → канал `background_searches`, заголовок «Data received», действие **Open** —
    `PendingIntent` на `myapp://show/<id>` (или `myapp://search?q=...`).
  * Ошибка → действие **Retry** — `BroadcastReceiver` (`NotificationActionReceiver`)
    переэнкьюивает `DataFetchWorker`.
* Экран истории (`HistoryScreen`) показывает все записи с цветным статусом, кнопками
  «Retry» и «Open».

### Часть 3 — Deep links + share

* `AndroidManifest.xml`:
  * `<intent-filter>` для `myapp://search` и `myapp://show/<id>`.
  * `<intent-filter>` для `https://tvmazeapp.example.com/...`.
  * `<intent-filter>` для `ACTION_SEND` `text/plain` (Share Target).
* Те же deep-link паттерны продублированы в `AppNavGraph` через `navDeepLink {}`.
* `MainActivity.parseLaunchIntent` валидирует входные данные:
  пустой/слишком длинный/с управляющими символами — отклоняется.
  URL → попытка достать `?q=` или последний path-сегмент.
* Исходящий обмен — `ShareUtil.shareShow(context, show)` собирает текст с deep-link
  и вызывает `Intent.createChooser(Intent.ACTION_SEND, ...)`.
* `ValidateQueryUseCase` инкапсулирует валидацию и используется и в UI, и в активити.

## Как запустить

1. Открыть проект в **Android Studio Hedgehog** (2023.1.1) или новее.
2. Дать студии скачать Gradle 8.4 и зависимости.
3. Выбрать конфигурацию **app** и эмулятор/устройство с API ≥ 24.
4. Запустить.

## Как запустить тесты

```bash
# Юнит-тесты
./gradlew test

# Инструментальные / UI-тесты (нужен эмулятор или устройство)
./gradlew connectedAndroidTest
```

## Как протестировать deep-link / share вручную

```bash
# Открыть приложение по myapp://
adb shell am start -W -a android.intent.action.VIEW -d "myapp://search?q=Sherlock"
adb shell am start -W -a android.intent.action.VIEW -d "myapp://show/1"

# Открыть приложение по https://
adb shell am start -W -a android.intent.action.VIEW -d "https://tvmazeapp.example.com/search?q=Friends"

# Симулировать share-target
adb shell am start -W -a android.intent.action.SEND --es android.intent.extra.TEXT "Breaking Bad" -t "text/plain" -n com.example.tvmazeapp/.presentation.ui.MainActivity
```

## Замечания

* User-Agent выставлен в `NetworkModule` через `UserAgentInterceptor`.
* Для Android 13+ запрашивается runtime-разрешение `POST_NOTIFICATIONS`.
* Задание собрано так, чтобы быть открытым в Android Studio "as is" —
  `gradle-wrapper.jar` нужно сгенерировать командой `gradle wrapper`
  (или Студия предложит сделать это автоматически при первом импорте).
