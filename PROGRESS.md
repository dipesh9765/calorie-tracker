# PROGRESS: calorie-tracker overhaul

## Baseline (audited 2026-10-27)
- Builds: `./gradlew testDebugUnitTest assembleDebug` OK on JDK 17 / Android SDK (set `sdk.dir` in the untracked `local.properties`).
- 79 JVM unit tests pass. No UI tests, no coverage report, no static analysis (ktlint/detekt), 37 Android lint warnings (mostly outdated deps).
- 89 tracked files, ~6,000 lines of Kotlin. Stack: Kotlin 2.0, Compose (BOM 2024.06), Room 2.6.1 + KSP, WorkManager, OkHttp + Gson, four LLM adapters (Gemini, OpenAI, Claude, DeepSeek).

## Findings (what a Google/Amazon/Microsoft interviewer would notice)
1. **Architecture is advertised but not wired.** README claims Clean Architecture; `MainActivity.kt` (495 lines) builds repositories, holds profile state and does the logging flow inline. `HomeViewModel` + use cases exist but are unused; `IUserProfileRepository` has no production implementation. No DI.
2. **Secrets at rest.** AI provider API keys sit in plain `SharedPreferences` (`PreferencesRepository`). Should be encrypted with a Keystore-backed key.
3. **Release pipeline is unsafe.** CI publishes a GitHub release tagged `v1.0.0` on every push to main; uses system `gradle` instead of the wrapper; no lint/static analysis step; `isMinifyEnabled = false` and `proguard-rules.pro` is referenced but not in the repo; signing secrets only partially documented.
4. **Stale/incorrect docs.** `BUGS_AND_MISSING_FEATURES.md` references a local `d:\...` path and mixes fixed and outdated items; README says "Android SDK 35 target" but `targetSdk = 34`, mentions a LICENSE file that does not exist, and the CI release text names a person.
5. **Known functional gaps** (still to verify against current code): `weeklySummaries` memo keyed only on `allMeals.size`; hardcoded 2,300 kcal / 180 g strings in Analytics/History/Profile/Home; creatine toggle not persisted; no water tracking UI.
6. **Testing gaps:** no tests for ViewModels, repositories against Room (in-memory), or UI; network adapters tested but no contract tests with a fake server (MockWebServer).
7. **Android hygiene:** `Theme.Material.NoActionBar` (framework theme) rather than a Compose/Material3 theme in the manifest; missing `dataExtractionRules`; launcher icon lint issues; outdated dependency versions.

## Plan
- [x] A. Tooling: LICENSE, proguard rules, R8 minify on release, targetSdk 35, ktlint/spotless + detekt, Android lint baseline, Kover coverage, CI using the wrapper with lint/test/coverage, safe tag-based release workflow
- [x] B. Architecture: Hilt (or manual DI container) + `HomeViewModel` bound to `HomeScreen`; `PreferencesRepository` implements `IUserProfileRepository`; shrink `MainActivity` to a thin host; navigation graph
- [x] C. Security: Keystore-backed encrypted storage for API keys (with migration from existing plain prefs), network security config, redact keys in logs
- [x] D. Functional gaps: fix cache invalidation, remove hardcoded targets, persist creatine, add water tracking
- [x] E. Tests: ViewModel tests (turbine), Room in-memory tests, MockWebServer adapter contract tests, Compose UI tests for key screens; coverage gate
- [x] F. Docs: README rewrite (screenshots, architecture diagram, setup, privacy), ARCHITECTURE.md, ADRs, SECURITY/PRIVACY, CHANGELOG, remove stale bug doc into issues/CHANGELOG
- [x] G. Resume bullets into `../RESUME_BULLETS.md`

## Decisions log
- Branch `overhaul/v1`. Nothing pushed without approval.
- Keep user-visible behaviour; any behaviour change is logged here.

## Log
- A: Gradle 8.13, AGP 8.13, Kotlin 2.0.21, compile SDK 36 / target 35, AndroidX bumped to AGP-8.13-compatible versions (newest AndroidX needs AGP 9 + compileSdk 37, deliberately skipped). R8 minify + shrink resources on release (6.5 MB unsigned APK) with keep rules for Gson-reflected models. Spotless (ktfmt) applied repo-wide, detekt with a baseline of 158 existing findings to burn down in B/D, Kover (line coverage gate 25%, UI/generated excluded), lint is clean with documented ignores. CI uses the wrapper and runs format, detekt, lint, tests + coverage, builds; release workflow only runs on `v*` tags and signs only if secrets exist. Fixed real lint findings (obsolete SDK check, boxed float state, KTX prefs, missing data-extraction rules).
- Not verified on a device: the minified release APK has been built but not run. Do a smoke test before distributing it.
- B: Hilt DI (`di/AppModule`, `RepositoryModule`, `@HiltAndroidApp`, `@HiltViewModel`s, `@HiltWorker`). `MainActivity` 492 -> 21 lines (+286 in `ui/AppRoot.kt`); UI root in `ui/AppRoot.kt` with data-driven bottom nav. New ViewModels: `HomeViewModel`, `HistoryViewModel`, `ProfileViewModel`, `MemoryViewModel` (+ chat VM injected) exposing immutable UI state and one-shot `UiEffect`s. Removed the duplicate models (`MealEntry`, `DailySummary`) and the `AiRepository` wrapper; the AI "create vs update" decision now lives in `LogMealWithAiUseCase` (tested). `IUserProfileRepository` is a real `StateFlow`-backed implementation (replaces the `profileVersion` hack). Injectable `Clock` for all date logic. Provider/key/model selection lives once on `UserProfile`.
- D (partly done while restructuring): creatine and water are persisted in a new `daily_logs` table (Room v4, migration 3->4, schema export on), analytics reads creatine/water from it instead of hardcoding `true`, macro targets are derived from the calorie/protein targets instead of the fixed 240 g / 65 g, the history dialog uses real summaries, water card added to Today. Still to do in D: verify remaining hardcoded strings, bug doc cleanup.
- Verification limits: no emulator/device on this machine, so nothing has been run on Android yet. The Hilt graph is validated at compile time and the JVM suite passes; runtime checks come from Robolectric tests in step E.
- C: API keys are now encrypted at rest (AES-256-GCM, key in the Android Keystore, random IV, authenticated; tampered or foreign tokens are rejected). `UserProfileRepository` stores the profile JSON with keys blanked and each key as its own encrypted entry; legacy plain-text profiles migrate on first read; an undecryptable key becomes blank instead of crashing; a broken Keystore surfaces as `SecureStorageException` with a user message. `UserProfile.toString()` redacts keys. Cleartext traffic explicitly disabled. 17 new tests (cipher, repository, migration, failure modes). Not verified on a real device Keystore.
- D/E (adapters + static analysis): made the provider base URLs injectable and pinned each provider's wire contract with 13 MockWebServer tests (path, auth header, model default, key never in URL, error unwrapping, empty/malformed bodies, timeout, Gemini 404 fallback), then collapsed the four duplicated `parseMeal` implementations onto shared helpers (`postJson`, `MealResponseSchema`, typed `ProviderResponseException`): 891 -> 741 lines in the adapter package, behaviour unchanged (all tests green). `AiNutritionRepositoryImpl.parseMealText` 111 lines/complexity 25 -> small functions; prompts moved to `MealPrompts`; clock injected. CSV export neutralises spreadsheet formulas; exporter and repositories catch specific exceptions. detekt baseline 158 -> 4 entries.
- E: 149 JVM tests (from 79), 0 failing. ViewModel tests (Home, History, Profile, Memory) with Turbine and fakes; real Room DAO tests and v1->v4 / v3->v4 migration tests on SQLite via Robolectric; a Robolectric smoke test that launches the real `MainActivity` with the real Hilt graph, opens every tab and taps the water shortcut (this is the runtime check for the DI wiring that was missing on this machine without an emulator). Line coverage of non-UI code 71.6%, gate raised to 60%. Removed a tautological test that re-implemented production logic and a mislabeled duplicate mapper test. Jetifier removed.
- Limits: still no instrumented tests (no emulator here), so Keystore, camera/photo picker, notifications permission and WorkManager scheduling are exercised only up to what Robolectric emulates.
- F: README rewritten (architecture diagram, quality table, accurate commands, limitations), ARCHITECTURE.md with Mermaid diagrams, 4 ADRs, SECURITY.md, PRIVACY.md, CONTRIBUTING.md, CHANGELOG.md. The stale `BUGS_AND_MISSING_FEATURES.md` is removed (every item is fixed or recorded in the CHANGELOG/README limitations); the old HTML mock-up moved to `docs/design/ui-preview.html`.
- Not possible here: screenshots/GIF (no emulator). Capture a few on a device and add them under `docs/screenshots` and to the README.

## Open items for the user
- Run the debug APK on a real device once (Keystore, camera, notifications, WorkManager) and smoke-test the minified release APK before distributing it.
- Add device screenshots to the README.
- Add the four signing secrets in GitHub if you want signed release APKs.
- Merged to main in PR #2 (branch overhaul/v1).
