# PT-3 Planner App

Native Android study planner for Class 10 PT-3 (and pre-board) preparation.
Kotlin + Jetpack Compose. **No WebView anywhere.**

- Package: `com.delta.pt3` · App name: **PT-3 Planner**
- Current version: **1.9** (versionCode 10)
- Min SDK 26, target/compile SDK 34, Compose BOM 2024.09.00
- Permissions: `INTERNET` + `ACCESS_NETWORK_STATE` + `POST_NOTIFICATIONS` only.
  No AccessibilityService.

## What it does

- Login with the same planner password as glaxfy.in, syncs with
  `planner-api.php` on glaxfy.in (login / load / save) via OkHttp.
  UI focuses on the 22 PT-3 chapters; the shared state still holds all
  107 chapters and every save sends the complete state back.
- Home: today's full checklist first (STEP 0), XP / Level / streak,
  Daily Challenge, quests + goal ring + chest.
- Syllabus: PT-3 chapters with search + status filter,
  +1 Lecture / +Rev / Done (+30 XP) / Undo.
- PT-3 Revision: exam countdown, day-wise revision plan, practice plan
  (Maths speed + Hindi writing, Mistake Notebook) — practice ticks give
  NO XP and stay on the phone only.
- Journey map, celebrations, local notifications, motivation quotes/badges.
- `BUILD.md` has the full version-by-version changelog (v1.0–v1.9).

## Build

```bash
./gradlew assembleDebug
```

Open in Android Studio (Kotlin 2.0.21, AGP 8.5.2) or build from the
command line with JDK 17 + Android SDK 34.

## Notes for contributors

- **Do not replace the `data/` layer.** It implements the real
  `planner-api.php` contract (password-only login, `{"state": ...}` saves,
  integer task ids, `lecturesTotal`/`status` chapters, idempotent XP event
  ids). AI-generated replacements have broken this contract repeatedly —
  see `BUILD.md` v1.4 / v1.5 / v1.9 for the exact breaks. New screens go
  through the adapter `ui/PlannerViewModel.kt`, backed by `data/`.
- **No secrets in this repo.** No password, API key or token is stored in
  code. Login is password-only at runtime; the session cookie is kept in
  SharedPreferences on the device.
- `debug.keystore` is the standard Android **debug** keystore (default
  `android`/`android` credentials), kept on purpose: it pins the signing
  certificate so new builds install over v1.9 in place. It is NOT a
  release key — never use it for a Play Store release.
- `local.properties` (SDK path) is machine-specific and not committed.
