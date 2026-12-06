# NimarkoGram — project memory

## Build environment (sandbox resets `/home` and `/usr` frequently)
- JDK 21 is installed at `/workspace/jdk21`; `java`/`javac` on PATH may be older.
- Python 3.11 for Chaquopy: `/workspace/bin/python3.11` (real install under `/workspace/python311`).
- Gradle user home must be persistent: `GRADLE_USER_HOME=/workspace/gradle-home`.
- Android SDK: `/workspace/android-sdk`.
- Signing env: `RELEASE_STORE_FILE=/workspace/nimarko-download.keystore`, password/alias `nimarko123` / `nimarko`.
- Working build script: `/workspace/ng_assemble.sh` (temporarily comments patch-gradle lines in `settings.gradle`, restores via trap, runs `:TMessagesProj_AppStandalone:assembleAfatStandalone`). Takes ~6-8 min with warm caches.
- Release APKs land in `TMessagesProj_AppStandalone/build/outputs/apk/afat/standalone/`; served copies in `/workspace/downloads`.

## Git / GitHub
- `GITHUB_TOKEN` is a GitHub App user token with **read-only** contents on `write2mustaf-cpu/NimarkoGram` (API reports admin, but git push and writes return 403 "Resource not accessible by integration").
- `OH_GIT_CREDENTIAL_ACCESS_TOKEN_GITHUB*` are OpenHands secret-lookup JWTs, not GitHub credentials.
- A user-supplied fine-grained PAT was used on 2026-12-05 to push `main` and publish `v13.4.0-nimarko.3`; the managed `GITHUB_TOKEN` remains read-only.

## Release facts
- Version code in `gradle.properties`: `APP_VERSION_CODE_OVERRIDE`; current release `75608`, name `13.4.0` (`v13.4.0-nimarko.26`).
- Previous release `v13.4.0-nimarko.1` was versionCode `75585`.

- **v13.4.0-nimarko.11** (build 75595, commit `26f6155f`): admin ban/restrict confirmation toggles now work; About Telegram button fixed. Release assets + local download page updated. `$GITHUB_TOKEN` (ghu_) lacks contents:write; user-supplied PAT needed for push/release.

- JDK: `/workspace/jdk21/conf/security/java.security` and `conf/security/policy/{limited,unlimited}` are real files (not symlinks to `/etc`), so Gradle/keytool survive missing `/etc/java-21-openjdk`. If keytool says "password incorrect", check the policy dirs before doubting the keystore.

- Telegram invite revoke: `exportChatInvite(legacy_revoke_permanent=true)` returns the new active permanent link; revoking that response leaves the chat without a link.

- Advanced defaults: do not snapshot `binding.get()` at screen open; `addPref` must pass its declared default, and app/shared/lite use a persisted one-time default snapshot.

- Advanced privacy wiring: `priv_anti_screenshot` -> `LaunchActivity.isNimarkoProtectedScreenVisible()`; `priv_hide_forward` -> `AppConfig.forwardWithoutAuthor`; `priv_screen_capture` -> `SharedConfig.allowScreenCapture` + secure-flag invalidation.

## nimarko.22 (published)
- Wired `priv_hide_online` (skip online `updateStatus`), `priv_hide_typing` (`sendTyping` false), `priv_hide_read` (skip read-receipt task), `priv_lock_background` (`autoLockIn=0` + restore).
- Build 75606, commit `3b69d292`, release `470857393`; all assets HTTP 200.

## nimarko.23 (published)
- Server privacy wired: `priv_hide_last_seen`, `priv_block_unknown_calls`, `priv_sensitive`.
- Login crash fixed: this fork has **no `google-services.json`**, so Firebase FPNV/push must be guarded; `FirebaseApp.initializeApp()` returns null. Never call `FirebasePhoneNumberVerification.getInstance()`/`FirebaseMessaging.getInstance()` unguarded.
- Build 75607, commit `599c910f`, release `470870552`; assets HTTP 200.

## nimarko.26 (published)
- **Never enable `shrinkResources`** for this standalone build: it removes code-only strings (`NM_ADMIN_*`) and causes `Resources$NotFoundException` at runtime. `res/raw/keep.xml` did not fix it. Keep `shrinkResources = false`; R8 minify can stay on.
- Build 75608, commit `521fb606`, release `470884858`; assets HTTP 200.
