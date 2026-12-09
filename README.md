# Rick and Morty Search

An Android app that searches characters from the [Rick and Morty API](https://rickandmortyapi.com/documentation) as you type and shows them in a grid. Tapping a character opens a detail screen.

## Features

- Search as you type. Results update 300 ms after the last keystroke, so typing "rick" sends one request instead of four.
- Results load page by page (20 per page) as you scroll.
- A thin progress bar under the search field shows while a page loads. Results already on screen stay visible and scrollable.
- The detail screen shows the name, a full-width image, species, status, origin, type (only when the API has one) and the created date, formatted for the device's language and time zone.
- Separate states for no search yet, no results, and errors. Every failure has a Retry button.
- Past searches work offline. The API marks responses as cacheable for 90 days, and the app keeps them on disk.
- Light and dark themes in Rick and Morty colors. Layouts mirror for right-to-left languages.

## Building and running

Requirements:

- Android Studio with the Android SDK, including platform 37.1
- A device or emulator running Android 8.0 (API 26) or later

Gradle downloads the JDK it needs (JDK 25) on the first build.

```
./gradlew :app:installDebug      # build and install on a connected device
./gradlew :app:testDebugUnitTest # run the unit tests
```

The API is public and needs no key.

## Architecture

The app follows Google's [guide to app architecture](https://developer.android.com/topic/architecture): MVVM with unidirectional data flow, a UI layer and a data layer, and no domain layer, since there's no business logic to share.

```
ui/search      SearchScreen, SearchViewModel, CharacterCard
ui/detail      CharacterDetailScreen
ui             CharacterImage, shared by both screens
data           CharacterRepository, CharacterPagingSource
data/remote    Retrofit API, DTOs, DTO to model mapper, rate-limit interceptor
model          Character, the model the UI uses
```

Data flows in one direction. The text field sends each change to `SearchViewModel`, which debounces it, trims it and calls `CharacterRepository.search()`. The repository returns a `Flow<PagingData<Character>>` from Paging 3. The ViewModel keeps it in `viewModelScope` with `cachedIn`, so loaded pages survive rotation. The screen collects it and picks what to show from the paging load state.

The composables that draw the screen (`SearchContent`, `CharacterCard`, `CharacterDetailScreen`) take plain values and callbacks. Only `SearchScreen` talks to the ViewModel.

### Libraries

| Purpose | Library |
|---|---|
| UI | Jetpack Compose, Material 3 |
| Networking | Retrofit, OkHttp |
| JSON | kotlinx.serialization |
| Paging | Paging 3 |
| Images | Coil 3 |
| State | Lifecycle ViewModel, Kotlin coroutines and Flow |

### Dependency injection

Dependencies are wired by hand in `AppContainer`, which `RickAndMortyApp` owns. This follows Google's manual DI guide. Every class gets its dependencies through its constructor, which is why the tests can pass in fakes, and why moving to Hilt later would mostly mean adding annotations.

## Error handling

| Situation | What the user sees |
|---|---|
| No matches | "No characters match" with the search text. The API returns HTTP 404 for this, and the paging source turns it into an empty page |
| Network or server error on the first page | An error message with a Retry button |
| Error while loading a later page | A Retry button at the end of the grid |
| HTTP 429 (too many requests) | Nothing visible. `RateLimitInterceptor` pauses all requests, waits as long as `Retry-After` says (or backs off 1 s, 2 s, 4 s), and retries up to 3 times |
| An image fails to load | A broken-image icon. Retry reloads failed images too |
| Unexpected status or unparseable date | Status shows as Unknown, and the raw date text is shown |

## Threading and memory

- Network calls are `suspend` functions. Retrofit runs them on OkHttp's thread pool, and Paging and Coil load off the main thread.
- No `Context` or view is held by anything long-lived. App-wide objects live in the `Application`, and screen state lives in the ViewModel.
- State is collected with `collectAsStateWithLifecycle`, so collection stops while the app is in the background.

## Tests

19 JVM unit tests, with no emulator needed:

- `CharacterPagingSourceTest`: page keys, the 404 cases on first and later pages, and each error type
- `SearchViewModelTest`: debounce, trimming, blank input, replacing results, clearing the search and opening the detail
- `CharacterDtosTest` and `CharacterMapperTest`: JSON parsing with unknown fields, and the status mapping
- `FormatCreatedDateTest`: date formatting, time zones and the fallback

The tests use a hand-written fake API, `kotlinx-coroutines-test` for virtual time, and `paging-testing`.

## Known limitations

- The detail screen opens through ViewModel state, not Navigation Compose. That's enough for two screens, but deep links aren't supported.
- The search text and the open detail don't survive Android killing the app in the background. `SavedStateHandle` would fix the search text.
- Offline, only searches done before are available. New searches need the network.
- There are no Compose UI tests yet, and `RateLimitInterceptor` has no unit tests.
