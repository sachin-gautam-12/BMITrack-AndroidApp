# BMITrack

A production-quality BMI & multi-user health tracking Android application, built for the **IV Innovations Private Limited (Kundli – Sonipat)** assignment.

BMITrack lets a single authenticated account manage multiple people (e.g. yourself, a parent, a sibling), track each person's weight over time, and see an automatically calculated BMI and category for every profile — with a clean, modern, Material 3 interface.

---

## 1. Project Overview

BMITrack solves the assignment's brief end-to-end:

- Sign in with **Google** or **email/password**, with **password reset**.
- Enter weight (KG/LBS), height (CM/Inches) and gender, with full input validation.
- BMI is calculated automatically using the standard formula and unit conversions, and displayed with its category (Underweight / Normal / Overweight / Obese).
- Update height/weight at any time from Settings — BMI, the dashboard, and the graph all update immediately.
- A **7-day weight history graph** plots real logged data (never fabricated).
- **Multi-user support**: add, edit, delete, and switch between multiple profiles under one account, each with completely isolated BMI/weight data.
- Authentication state **persists** across app restarts.
- Works offline using a local Room cache, syncing to Firebase Firestore when connectivity returns.

---

## 2. Features

### Mandatory
- [x] Google Sign-In (Firebase Authentication)
- [x] Email/password account creation
- [x] Email/password login
- [x] Password reset via email
- [x] User details form (weight, height, gender) with strong validation
- [x] BMI calculation with unit conversion (KG/LBS, CM/Inches)
- [x] BMI category display
- [x] Professional, modern Material 3 UI

### Added Advantage
- [x] Settings screen to update weight/height/gender/name at any time
- [x] BMI auto-updates on any change
- [x] 7-day weight history graph (custom Compose canvas chart)
- [x] Multi-user profiles: add / edit / delete / switch
- [x] Room local storage (offline-first reads)
- [x] Offline support with graceful degradation

### Bonus
- [x] Authentication persistence (splash screen checks Firebase session)
- [x] Custom-built chart (no fragile third-party chart dependency)
- [x] Comprehensive error handling (network, Firebase, validation, empty states)
- [x] Loading / empty / error states on every major screen
- [x] Reusable BMI + validation + unit-conversion use cases (no duplicated logic)
- [x] Unit tests for BMI math, validation, and unit conversion

---

## 3. Technology Stack

| Layer | Technology |
|---|---|
| Language | Kotlin |
| UI | Jetpack Compose + Material 3 |
| Architecture | MVVM + Clean Architecture (data / domain / presentation) |
| Auth | Firebase Authentication (Google + Email/Password) |
| Cloud data | Cloud Firestore |
| Local/offline data | Room |
| Async | Kotlin Coroutines + StateFlow |
| Navigation | Navigation Compose |
| Chart | Custom Compose `Canvas`-based line chart (no external chart library needed — avoids version-compatibility issues) |
| Build | Gradle Kotlin DSL |
| DI | Lightweight manual `AppContainer` service locator |

---

## 4. Architecture

```text
data/
  local/         Room entities, DAOs, AppDatabase (offline cache / source of truth for UI reads)
  remote/        FirebaseAuthDataSource, FirestoreDataSource, DTOs
  repository/    Repository implementations that combine local + remote, and mappers

domain/
  model/         Pure Kotlin domain models (UserProfile, WeightRecord, BmiCategory, ...)
  repository/    Repository interfaces (contracts consumed by ViewModels)
  usecase/       CalculateBmiUseCase, UnitConversionUseCase, Validators — the single
                 source of truth for BMI math / validation, used everywhere

presentation/
  auth/          Login, Register, Forgot Password (screen + ViewModel per feature)
  onboarding/    First-time user details collection
  home/          Dashboard
  history/       Weight history + 7-day graph
  users/         Profiles list, Add/Edit profile
  settings/      Account & profile settings
  splash/        Auth-state check on startup
  components/    Reusable UI: BmiScoreCard, WeightHistoryChart, ProfileCard, buttons, states
  theme/         Material 3 color scheme, typography

navigation/      Screen routes + NavHost graph
di/              AppContainer — manual dependency graph
utils/           IdGenerator, DateFormatter, GenericViewModelFactory, Constants
```

**Data flow:** the UI always reads from Room (`ProfileRepository`/`WeightRepository` expose `Flow`s backed by Room DAOs), so screens render instantly with cached data even offline. Writes go to Room first, then to Firestore; if the Firestore write fails, the local write still succeeds and the UI surfaces a soft "couldn't sync" message rather than blocking the user. On login/splash the app pulls the latest Firestore data into Room (`syncFromCloud`).

**Why no Hilt/Koin?** For a project this size, a single `AppContainer` class (see `di/AppContainer.kt`) keeps the whole dependency graph readable in one file with zero annotation-processing overhead. It is trivial to swap in Hilt if the project grows.

---

## 5. BMI Calculation Logic

All BMI math lives in **`domain/usecase/CalculateBmiUseCase.kt`** and **`UnitConversionUseCase.kt`** — no screen or ViewModel re-implements this logic.

```text
BMI = weight(kg) / height(m)^2

kg  = lbs × 0.45359237
m   = inches × 0.0254
m   = cm / 100
```

Categories (standard WHO adult ranges):

| BMI | Category |
|---|---|
| < 18.5 | Underweight |
| 18.5 – 24.9 | Normal weight |
| 25.0 – 29.9 | Overweight |
| ≥ 30.0 | Obese |

The app always shows a disclaimer ("not a medical diagnosis") next to the BMI card.

---

## 6. Firebase Setup

To run this project with a real Firebase backend:

1. Go to the [Firebase Console](https://console.firebase.google.com/) and create a new project.
2. **Add an Android app** to the project with package name `com.ivinnovations.bmitrack`.
3. Download the generated **`google-services.json`** and place it in `app/google-services.json` (this file is intentionally **not** committed — it contains your project's config, not a secret, but should still stay out of public repos per your org's policy).
4. In **Authentication → Sign-in method**, enable:
   - **Email/Password**
   - **Google**
5. In **Firestore Database**, create a database (start in production mode) and paste the contents of `firestore.rules` (included in this repo) into the Rules tab, then publish.
6. For Google Sign-In, copy the **Web client ID** (Authentication → Sign-in method → Google → Web SDK configuration) into `app/src/main/res/values/strings.xml`, replacing `REPLACE_WITH_FIREBASE_WEB_CLIENT_ID`.
7. Add your debug (and release) **SHA-1 / SHA-256** fingerprints under Project Settings → Your apps, so Google Sign-In works:
   ```
   ./gradlew signingReport
   ```
8. Re-download `google-services.json` after adding the fingerprints if Google Sign-In was configured after the first download.

No credentials, API keys, or `google-services.json` are hardcoded or committed in this repository.

---

## 7. Build Instructions

```text
1. Clone / unzip the project
2. Open in Android Studio (latest stable, e.g. Ladybug or newer)
3. Let Gradle sync (it will fail until google-services.json is added — see Firebase Setup)
4. Add app/google-services.json and the Web Client ID as described above
5. Run on an emulator or device (minSdk 24 / Android 7.0+)
```

Command line:

```bash
./gradlew assembleDebug
```

Unit tests:

```bash
./gradlew testDebugUnitTest
```

---

## 8. How to Use

1. **Register** with email/password, or **sign in with Google**.
2. Complete the **onboarding** step with your name, weight, height, and gender.
3. Land on the **Dashboard**: see your BMI, category, current weight/height, and 7-day graph.
4. Go to **History** to log a new weight entry — the graph and BMI update instantly.
5. Go to **Profiles → Add User** to create a second profile (e.g. a family member).
6. Tap any profile card to **switch** the active profile — the whole dashboard updates to show that person's data.
7. Use **Settings** to update your name/weight/height/gender/units, or to **log out**.
8. Close and reopen the app — you stay signed in (authentication persistence).

---

## 9. Testing

Unit tests cover the areas the assignment calls out explicitly:

- **BMI**: KG+CM, converted LBS+Inches, different heights/weights, all four category boundaries.
- **Validation**: empty/invalid weight, empty/invalid height, invalid email, password mismatch, weak password.
- **Unit conversion**: lbs↔kg, inches↔cm round-trips.

Run them with:

```bash
./gradlew testDebugUnitTest
```

Multi-user behavior (create/switch/update/delete profile, correct data isolation) is verified manually via the demo flow below and is straightforward to extend with instrumented UI tests using the same ViewModels.

---

## 10. Assumptions

Since the brief allows "reasonable professional assumptions" where ambiguous, this project assumes:

- **Weight/height are stored canonically in kg/cm** regardless of the unit the user prefers to view/enter in, so BMI math never has to guess a profile's unit at read time.
- **One selected/"active" profile per account at a time** (persisted via DataStore), rather than showing all profiles simultaneously on the dashboard — this matches the wireframes in the brief ("Current Profile" on the dashboard, with a separate Profiles screen for switching).
- **7-day graph** shows only the last 7 calendar days of *actual* logged entries; if a day has no entry, no point is fabricated for it (per the "no fake data" requirement).
- **Weight updates from Settings also create a history record** (only when the weight value actually changed), consistent with "every weight update should create a historical record."
- **No Hilt/Koin dependency injection** — a manual `AppContainer` was used instead to keep the dependency graph simple and avoid annotation-processor fragility in a from-scratch build; swapping to Hilt later is straightforward given the existing repository interfaces.
- **Chart is hand-drawn with Compose `Canvas`** rather than a third-party charting library, to avoid pulling in a dependency with version-compatibility risk for a takehome assignment, while still meeting "customized charts for better visualization."
- Regarding the conflicting deadlines in the brief ("20 August 2026, 11:59 PM" vs. "Early submission Before 16 Oct"), **20 August 2026, 11:59 PM is treated as the binding deadline**, since the "Before 16 Oct" note is listed as a bonus/early-submission incentive rather than the primary due date.

---

## 11. Demo Video Flow (2–3 minutes)

1. Launch app → splash → login screen
2. Register a new account (or sign in with Google)
3. Complete onboarding (name, weight, height, gender)
4. Show the dashboard: BMI card, category, weight/height, empty graph
5. Go to History → log a weight entry → show updated BMI + graph
6. Go to Profiles → Add a second user (e.g. "Mom")
7. Switch to the second profile → show separate BMI/weight/history
8. Open Settings → change weight unit / update weight → show BMI update
9. Logout → relaunch app → confirm it returns to Login (not auto-restored, since signed out)
10. Sign back in → confirm dashboard restores instantly (auth persistence)

---

## 12. Security Notes

- No secrets, passwords, or API keys are hardcoded anywhere in source.
- `google-services.json` is excluded from version control (add your own; see Firebase Setup).
- Firestore rules (`firestore.rules`) restrict every read/write to the authenticated user's own `users/{uid}` subtree.
- Firebase exceptions are mapped to friendly, generic messages (`FirebaseAuthDataSource.mapAuthError`) — raw exception text is never shown to the user.

---

**IV Innovations Private Limited – Kundli, Sonipat**
Submission deadline: **20 August 2026, 11:59 PM**
