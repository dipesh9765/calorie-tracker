# Changelog

## Unreleased

### Changed
- The app now uses the Tiffin design: deep-green surfaces with a turmeric accent, in light and dark (Profile > Appearance: System, Light or Dark). Today opens on a plate that fills by protein, carbs and fat, with water pips and a creatine switch; Analytics answers three questions (protein, calories against plan, weight); Logs expand day by day; the Dietitian tab has Chat, Profile setup and Memory views.
- The dietitian offers tap-to-answer options for short questions (sex, goal, training days, and so on). A new user with an API key is interviewed as soon as they open the Dietitian tab.
- Meals can be logged from a photo on Today as well as in the Dietitian tab.
- Re-profiling: a "Re-profile with your dietitian" button at the top of Profile, and a banner in the Dietitian tab when your last weigh-in is two weeks old or missing.

### Fixed
- API keys could not be saved on real devices: the Android Keystore refuses a caller-supplied encryption IV, so encrypting any key threw. The cipher now lets the Keystore pick the IV.
- The "add your API key" banner in the Dietitian tab did nothing when tapped; it now opens Profile.

## 1.1.0

### Added
- Profile setup by interview: the dietitian asks a few questions in chat (date of birth, sex, height, weight, goal, activity, diet, allergies, supplements), then proposes calories, protein, carbs, fat and water. Nothing changes until you tap Apply. The proposal is checked against the standard formula and calories are never set below the safe minimum.
- Date of birth replaces age; age is worked out from it. Profiles saved with only an age keep working until a date is picked.
- Carb and fat targets can be stored (from the interview); otherwise they are derived as before. Targets remember whether they came from the formula, the dietitian or you, so a weight update no longer overwrites targets you or the dietitian chose.
- Water tracking on the Today screen with +250 ml / +500 ml shortcuts, and a persistent creatine toggle. Both are stored per day and appear in analytics.
- Carb and fat targets derived from your calorie and protein targets.
- Hilt dependency injection, ViewModels for every screen, and a use case that owns the "create vs update" rule for AI-logged meals.
- API keys are encrypted at rest with an Android Keystore AES-GCM key; older plain-text profiles migrate automatically.
- 149 unit tests (was 79): ViewModels, Room DAOs and migrations, provider wire contracts, encryption, and a boot test of the real Hilt graph. Kover coverage gate.
- ktfmt, detekt, Android Lint and R8 minification in CI; tag-triggered release workflow; LICENSE, ARCHITECTURE, ADRs, SECURITY, PRIVACY.

### Changed
- Default models: Gemini `gemini-3.8-flash` (fallback `gemini-3.6-flash`), OpenAI `gpt-6-luna`, Claude `claude-sonnet-5-5`. A saved model name that still equals an old default is upgraded; names you typed are kept.
- Gradle 8.13, AGP 8.13, Kotlin 2.0.21, compile SDK 36, target SDK 35, AndroidX updated.
- `MainActivity` shrank from ~500 lines to a thin host; navigation and effect handling moved to `AppRoot`.
- The four provider adapters share their HTTP, error and schema code (891 to 741 lines including the new shared schema file; same behaviour, pinned by contract tests).
- One `Meal` model instead of three near-identical types.
- The profile is an observable `StateFlow`, so chat weight updates and profile edits reach every screen without a reload counter.
- The rule that logging the same food twice keeps both entries (only an explicit AI update replaces a meal) now lives in a use case with regression tests.
- Releases are no longer published on every push to `main`.

### Removed
- DeepSeek support. A saved profile that used it moves to Gemini on first launch and its stored key is deleted; add a Gemini, OpenAI or Claude key in Profile.

### Fixed
- Analytics and the history day dialog no longer report creatine as always taken; they read the stored value.
- CSV export can no longer inject spreadsheet formulas from a food name.
