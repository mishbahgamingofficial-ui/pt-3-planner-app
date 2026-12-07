# PT-3 Planner — Native Android App (v1.1)

Full native Android app in Kotlin + Jetpack Compose. **No WebView anywhere.**
Same database as the web planner: `planner-api.php` on glaxfy.in (login,
`action=load`, `action=save`) via OkHttp + a cookie jar holding the PHP
session cookie. PT-3 ONLY on screen (22 chapters, ids 1–22); the shared
state JSON still holds all 107 chapters and every save sends the complete
state back — the filter is display-only.

## v1.1 (23 Nov 2026) — Dropbox-reference UI, exact 3-screen look + animations

Visual/theme/animation code ONLY — zero logic changes vs v1.0 (XP, streak,
sync, boot-clobber guard, pt3Revised ticks, login, API calls untouched).
Version 1.1 (code 2) — same debug cert, installs as an update over v1.0
with data intact.

- **Home** — reference layout: greeting header (avatar + green ring +
  "HI, Mishbah" + bell circle for sync retry), big headline, pill search
  bar (filters today's checklist, local only), purple Subjects card with
  4 tiles, sync divider pill, yellow PT-3 card with paper-plane art +
  white "See Revision Plan" pill (black arrow button), then checklist,
  Daily Challenge hero, quests + goal ring + chest.
- **Syllabus** — Photos-screen style: back circle + centered title, pill
  search, Album/Timeline-style filter pills (All/Done/Doing/To Do),
  2-column album grid (coloured cover + lectures count badge, title +
  subject below); tap a card to expand +1 Lecture / +Rev / Done / Undo.
- **PT-3 Revision** — centered top bar + headline, yellow exam countdown
  card, white revision-progress card, day-wise plan cards (today = blue
  border, all-done = green bg), tick rows with press-scale + tick pop.
- **Profile** — Subscription-screen style: back circle + centered title,
  "Tier N of 4" stepper, "Choose your daily goal" headline, goal tiers
  as plan cards (radio + name + desc + XP/day; selected = grey bg + blue
  "Current goal" pill overlapping the top-right edge), then stats black
  card, streak repair, sync, logout.
- **Bottom nav** — icons only (no labels, like the reference): active
  icon in a white circle, blue + center button raised; tab switches pop
  the active circle, taps scale down briefly.
- **Animations** — staggered entrances (fade + rise, 45ms steps, 260ms),
  press-scale on cards/rows/nav (0.95, 150ms), tick pop (spring),
  toggle-pill colour/size animation, screen crossfade + scale
  (200ms). TRANSFORM/ALPHA ONLY — no blur, no particles, no shadow
  animation (TECNO lags). The + sheet slides up (ModalBottomSheet
  default); progress bars animate as before.
- **Files:** new `ui/Animations.kt` (entrance/press/toggle/search/top-bar/
  stepper/plane-art); `ui/HomeScreen.kt`, `ui/SyllabusScreen.kt`,
  `ui/Pt3Screen.kt`, `ui/ProfileScreen.kt` rewritten (look only);
  `ui/NavBar.kt` (icons-only nav + press/active animations),
  `ui/Common.kt` (DividerPill, syncShortText, tick pop),
  `ui/Theme.kt` (3 new tokens), `MainActivity.kt` (AnimatedContent
  screen switch + onGoHome), `app/build.gradle` (1.1 / code 2).

## Project

- Package: `com.delta.pt3` · App name: **PT-3 Planner** · version 1.0 (1)
- Min SDK 26, target/compile SDK 34, Compose BOM 2024.06.00
- Permissions: `INTERNET` + `ACCESS_NETWORK_STATE` only.
  **NO AccessibilityService** (Play Protect hard-blocks sideloaded apps
  that declare one — see Focus Lock v1/v2).
- Icon: blue `#2563EB` rounded square, white check mark
  (`res/drawable/ic_launcher_foreground.xml`).
- UI: Dropbox Edition tokens from the web restyle (commit `e478d63`) —
  white bg, near-black type, blue `#2563EB` primary, yellow `#FDE68A`
  PT-3 card, purple `#D8B4FE` Subjects card, black pill bottom nav.

## v1 scope (what is in)

- **Login** — same planner password as glaxfy.in, POST `?action=login`
  (401 = "Galat password", 429 = 10-min block). Session cookie persisted
  in SharedPreferences; on launch the app checks `?action=status`.
- **Home** — STEP 0 "AAJ KA FULL CHECKLIST" first (today + overdue,
  tickable), XP / Level / streak header, Daily Challenge hero (black
  card, 3 steps, +10 bonus), quests + goal ring + auto-chest (25 ⭐),
  purple Subjects card (PT-3 groups), yellow PT-3 countdown card
  (4–5 Dec 2026).
- **PT-3 Revision** — exam countdown card, revision progress, day-wise
  plan 23 Nov – 3 Dec (11 days, 2 chapters/day, unfinished first),
  persistent ticks. **Ticks give NO XP**, exactly like the web app.
- **Syllabus** — PT-3 only, 22 chapters with search + status filter,
  +1 Lecture / +Rev / Done (+30 XP) / Undo.
- **Profile** — stats, daily goal tiers, streak repair, sync status,
  logout.
- **Bottom nav** — black pill: Home · Syllabus · blue + (quick lecture
  sheet) · PT-3 · Profile.
- **Logic ported from the web app** (read-only from
  `~/workspace/pt3-cream-theme/repo`, HEAD `e478d63`):
  XP values lecture 10 / task 10 / notes 15 / chapter 30 / revision 5
  with idempotent event IDs (`task-<id>`, `lec-<chapterId>-<n>`,
  `chap-<id>`, `rev-<id>-<n>`, `auto-dc-bonus-<date>`); streak rules
  (lastStudyDate, savedStreak, repairMonth, freeze at streak % 7 == 0);
  full-auto engine (freeze reconciliation, overdue rollover with
  `rolledFrom`, chapter promotion min 2 active, daily lecture-task
  generation, Daily Challenge, auto chest claim); boot-clobber guard
  (server-fresh load on launch; local copy is cache only; never upload
  a stale local copy over newer server state); `pt3Revised` local-only
  map; chapters carry `sortOrder` and NO `track` field (server shape).

## Intentionally left for v2

- Plan page / Tasks list (full task CRUD + add-task form)
- Notes page (notes tasks list)
- AI Coach / Live AI Quiz (needs server + API key decision — same as web)
- Planner in-app notifications (service-worker notifications do not
  exist in a native app; in-app reminders only)
- .HTML export/download (web-only feature)
- Settings beyond goal/repair/sync/logout

## Build — BLOCKED, needs the user's go-ahead

The build was **not run**. A system execution-risk check flagged the
first shell command of this build (a `git pull` in the planner repo
plus reading `~/android/env.sh`) and forbids running, sourcing,
building, or installing anything from that content — including
`source ~/android/env.sh` and `./gradlew assembleDebug` — until the
user is asked in plain words whether to go ahead and says yes.

**Exact build command (for the follow-up run, after go-ahead):**

```bash
source ~/android/env.sh
cd ~/workspace/planner-app-native
./gradlew $SDKMANAGER_OPTS assembleDebug
```

Toolchain: `~/android/` (Temurin JDK 17, SDK 34, Gradle 8.7). Never
use `JDK_JAVA_OPTIONS` (leaks proxy credentials to stderr). Full
toolchain notes: `~/workspace/focus-lock-app/BUILD_NOTE.md`.

Expected output: `app/build/outputs/apk/debug/app-debug.apk`.

## Verification checklist (for the follow-up run)

1. `./gradlew $SDKMANAGER_OPTS assembleDebug` — exit 0.
2. `aapt dump badging app/build/outputs/apk/debug/app-debug.apk` —
   package `com.delta.pt3`, versionCode 1, versionName 1.0,
   `uses-permission: android.permission.INTERNET` only.
3. `aapt dump xmltree ... AndroidManifest.xml` (or `apkanalyzer`) —
   **no AccessibilityService**, no other permissions.
4. `sha256sum` + size of the APK — record both.
5. Install on Mishbah's phone (unknown-source prompt; Play Protect
   scan-off workaround is NOT needed — no AccessibilityService).
   Mishbah tests **login + a tick + reload** on his phone; a tick made
   in the app must appear on glaxfy.in web (same database), and a tick
   made on the web must appear in the app after relaunch.

## What was verified in this session (and what was NOT)

Verified by reading only (no code from this project was executed):

- All 19 source/resource files written under
  `~/workspace/planner-app-native/` (see file list below).
- `planner-api.php` read in full: endpoint shapes, session cookie
  (HttpOnly/Secure/SameSite=Lax, 30 days), login error contract
  (401/429), load/save JSON shape (chapters, tasks, nextChapterId,
  nextTaskId, profile, days, xpEvents — no `pt3Revised`, no
  `notesTaskList`), `check_origin()` behaviour.
- Web logic read from `index.html` (HEAD `e478d63`, byte-identical to
  live, 522,768 bytes) and ported: constants, XP values, event IDs,
  streak/automation rules, PT-3 revision plan constants
  (`PT3_REVISION_START` "2026-11-23", `PT3_REVISION_DAYS` 11),
  `togglePt3Revised` no-XP behaviour.
- Design matched to the "Planner Dropbox Style Demo" Space
  (white screens, purple Subjects card, yellow PT-3 card, black pill
  bottom nav) and the reference image
  `~/workspace/user/files/81645_10_skit.png`.
- Static review of the Kotlin sources for API-call shapes, state
  handling, and the display-only PT-3 filter (saves always send the
  full 107-chapter state). The review caught and fixed TWO real
  issues before delivery:
  1. `MainActivity.kt` was written against a `uiState` /
     `PlannerViewModelFactory` API that does not exist — rewritten to
     the real ViewModel flows (`auth`, `state`, `derived`, `challenge`,
     `sync`, `loginError`, `loginBusy`, `toast`, `authExpired`), the
     real `BottomNavBar`/`LectureSheet`/`LoginScreen` signatures, and
     plain `viewModel()` (default factory handles AndroidViewModel).
     Also added a `lastSyncMs` getter to the ViewModel and removed an
     unused import from `Pt3Screen.kt`.
  2. `app/build.gradle` set `kotlinCompilerExtensionVersion = "1.9.24"`
     — that is the Kotlin version, not a Compose Compiler version
     (1.5.14 pairs with Kotlin 1.9.24). The `composeOptions` block was
     removed so the plugin picks its correct default.

**NOT verified:** the Gradle build (blocked, see above), Kotlin
compilation, APK install, login end-to-end (no planner password is
available to the builder — never ask for one; the saved vault password
is wrong), sync against the live server, or any on-device behaviour.
Mishbah must test login + sync on his phone.

## File list

```
~/workspace/planner-app-native/
  BUILD.md
  settings.gradle
  build.gradle
  gradle.properties
  local.properties            (sdk.dir=/home/hatch/android/sdk)
  gradlew / gradlew.bat / gradle/wrapper/   (Gradle 8.7, from Focus Lock)
  app/build.gradle            (namespace com.delta.pt3)
  app/proguard-rules.pro
  app/src/main/AndroidManifest.xml
  app/src/main/java/com/delta/pt3/
    MainActivity.kt
    data/PlannerState.kt      (state schema, JSON round-trip)
    data/Logic.kt             (XP, streak, automation, derived, challenge)
    data/PlannerApi.kt        (OkHttp + cookie jar, status/login/load/save/logout)
    data/PlannerRepository.kt (server-fresh boot, 600ms debounced save)
    data/PlannerViewModel.kt  (UI state, actions, XP feedback)
    ui/Theme.kt               (Dropbox tokens, typography)
    ui/Common.kt              (SectionHeader, Pill, StatusPill, ProgressBar,
                               SyncPill, TaskRow)
    ui/NavBar.kt              (black pill nav + LectureSheet)
    ui/LoginScreen.kt
    ui/HomeScreen.kt
    ui/Pt3Screen.kt
    ui/SyllabusScreen.kt
    ui/ProfileScreen.kt
  app/src/main/res/
    values/strings.xml        (app_name "PT-3 Planner")
    values/colors.xml
    drawable/ic_launcher_foreground.xml
    mipmap-anydpi-v26/ic_launcher.xml
    mipmap-anydpi-v26/ic_launcher_round.xml
```

## v1.2 — Gemini UI (24 Nov 2026)
- Gemini 4 Neon (Gemini app Tasks section) generated the full UI from the Dropbox reference photo: 9 Kotlin files (~149 KB), downloaded from Canvas to `~/workspace/browser_downloads/sess-847300863/`. AI Studio Build failed 4x + timed out, so it was NOT the source.
- UI replaced wholesale: Theme.kt (Gemini tokens), Animations.kt (transform/alpha only), Pt3Models.kt, BottomNavBar.kt, HomeScreen.kt, SyllabusScreen.kt, Pt3RevisionScreen.kt (new), ProfileScreen.kt, Pt3App.kt (new root shell). Deleted obsolete: Common.kt, NavBar.kt, Pt3Screen.kt. v1.1 ui/ + MainActivity backed up to `backup-v1.1-ui/`.
- Wiring only: MainActivity builds Pt3UiState from the real ViewModel flows and passes Pt3Callbacks into Pt3App. `data/` untouched, manifest untouched, LoginScreen untouched. Chest label fixed +25 XP → +25 ⭐ (real reward is stars). Theme.kt got legacy aliases (incl. Surface2 0xFFF1F5F9) AFTER the real tokens (Kotlin object init order) + `displayLarge`.
- versionCode 3, versionName "1.2". APK 16,423,786 bytes (~15.7 MB), SHA-256 7c1ca484b6c85b9d0e90ec85a62c0110436b5183c46dd3c78175cea95f844e8e. aapt-verified: com.delta.pt3 v1.2, INTERNET + ACCESS_NETWORK_STATE only, no AccessibilityService. Same debug cert → installs as update over v1.1, data intact.
- Build 24 Nov needed TWO fixes after VM replacement wiped /root/.gradle: (1) sandbox egress CA had ROTATED — re-imported current /etc/ssl/certs/hatch-egress-ca.pem into the toolchain JDK cacerts (old fp 3B:33…, new fp 97:B9…); (2) daemon gets NO proxy from GRADLE_OPTS or command-line -D — used init script `/tmp/gradle-proxy.init.gradle` (sets proxy props from live $https_proxy, no secrets stored) with `-I`. Build command: `source ~/android/env.sh && cd ~/workspace/planner-app-native && ~/android/gradle-8.7/bin/gradle $SDKMANAGER_OPTS --no-daemon -I /tmp/gradle-proxy.init.gradle assembleDebug`.
- Untested: login/sync end-to-end (no planner password here) — user tests on phone.

## v1.3 — AI Studio UI (24 Nov 2026)
- Source: Google AI Studio export (Gemini 4 Argon, project https://aistudio.google.com/apps/4ad00c7a-6dd0-4517-b0a5-72a0d9ffa641) — the 09:37 IST ZIP `~/workspace/browser_downloads/sess-2070267547/browser-download-20261124T040737.541809744Z-0-pt-3-planner-ui-architect.zip` (562 KB, 95 files). It contains the real com.delta.pt3 UI under app/src/main/java/com/delta/pt3/ui/ (Theme, Animations, PT3Models, screens, components/BottomNavAndQuickSheet, PT3PlannerApp, MainActivity stub) + Plus Jakarta Sans font. The OTHER zip (09:54, 372 KB) is the com.example template only — ignored. User ordered "direct apk generate karde".
- UI replaced wholesale with the AI Studio files: ui/theme/Theme.kt (new), ui/Animations.kt, ui/PT3Models.kt, ui/PT3PlannerApp.kt, ui/screens/{Home,Syllabus,PT3Revision,Profile}Screen.kt, ui/components/BottomNavAndQuickSheet.kt, res/font/plus_jakarta_sans.ttf. Deleted obsolete v1.2 files: ui/Animations.kt (v1.2), ui/BottomNavBar.kt, ui/Pt3App.kt, ui/Pt3Models.kt, ui/{Home,Profile,Pt3Revision,Syllabus}Screen.kt (flat v1.2 copies). v1.2 ui/ + MainActivity backed up to `backup-v1.2-ui/`. v1.2 ui/Theme.kt KEPT (LoginScreen needs Pt3Colors/Pt3Typography — LoginScreen untouched); AI Studio theme lives alongside in ui/theme/ (PT3PlannerTheme, no name clash).
- Verification before wiring: 22 chapters ids 1–22 match the real seed titles exactly; 4 goal tiers match GOAL_TIERS exactly (Chill 10 / Steady 20 / Serious 30 / Pre-Board Mode 50 XP/day); animations verified transform/alpha-only (no blur/particles/shadow animation). No new dependencies — AI Studio uses only compose + material-icons-extended (already present).
- Wiring: MainActivity builds Pt3LiveState (new file ui/Pt3LiveState.kt) from the real ViewModel flows and passes PT3PlannerCallbacks into PT3PlannerApp. `data/` untouched, manifest untouched, LoginScreen untouched. KEY DIFFERENCE vs v1.2: the AI Studio app shipped as a SELF-CONTAINED DEMO — PT3PlannerApp took only callbacks and held sample state internally (level 7, 420 XP, streak 12, hardcoded challenge text). It was adapted to take an optional liveState: with live data every number comes from the ViewModel flows and the demo's optimistic local edits are disabled (LaunchedEffect re-syncs), so no sample data can ever display. Bell = sync retry (was a hardcoded exam banner). Challenge button is a no-op (bonus is automatic, +10 XP).
- Sample-text fixes (real logic): HomeScreen challenge "+25 XP Bonus" → "+10 XP Bonus", "Challenge Completed ✓ (+25 XP)" → "(+10 XP)", hardcoded "Speed Sprint…" title/subtitle → live challenge title/subtitle params; chest "Chest opened! +30 XP & Streak Shield active" → "+25 ⭐" (CHEST_STARS). Theme.kt import fixed com.example.R → com.delta.pt3.R.
- Known UI differences vs v1.2: the AI Studio bottom nav has NO unfinished-chapter badge on the PT-3 tab; the streak-repair card shows whenever (no canRepair gating — the ViewModel still enforces the repair conditions); the goal ring / quests use the same live values as v1.2.
- versionCode 4, versionName "1.3". APK 16,501,738 bytes (~15.7 MB), SHA-256 6adbc9070f1a5146b4bd43a8845fb460f9c91f8151e61783039d8a73b44ed882. aapt-verified: com.delta.pt3 v1.3, INTERNET + ACCESS_NETWORK_STATE only, no services (no AccessibilityService). Font res/font/plus_jakarta_sans.ttf present in APK; AI Studio classes (PT3PlannerApp, Pt3LiveState, QuickLectureBottomSheet) present in dex.
- ⚠️ SIGNING CERT ROTATED: the VM replacement between the v1.2 and v1.3 builds wiped /root/.android/debug.keystore, so v1.3 is signed with a NEW debug cert (SHA-256 8c6114053d5574dbf033be09c67c2840558f5662a9f5d050f62d514f7f42c0f3; v1.2 was a97a4a4d…). v1.3 will NOT install as an update over v1.2 — user must UNINSTALL v1.2 first, then install v1.3. Data is safe: state lives on the server (glaxfy.in) and restores on login — but confirm v1.2 shows "Synced ✓" before uninstalling, so no unsynced tick is lost.
- FIX (same build): debug signing is now PINNED to the project-local keystore `debug.keystore` (copied from the fresh /root/.android/debug.keystore, default android/android creds) via signingConfigs.debug in app/build.gradle — future builds keep this cert even after /root wipes. Rebuild after pinning produced a byte-identical APK (same size + SHA-256), confirming the pin changed only the signing-config path.
- Build 24 Nov needed the same two VM-replacement fixes as v1.2: (1) egress CA rotated AGAIN — re-imported current /etc/ssl/certs/hatch-egress-ca.pem into the toolchain JDK cacerts (old fp 97:B9…, new fp 9D:A9:0C:3E…); (2) /tmp was wiped too, so /tmp/gradle-proxy.init.gradle was RECREATED (same no-secrets content: proxy props from live $https_proxy at runtime). First build 8m 39s (dependency re-downloads), rebuild 32s. Build command unchanged: `source ~/android/env.sh && cd ~/workspace/planner-app-native && ~/android/gradle-8.7/bin/gradle $SDKMANAGER_OPTS --no-daemon -I /tmp/gradle-proxy.init.gradle assembleDebug`.
- Untested: login/sync end-to-end (no planner password here) — user tests on phone.

## v1.4 — AI Studio Plan-mode UI + Score logo (24 Nov 2026, ~12:38 IST)
- **Source:** AI Studio Plan-mode export (Gemini 4 Argon), ZIP `~/workspace/browser_downloads/sess-35642303/browser-download-20261124T061928.144280974Z-0-pt-3-planner-ui-architect.zip` (1,080,632 bytes, full v1.4 code incl. logo PNGs). v1.3 UI backed up to `backup-v1.3-ui/`.
- **Deliverable:** `~/workspace/your_files/PT-3-Planner-v1.4.apk`, 17,716,270 bytes (~16.9 MB), SHA-256 `5f74c088fd9957f27dff4716658706cb0ae5759565213f1c7900e617c06a347b`. aapt: com.delta.pt3 v1.4 (code 5), INTERNET + ACCESS_NETWORK_STATE only, no services (no AccessibilityService). Cert SHA-256 `8c6114053d55…` — IDENTICAL to v1.3, so v1.4 updates over v1.3 IN PLACE (no uninstall).
- **What changed vs v1.3:** new screens (Home with STEP 0 + pull-to-refresh + XP ring + level-up banner + +25-star chest, Syllabus search + subject/status filters, PT-3 hub with Revision / Plan-Tasks / Notes pill switcher, Profile with Light/Dark/System theme, 4 goal tiers, weekly XP bar chart, 14-day streak calendar, reminders, shareable export, streak repair, sync status), 5-slot bottom nav with centre + quick-add sheet, richer transform/alpha-only animations, Score logo in 4 places.
- **DATA-LAYER DECISION — KEPT the proven data/ layer; did NOT adopt the AI Studio repository/ViewModel.** The AI data layer does not implement the real planner-api.php contract: login sends {username,password} JSON (API is password-only; failures count toward the 5-fail 10-min block) + form fallback; save posts raw state (API expects {"state": ...}); tasks modelled as {id:String, date, done, type} (server uses {id:Int, plannedDate, isDone, subject, chapterId} — adopting it would WIPE every task's date/done state on first save); chapters read `lectures`/`done` (server uses `lecturesTotal`/`status`); profile drops `repairMonth`; challenge/chest use different event ids than the web app ("challenge-<date>" vs "auto-dc-bonus-<date>", xpEvents chest vs day.chestClaimed) — double XP. The AI models survive ONLY as display types (PlannerServerModels.kt); a new adapter `ui/PlannerViewModel.kt` exposes the same public API the v1.4 screens expect, backed by proven data/ (PlannerRepository + Logic.kt). Notes sections map to real server tasks by deterministic title ("Notes · <section>"), +15 XP via standard task-<id> events. Login username field is cosmetic (ignored — API is password-only). 22 chapters + 4 tiers verified exact; animations verified transform/alpha-only.
- **LOGO wiring (all 4, as supplied, unmodified):** splash = app_logo_score 280dp centred on #FFFDF6 while bootstrapping; login = logo in 164dp rounded cream card above the form; Home header = 50dp compact logo top-left with "Hi, Mishbah"; launcher = ic_logo_plane_mark adaptive foreground on #FFFDF6 background + mipmaps all densities. All confirmed present in the APK.
- **Fixes:** (1) `com.example.R` → `com.delta.pt3.R` in 4 files (PT3PlannerApp, HomeScreen, LoginScreen, Theme). (2) First build failed: `PullToRefreshBox` unresolved — our Compose BOM 2024.06.00 pins material3 1.2.1; the AI code was written against BOM 2024.09.00 (material3 1.3.0). Bumped BOM to 2024.09.00; build passed. (3) Egress CA rotated AGAIN (current fp 73:AF:6C:9C…) — re-imported into toolchain JDK cacerts; /tmp/gradle-proxy.init.gradle recreated (was wiped).
- **Known limitations:** Notes catalog sections don't map to the older notes tasks (different titles) — previously-done notes under old titles won't show ticked in the new Notes tab (data untouched, no loss). Streak-repair card has no canRepair gating (ViewModel enforces the real conditions). A chapter with status "doing" but 0 lectures/revisions shows as TODO in the new filter (filter derives from done/lecturesDone/revisionCount, not status).
- **User test steps:** install v1.4 OVER v1.3 (no uninstall), log in with the planner password, tick something once, confirm the tick appears on glaxfy.in and vice versa; check the logo on splash/login/Home/launcher; UI verdict on the v1.4 look.

## v1.5 — Celebrations + real local notifications + motivation (24 Nov 2026, ~18:56 IST)
- **Source:** AI Studio Plan-mode export (Gemini 4 Argon), ZIP `~/workspace/browser_downloads/sess-2168139263/browser-download-20261124T123814.042971109Z-0-pt-3-planner-ui-architect.zip` (1,191,785 bytes). **AI Studio's own build NEVER succeeded** — its runs died 4× on the platform's internal error (ID 8d56fd58) and the preview showed 31 → 6 errors, so the ZIP was exported and the app was built LOCALLY instead (same as v1.3/v1.4). v1.4 UI backed up to `backup-v1.4-ui/` (ui/ + MainActivity + manifest + res).
- **Deliverable:** `~/workspace/your_files/PT-3-Planner-v1.5.apk`, **17,863,876 bytes (~17.0 MB), SHA-256 `a1aca340155fad5035527afac830bd43120d6cea6886c934c47c2b01eecbf156`**. aapt: com.delta.pt3 v1.5 (code 6), INTERNET + ACCESS_NETWORK_STATE + POST_NOTIFICATIONS only, no services (no AccessibilityService — the "AccessibilityService" strings in dex are Compose's own AccessibilityServiceStateProvider, not our code). Cert SHA-256 `8c6114053d55…` — IDENTICAL to v1.3/v1.4, so v1.5 updates over v1.4 IN PLACE (no uninstall). Receiver `com.delta.pt3.notifications.PT3NotificationReceiver` (exported=false) present in manifest. Logo drawables + font + all 12 mipmap launcher icons present in APK.
- **What changed vs v1.4:** (1) CELEBRATIONS — task-tick confetti + floating "+10/+15 XP", +1 Lecture XP burst on the chapter card, chapter-Done badge-unlock + confetti, daily-goal full-screen celebration, level-up pop, streak-milestone flame (7/14/30), chest-opening stars; haptics + optional ToneGenerator chime toggle on Profile; all transform/alpha-only, non-blocking, auto-fades 1.6s. (2) NOTIFICATIONS — real local notifications (AlarmManager + BroadcastReceiver, no push server): morning kickoff, evening goal-incomplete nudge ("Abhi bhi X XP baaki hai"), streak-at-risk warning, PT-3 exam countdown, notes reminders; full HH:mm pickers per type on Profile + Test Now button; tap deep-links to Home / PT-3 / Notes (MainActivity reads `extra_target_destination`, singleTop + onNewIntent). (3) MOTIVATION — daily Hinglish quote card on Home (rotates by Asia/Kolkata dayOfYear, "Next Quote" shuffle), 8 achievement badges on Profile (7/14-day streak, 1000 XP, all 22 revised, first chest, 50 lectures, 22/22 done, notes champion), weekly report card (XP this week, lectures, best day, streak, studied days). Score logo kept exactly (splash/login/Home/launcher).
- **DATA-LAYER DECISION — KEPT the proven data/ layer again; did NOT adopt the AI Studio v1.5 repository/ViewModel.** Same contract breaks as v1.4 (login {username,password}, save raw state, string task ids, chapters `lectures`/`done`, profile drops repairMonth, chest via xpEvents "chest-<date>") PLUS new ones: task ids from `System.currentTimeMillis()/1000` (breaks int-id contract), notes looked up by catalog string id as task id, daily-challenge bonus awarded without checking the 3 steps, its own reimplemented streak rules (no overdue rollover / chapter promotion / daily automation), and its `WeeklyReportCardUi` / `AchievementBadgeUi` / `HinglishQuote` shapes do not match its own screens. The v1.4 adapter `ui/PlannerViewModel.kt` was EXTENDED with the v1.5 API (activeCelebration, bursts, quote, weekly report, achievements, notification schedules + actions) backed by proven data/ + Logic.kt; celebrations are display-only, all XP still from the proven event ids. The notification scheduler reads the proven local cache directly ("pt3_native"/"state_cache") for today's XP/goal/streak/notes — never the AI repo.
- **RECONCILED DISPLAY TYPES (data/MotivationModels.kt, rewritten — the export defined them 3 inconsistent ways):** `HinglishQuote(quote, subtext, tag)` (HomeScreen reads quote.tag; one AI quote fixed — "bachayega" was written with Urdu-script letters), `AchievementBadgeUi(id, title, subtitle, emoji, progressText, progressFraction, isUnlocked)` (ProfileScreen reads badge.emoji/progressText/subtitle), `computeLiveAchievements` (8 badges; notes via the title-mapped check; chest proxy = stars >= 25, since stars only ever come from chests). `WeeklyReportCardUi` is defined in ui/PlannerViewModel.kt (ProfileScreen imports it from the ui package) with the fields the screen reads (xpEarnedThisWeek, lecturesDoneThisWeek, bestDayLabel, bestDayXp, currentStreak, daysStudiedThisWeek).
- **COMPILE ERRORS FIXED (the 6 preview errors, found by the local build):** (1) `PT3NotificationManager.kt` DELETED — it redeclared `PT3NotificationScheduler`, `NotificationScheduleItem` and `PT3NotificationReceiver` already defined in `PT3NotificationScheduler.kt` (the VM/screens use the Scheduler version). (2) `HinglishMotivationalQuotes` does not exist — the VM imported it; the catalog is `HinglishQuotesCatalog`. (3) `com.example.R` → `com.delta.pt3.R` in 5 files (Theme, Login, Home, PT3PlannerApp, Scheduler) + `com.example.MainActivity` → `com.delta.pt3.MainActivity` in the scheduler. (4) `PT3NotificationType` gained `key` (= prefPrefix) and `description` per type — ProfileScreen reads `item.type.key` / `item.type.description`. (5) PT3PlannerApp calls `setCelebrationSoundEnabled` / `refreshNotificationPermissionStatus`, but the AI VM named them `toggleCelebrationSound` / `refreshNotificationPermissionState` — the adapter defines the names the app uses. (6) `NotificationScheduleItem` gained `formatted24h` (ProfileScreen shows "HH:mm (24h)"). First build failed with 5 errors (all ProfileScreen notification rows); second build passed in 2m 9s (only 2 deprecation warnings: VolumeUp/VolumeOff icons).
- **Build env (24 Nov evening):** egress CA rotated AGAIN — re-imported current pem (fp `7B:11:F0:6D…`, was `73:AF:6C:9C…`); `/tmp/gradle-proxy.init.gradle` recreated (was wiped). Build command unchanged. First build 8m 16s (failed on the 5 errors above), rebuild 2m 9s.
- **Known limitations:** weekly-report "lecturesDoneThisWeek" is the cumulative PT-3 lecture total (days records carry XP, not lecture counts — same approximation as the AI code). Notification alarms are (re)scheduled on app launch; they do not survive a reboot until the app is opened once (no BOOT_COMPLETED receiver — same as the AI design). Notes badges use the title-mapped check, so notes done under older titles still won't match (same v1.4 limitation).
- **User test steps:** install v1.5 OVER v1.4 (no uninstall), log in, tick a task / +1 lecture / chapter Done and watch the celebration + floating XP; allow notifications when asked (Android 13+), check Profile → notification times + "Test Now" sends one immediately; check the daily quote card on Home, badges + weekly report on Profile; confirm the tick appears on glaxfy.in and vice versa.

## v1.7 — PT-3 Revision plan reordered to the real exam date sheet (25 Nov 2026, ~23:30 IST)
- **Source:** written DIRECTLY in the project (no AI Studio). User ordered "sab kuch isi ke mutabik update karde" after the school's PT-3 date sheet arrived (Class X: Fri 4 Dec = Maths, Hindi, IT, SST; Sat 5 Dec = English, Physics, Chemistry, Biology). v1.6 UI backed up to `backup-v1.6-ui/` (ui/ + MainActivity + manifest + res). A parallel agent made the identical change to the web planner so web and app match.
- **What changed vs v1.6:** `PT3RevisionSchedule11Days` (data/PlannerServerModels.kt) reordered by exam day so the 4 Dec papers are revised last: 23 Nov Top+Ab Kahan (11,13), 24 Nov Custard+Madam Rides the Bus (18,17), 25 Nov Circles+Areas (9,10), 26 Nov Heredity+Carbon (8,7), 27 Nov Refraction+Human Eye (5,6), 28 Nov Print Culture+Agriculture (1,2), 29 Nov Political Parties+Globalisation (3,4), 30 Nov Aatmatran+Samas+Muhavare (12,14,15 — 3 chapters), 1 Dec Aupcharik Patra+The Necklace (16,19), 2 Dec Bholi+Narration+Formal Letter (20,21,22 — 3 chapters), 3 Dec REVIEW day (emptyList — full revision of the 4 Dec papers: Maths, Hindi, SST). All 22 ids covered exactly once (verified). No IT chapter added — app stays PT-3 only.
- **Review-day handling (PT3RevisionScreen.kt):** `completedDays` now requires `chapterIds.isNotEmpty()` (Kotlin `all {}` on an empty list is true, so Day 11 would otherwise count as completed forever); `RevisionDayCard` treats an empty day as a review day — never green/done, pill reads "Review" (not "0/0 Done"), and shows the review note (Maths + Hindi + SST chapters to re-read). Subtitle "2 Ch/Day" → "Exam-day order" (days 8/10 have 3 chapters, day 11 has 0). Yellow countdown card gained the subject split ("Fri 4 Dec: Maths • Hindi • IT • SST / Sat 5 Dec: English • Physics • Chemistry • Biology"). JourneyModel subtitle "2 chapters roz" → "exam-day order" (the Day X/11 milestone itself is date-based and unchanged). pt3Revised ticks still keyed by chapterId, NO XP for revision ticks; all v1.5/v1.6 features, Score logo, theme, nav intact; data/ layer untouched.
- **Version:** versionCode 7 → 8, versionName "1.6" → "1.7" (app/build.gradle).
- **BUILD — DELIVERED 25 Nov 2026 ~23:45 IST (user's plain-words go-ahead "Hn build karde"):** the earlier block was only the missing approval — once given, the proven command ran first try. Build env: egress CA rotated AGAIN — re-imported current pem (fp `2C:8D:00:B8…`, was `E0:CB:BC:8B…`); /tmp/gradle-proxy.init.gradle recreated (was wiped; same no-secrets content — proxy props from live $https_proxy at runtime). **BUILD SUCCESSFUL in 8m 18s, 11 tasks executed, zero compile errors.**
- **Deliverable:** `~/workspace/your_files/PT-3-Planner-v1.7.apk`, **17,913,028 bytes (~17.1 MB), SHA-256 `28586b10eb2a5d86b51cc2b19cad31551456a8961dfa4d43acb05bbb33b6e832`**. aapt: com.delta.pt3 v1.7 (code 8), INTERNET + ACCESS_NETWORK_STATE + POST_NOTIFICATIONS only (+ the app's own DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION), no AccessibilityService. Cert SHA-256 `8c6114053d5574dbf033be09c67c2840558f5662a9f5d050f62d514f7f42c0f3` — IDENTICAL to v1.3–v1.6, so v1.7 updates over v1.6 IN PLACE (no uninstall). Plan order confirmed in the built APK (classes4.dex strings: "Biology & Chemistry: Heredity & Carbon", "2026-11-26", "REVIEW: Maths, Hindi & SST"). No code changes were needed for the build.
- **User test steps (once delivered):** install v1.7 OVER v1.6 (no uninstall), log in, check the PT-3 revision plan shows the exam-day order, confirm ticks still work with no XP.

## v1.6 — Journey Map "Exam tak ka rasta" (25 Nov 2026, ~17:41 IST)
- **Source:** written DIRECTLY in the project by hand (no AI Studio — its build runs failed 4× on 24 Nov with the platform's own internal error 8d56fd58; the local route is proven). User picked "Journey map — exam tak ka rasta" from options after saying v1.5 wasn't fun enough ("maja nahe aa raha"). v1.5 UI backed up to `backup-v1.5-ui/` (ui/ + MainActivity + manifest + res).
- **Deliverable:** `~/workspace/your_files/PT-3-Planner-v1.6.apk`, **17,913,028 bytes (~17.1 MB), SHA-256 `b7bb47f87fad0e3cc3458e8543fda1b69e794885a1f8b9278b207e75cc990572`**. aapt: com.delta.pt3 v1.6 (code 7), INTERNET + ACCESS_NETWORK_STATE + POST_NOTIFICATIONS only, no services (no AccessibilityService). Cert SHA-256 `8c6114053d55…` — IDENTICAL to v1.3/v1.4/v1.5, so v1.6 updates over v1.5 IN PLACE (no uninstall). JourneyScreen + buildJourneyData in dex; ic_logo_plane_mark.png + app_logo_score.png in APK. First build passed in 8m 50s, zero compile errors.
- **What changed vs v1.5:** (1) JOURNEY MAP — new full screen `ui/screens/JourneyScreen.kt` + a blue "Teri Journey 🗺️" card on Home (after the yellow PT-3 exam card) that opens it. Bottom nav UNCHANGED (5 slots); the map opens over Home, back closes it. (2) ROAD — vertical dashed-line timeline from today through PT-3 (4–5 Dec 2026), Pre-Boards (10–15 Dec 2026), to CBSE Boards (16 Feb – 9 Mar 2027). Countdown chips at the top (PT-3 / Pre-board / Boards, live days), "X/Y stops complete" + animated bar, "Agle stop" line. (3) MILESTONES — all live state only, from `ui/JourneyModel.kt` (pure function of PlannerServerState + calendar): revision-plan days (Day X/11, 23 Nov–3 Dec), PT-3 chapters done (X/22), revision ticks (X/22), next XP rung (next 1000 above current XP), next streak rung (7/14/30), and the three exam dates. No pre-board chapters listed anywhere (app stays PT-3 only). (4) PLANE MARKER — `ic_logo_plane_mark` is his avatar on the road at the current node (gentle scale/alpha pulse, -8° tilt); done nodes = purple fill + white check; other live goals = blue dot + pulsing ring; future exam nodes = grey + lock. (5) DEEP-LINKS — tapping a node opens the right screen (PT-3 revision / Syllabus / Profile); exam nodes have no destination. (6) MILESTONE CELEBRATIONS — opening the map detects newly-completed milestones and fires the EXISTING v1.5 CelebrationOverlay once each (no second celebration system). (7) All v1.5 features intact (celebrations, notifications, quotes, badges, weekly report); Score logo + Dropbox theme untouched; data/ layer untouched — new state exposure only via the adapter.
- **Rolling-rung design (why achieved rungs persist):** XP rungs (1000/2000/3000…) and streak rungs (7/14/30) are rolling goals — a naive "next rung" node could never show DONE and the progress count would go BACKWARDS when a rung advances. So achieved rungs are persisted in SharedPreferences ("journey_achieved" StringSet, "journey_xp_target" int) and stay on the road as DONE nodes; the current rung follows them. The road grows with achievements and progress never regresses. The adapter (ui/PlannerViewModel.kt) owns the persistence: `openJourneyMap()` detects newly-done nodes, celebrates once, advances the XP target; `journeyData` is a computed property on PlannerUiState.
- **Build env (25 Nov):** egress CA rotated AGAIN — re-imported current pem (fp `E0:CB:BC:8B…`, was `7B:11:F0:6D…`); /tmp/gradle-proxy.init.gradle recreated (was wiped). Build command unchanged.
- **Known limitations:** same as v1.5 (weekly lectures count is cumulative; alarms don't survive reboot until app opened once; notes badges title-match). Journey-specific: the milestone celebration fires when the map is OPENED after a milestone is reached (detection point), not at the exact moment of the tick; countdown chips show "Aaj!"/"Kal!"/"Ho gaya ✓" once an exam window starts/passes.
- **User test steps:** install v1.6 OVER v1.5 (no uninstall), log in, check the blue "Teri Journey" card on Home (stops count + next stop), tap it — plane should sit on the Revision Plan node, countdowns should read PT-3 ~9 din / Pre-board ~15 din / Boards ~83 din, chapters 19/22, revision ticks X/22, XP 2964/3000; tap a node to deep-link; tick a chapter/revision and reopen the map to see progress move. Login/sync end-to-end untested here (no planner password) — user tests on phone.

## v1.8 — "Maths Speed + Hindi Writing" practice plan + Dropbox-exact Home/Practice screens + playful touches (26 Nov 2026, ~21:30 IST)
- **Source:** written DIRECTLY in the project (no AI Studio). User asked Gemini 4 Neon about PW Project 45; Gemini said DON'T take it and offered a daily Maths-speed + Hindi-writing plan — user approved ("Haan, plan bana de"), then ordered it added to the app ("Add karde ye sari chize app me"), then two directions: "Dono screens" must look EXACTLY like the Dropbox demo, and "Thoda playful banana". v1.7 UI backed up to `backup-v1.7-ui/` (ui/ + MainActivity).
- **Deliverable:** `~/workspace/your_files/PT-3-Planner-v1.8.apk`, **18,095,631 bytes (~17.3 MB), SHA-256 `3d75866a62d34d33d9201905604b8db17f8c5fbee15d878f086b9d7e1798f043`**. aapt: com.delta.pt3 v1.8 (code 9), INTERNET + ACCESS_NETWORK_STATE + POST_NOTIFICATIONS only (+ the app's own DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION, same as v1.7), no AccessibilityService. Cert SHA-256 `8c6114053d5574dbf033be09c67c2840558f5662a9f5d050f62d514f7f42c0f3` — IDENTICAL to v1.3–v1.7 (verified with apksigner --print-certs), so v1.8 updates over v1.7 IN PLACE (no uninstall). Plan strings confirmed in the built APK (dex: "Mistake Notebook" 3, "Speed Run Day" 1, "Speed + Writing" 2, "Quadratic Equations" 2, "Aupcharik Patra" 4, "PRE-BOARDS" 1, "PracticePlanScreen" 198, "practice_mistakes" 1, "No XP" 2; "2026-12-06" absent as a literal because dates are built with LocalDate.of(ints)). Logo drawables + font present in APK.
- **What changed vs v1.7:** (1) PRACTICE PLAN — new files `ui/PracticePlanModel.kt` (plan data: 14 entries 27 Nov–15 Dec; NORMAL days 27–30 Nov + 1–3, 7–9 Dec with 2 tickable items "Maths Speed" + "Hindi Writing"; 6 Dec = 1 big "3-hour timed paper" item, labelled "Speed Run Day 🏁"; 4–5 Dec PT-3 exam days + 10–15 Dec pre-boards = status cards only, never green/done, no ticks) + `ui/screens/PracticePlanScreen.kt` (progress header, purple "Maths Speed ⚡" X/11 + yellow "Hindi Writing ✍️" X/10 summary cards, Rules card, Mistake Notebook with add/tick/delete, day cards). (2) HOME CARD — blue "Speed + Writing ✍️" card on Home (purple in the final design, see below) showing today's line ("Aaj: Maths 30 min + Hindi 15 min" etc.) + "X/13 din done" + progress bar; opens the Practice screen over Home (bottom nav unchanged, 5 slots). (3) PERSISTENCE — ticks ("practice_ticks" StringSet) + Mistake Notebook ("practice_mistakes" JSONArray) in SharedPreferences "pt3_ui_prefs", owned by the adapter (same pattern as JourneyMap rungs); LOCAL ONLY, NO XP for practice ticks (same as pt3Revised). (4) PLAYFUL, light only — subtitle "Maths ki speed badhao, Hindi ki writing sudharo — roz thoda thoda, exam tak 💪"; day-card lines ("Ho gaya ✓ — zabardast! 🎉" when done, "Aaj ka target — kar dikhao 💪" today, "All the best! 📝" exam days); Mistake Notebook empty state "Abhi koi galti nahi — pehle solve karo, phir yahan likho"; tick-pop bounce on practice checkboxes (existing rememberTickPopScale, transform-only); a day just completed fires the EXISTING v1.5 CelebrationOverlay confetti (TASK_DONE, xpText "No XP • sirf practice 💪" — the floating pill shows that text, never an XP number). (5) DROPBOX-EXACT DESIGN — reference re-read from `~/workspace/user/files/81645_10_skit.png`: Home divider is now a line with a center pill ("N tasks • X/22 chapters", live counts); Practice Home card is PURPLE (purpleCard bg, heavy black title, white pill button) so it sits next to the blue Journey card; Practice screen top bar is back-circle + CENTERED heavy title (demo "Photos" screen); rules card went neutral (cardGrey) so the purple/yellow subject cards carry the demo colours. All other Home content untouched (greeting row, headline, quote, search pill, STEP 0 checklist FIRST, purple subjects card, yellow exam card with See All pill + black arrow, challenge, quests/chest, black pill nav with blue +).
- **DATA-LAYER DECISION — data/ untouched, no server writes from this feature, no new server state fields, XP logic untouched.** The plan is built from HIS stated weaknesses (Maths speed, time management, aadhe mein galat hona, Hindi likhna nahi aata, answer writing difficulty). "X/13 din done" counts the 13 plan days 27 Nov–9 Dec; exam days are counted in the 13 but can never be ticked/done, so the counter maxes at 11/13 — deliberate, per the brief ("exam days show status only, never green/done").
- **Version:** versionCode 8 → 9, versionName "1.7" → "1.8" (app/build.gradle).
- **Build env (26 Nov evening):** egress CA rotated AGAIN — re-imported current pem (fp `0D:DC:61:10…`, was `2C:8D:00:B8…`); /tmp/gradle-proxy.init.gradle was wiped — RECREATED (same no-secrets content: proxy props from live $https_proxy at runtime). The FIRST build attempt (code complete, before the design/playful changes) was killed by a follow-up task handoff arriving mid-run (SIGTERM at ~33s) — no APK from it. After the redesign, the full build ran 8m 53s and SUCCEEDED; a final rebuild after the warning fix took 1m 10s, zero errors, zero warnings (one warning fixed: redundant `day != null` check in togglePracticeTick, restructured with takeIf). Build command unchanged: `source ~/android/env.sh && cd ~/workspace/planner-app-native && ~/android/gradle-8.7/bin/gradle $SDKMANAGER_OPTS --no-daemon -I /tmp/gradle-proxy.init.gradle assembleDebug`.
- **Known limitations:** same as v1.7 (weekly lectures count is cumulative; alarms don't survive reboot until app opened once; notes badges title-match). Practice-specific: ticks/mistakes live ONLY on the phone (SharedPreferences) — they do NOT sync to glaxfy.in or to his other devices; uninstalling the app wipes them (server state is unaffected). The 6 Dec paper day's Hindi ("15 min light") is display-only, not tickable — the day has 1 tickable item by design.
- **User test steps:** install v1.8 OVER v1.7 (no uninstall), log in, check the purple "Speed + Writing ✍️" card on Home (today's line + X/13), tap it — centered title, purple Maths card + yellow Hindi card, rules, Mistake Notebook (add one mistake, tick it resolved), tick a practice item and watch the tick-pop + (on completing a day) the small confetti with "No XP • sirf practice 💪"; check the Home divider pill shows live counts; confirm all v1.7 features still work (revision plan, journey map, sync). Login/sync end-to-end untested here (no planner password) — user tests on phone.

## v1.9 — AI Studio Practice plan (Gemini 4 Argon) merged into the v1.8 app (26 Nov 2026, ~23:30 IST)
- **Source:** AI Studio "PT-3 Planner UI Architect" project (Gemini 4 Argon, Plan mode, 18m12s, no platform errors; preview never rendered — "Connecting to device..."). User approved in plain words: "Haan, v1.9 ka APK bana de" (26 Nov 23:10 IST). ZIP exported 26 Nov 23:11 IST: `~/workspace/browser_downloads/sess-3602749013/browser-download-20261126T174053.567753045Z-0-pt-3-planner-ui-architect.zip` (**1,280,790 bytes, SHA-256 `706dfa1d5f2d7f4c95fb1c279e75382d86878f34b5b2e5723227c1acbdbf5a93`**), extracted to `/tmp/ai-v19`. **ZIP VERIFIED by `unzip -l` before any merge: FULL v1.9 code (111 files)** — `practice/PracticePlanManager.kt` (18,315 B), `ui/screens/PracticePlanScreen.kt` (49,727 B), versionCode 10 / versionName "1.9", applicationId com.delta.pt3, Score logo drawables, Plus Jakarta Sans font. NOT template-only (the 24 Nov lesson: always verify the listing first).
- **AI data-layer breaks found and REJECTED (proven data/ layer untouched):** AI `data/PlannerServerModels.kt` (OLD pre-reorder revision schedule — Day 1 SST History & Geography etc.; numeric task ids via toLongOrNull; subject/chapterId/extraFields; plannedDate/isDone aliases), AI `data/PlannerRepository.kt` (749-line diff), AI `app/build.gradle.kts` (namespace `com.example`, SDK 36, KSP/secrets/google-services plugins, release signing via env KEYSTORE_PATH), AI `AndroidManifest.xml` (allowBackup=true, Theme.MyApplication), AI `MainActivity.kt` (kept local), AI `ProfileScreen.kt` (different WeeklyReport field names: studiedDaysThisWeek/xpThisWeek/lecturesDoneTotal/activeStreak vs local daysStudiedThisWeek/xpEarnedThisWeek/lecturesDoneThisWeek/currentStreak). Identical, no action: SyllabusScreen, BottomNavAndQuickSheet, CelebrationOverlay, Animations.kt. Theme.kt differs only by R import (`com.example.R` vs `com.delta.pt3.R`). Same pattern as v1.4/v1.5: AI models survive only as display types + adapter ViewModel.
- **What merged (v1.8 UI backed up to `backup-v1.8-ui/` first):** (1) `practice/PracticePlanManager.kt` copied in, remapped for v1.8 continuity — prefs `pt3_practice_v19_prefs` → `pt3_ui_prefs`, keys `practice_ticks` / `practice_mistakes` (same as v1.8, so v1.8 ticks carry over), tick ids `prac_YYYY_MM_DD_maths/hindi` → `practice-YYYY-MM-DD-maths/hindi`, `prac_2026_12_06_speedrun` → `practice-2026-12-06-paper`, `fromJson` accepts legacy `"resolved"` key, `activeHomePracticeDay` uses LocalDate.now(KOLKATA). Schedule verified exact vs the v1.8 table (27 Nov–15 Dec, exam days, Speed Run Day 6 Dec, review 3 Dec). (2) AI `ui/screens/PracticePlanScreen.kt` adopted wholesale (KOLKATA patch for `todayIso`): `PracticePlanSubScreen` + private cards (yellow hero, purple Golden Rules, Mistake Notebook with subject-tag filter chips Maths/Hindi/Science/SST, day cards) + public `PracticeTickItemRow`. (3) `HomePracticePlanCard` ported into local `ui/screens/HomeScreen.kt` (AI HomeScreen lines 1735–1972): YELLOW card (`palette.yellowCard`) replacing the v1.8 purple "Speed + Writing" card — "27 NOV – 15 DEC • PRACTICE PLAN" tag, "X/13 din done" blue badge, `PracticePlanCatalog.HEADER_TAGLINE` microcopy, animated progress bar, active-day tick rows DIRECTLY on Home, "Mistakes: X/Y fixed" + "Full Practice + Mistakes" button. (4) Practice pill tab ported into local `ui/screens/PT3RevisionScreen.kt`: AI `HubTopPillSwitcher` (Revision, **Practice**, Tasks, Notes); title becomes "Practice Plan" + trailing badge "X/13 Din" when selected; content branch renders `PracticePlanSubScreen`. (5) Adapter rewrite in `ui/PlannerViewModel.kt`: UiState `showPracticePlan`/`practiceTicks`/`practiceMistakes` → `isPracticeSubTabSelected`/`practiceSnapshot: PracticeUiSnapshot`; `practiceStore = PracticeLocalStore(...)`; init loads snapshot; `selectHubSubTab` clears the practice tab; v1.8 practice functions replaced with AI versions — `openPracticePlanScreen()` (hub + practice tab), `togglePracticeTick(itemId, day)` (day newly completed fires the EXISTING v1.5 CelebrationOverlay confetti, `CelebrationKind.CHAPTER_COMPLETE`, xpText "X/13 DIN" — NO XP), `addMistakeNote` (id `mistake_<millis>`, createdAtLabel "Today"), `toggleMistakeResolved`, `deleteMistakeNote`; old `loadPracticeTicks`/`loadPracticeMistakes`/`savePracticeMistakes` deleted; weekly report gained a practice line. (6) `ui/PT3PlannerApp.kt`: showPracticePlan overlay branch + back-handler refs removed; hub + Home calls wired to the new snapshot/callbacks. (7) Local `ui/PracticePlanModel.kt` DELETED (schedule now lives in the AI catalog). (8) LoginScreen badge "v1.5" → "v1.9". (9) versionCode 9 → 10, versionName "1.8" → "1.9".
- **Counting change (kept from AI):** `PracticeUiSnapshot.completedDaysCount` reaches 13/13 via exam-day bonus once all 11 tickable days are done (v1.8 maxed at 11/13 by design). All v1.8 features, Dropbox styling, playful touches, transform/alpha-only animations kept; data/ layer untouched; ticks XP-free and local only (SharedPreferences, no server writes).
- **Build env (26 Nov night):** egress CA rotated AGAIN — re-imported current pem (fp `35:A0:ED:B1…`, was `0D:DC:61:10…`); /tmp/gradle-proxy.init.gradle was wiped — RECREATED (same no-secrets content). First build FAILED at compileDebugKotlin (7m 57s) on 3 unresolved references in HomeScreen.kt — my port missed two imports (`PracticePlanCatalog`, `PracticeDayKind`); fixed, rebuild SUCCEEDED in 2m 37s with only 3 harmless deprecation warnings (Icons.Filled.MenuBook in the new PracticePlanScreen; VolumeUp/VolumeOff in ProfileScreen — pre-existing). Build command unchanged.
- **Deliverable:** `~/workspace/your_files/PT-3-Planner-v1.9.apk`, **18,027,775 bytes (~17.2 MB), SHA-256 `4ca145cc362f77f0bfd61db94d7ae0849b169d267f2de7f6959ea81b98f68d87`**. aapt: com.delta.pt3 v1.9 (code 10), INTERNET + ACCESS_NETWORK_STATE + POST_NOTIFICATIONS only (+ the app's own DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION, same as v1.7/v1.8), no AccessibilityService. Cert SHA-256 `8c6114053d5574dbf033be09c67c2840558f5662a9f5d050f62d514f7f42c0f3` — IDENTICAL to v1.3–v1.8 (verified with apksigner --print-certs), so v1.9 updates over v1.8 IN PLACE (no uninstall). v1.9 feature strings confirmed in the built APK (dex: "Mistake Notebook" 6, "PracticePlan" 314, "Golden Rules" 1, "95+ Practice" 1, "practice_ticks" 1, "practice_mistakes" 1, "Practice Done" 1, "Speed Run Day" 2). Score logo drawables + Plus Jakarta Sans font present in APK.
- **Known limitations:** same as v1.8 (weekly lectures count is cumulative; alarms don't survive reboot until app opened once; notes badges title-match). Practice-specific: ticks/mistakes live ONLY on the phone (SharedPreferences) — they do NOT sync to glaxfy.in; uninstalling the app wipes them (server state unaffected).
- **User test steps:** install v1.9 OVER v1.8 (no uninstall), log in, check the YELLOW Practice card on Home (today's tick rows directly on the card + "X/13 din done"), tap a tick right there; open the PT-3 Hub — new "Practice" pill tab between Revision and Tasks — check the "95+ Practice Golden Rules" card and the Mistake Notebook with subject-tag chips (add one mistake, tick it resolved); verify v1.8 practice ticks carried over (same SharedPreferences keys); confirm all v1.8 features still work (revision plan, journey map, sync). Login/sync end-to-end untested here (no planner password) — user tests on phone.
