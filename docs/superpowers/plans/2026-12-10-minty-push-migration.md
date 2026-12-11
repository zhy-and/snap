# Minty push/runtime migration implementation plan

> Execute inline using executing-plans; user explicitly authorized implementation of the assessed checklist.

**Goal:** Port scoped Minty push, runtime, toolbar, widget and telemetry behavior to MusicSnap.
**Architecture:** Copy only selected commit additions, map package/page names, integrate existing lifecycle and playback code without replacing files. Retain Snap backend envelope and branding.
**Tech Stack:** Kotlin, Android Views/RemoteViews, Media3, Firebase Messaging/Remote Config/Analytics, MMKV.
**Spec:** User-approved assessment in this chat plus exclusions below.

## Global Constraints
- Source: 61f6d1a, 6bdd2cf, 783c423, 8cf5403; relevant push changes only. Entire b98d0e7 excluded.
- Do not migrate checklist 15/16/17, network timeout changes or ad_ex events i252tp/iooaqe.
- Never upload backend event 10008; retain Firebase push/runtime analytics and backend 10018.
- Remove app_install/app_uninstall event types, mappings, resources and config acceptance.
- Use MusicSnap branding, existing #A41B00 accent and snap_wake topic.
- Preserve pre-existing edits (backup in /tmp/snap-minty-migration-20261210/original).
- No changes to playback extraction, ad routing/IDs, version or remote service configuration.

## Review Focus
- Permission denial callback and cold/warm notification entry reach correct local/online page.
- Late paid attribution changes push segment without forcing the homepage user cohort.
- Remote JSON cannot reintroduce removed install/uninstall scenes.
- Every backend path rejects event 10008 before network submission.
- Widget entry waits for player binding; home/back behavior matches source branch ordering.

## Tasks
- [x] 1. Save baseline; port permission/quota/FCM/segment tests, add scope policy tests and observe failure before implementation.
- [x] 2. Copy source push/runtime/widget and new resources; adapt brand, imports and scope; verify policy tests.
- [x] 3. Integrate App, BasicView, SplashView, local/online home, MusicService, Messaging and manifest/dependencies/keep rules.
- [x] 4. Compile debug and release, run unit and resource checks, review scope and original-change preservation.

## Decisions and progress
- Work on codex/minty-push-migration in the existing checkout so uncommitted user edits remain available; no commits of user changes.

- Policy RED: standalone Kotlin/JUnit compilation failed on missing permission/quota/FCM/backend policy classes as expected. Gradle offline baseline unavailable (missing kotlin-build-tools-impl:2.0.10).
- Runtime/push/widget additions copied from 61f6d1a only; toolbar follow-up from 8cf5403. No whole-file copy of App or MusicService.

- Standalone Kotlin/JUnit policy tests GREEN: 15 tests passed.
- First complete Debug build reached Kotlin compilation; duplicate MainPlayer import found and removed. Rebuilding on JDK 17 with cached Gradle 8.11.1.
- Exclusion audit: existing Gradle version changes match snapshot byte-for-byte; SnapMobManager, MobDiyView, posExt, CommonTools, SnapBasicInterfaces and innertube unchanged.

- Review fixed: daytime notif_icon_brand inherited the pre-6bdd2cf orange. Added day/night color regression assertions, observed RED in XML check, mapped both themes to Snap #A41B00 (GREEN).

- Independent read-only review finished. Fixed daytime brand accent, removed the uninstall-only icon, and matched toolbar title to @string/app_name.
- Ruling: retain inherited source navigation behavior in excluded ad/config files. Both Minty and Snap can navigate directly from startup ad/config callbacks, bypassing splash permission/entry forwarding in that timing. No ad/config routing rewrite is included in this 1:1 migration; this limitation is disclosed at delivery.
- Baseline dirty files were reviewed against /tmp snapshots; existing changes retained.

- Full Gradle unit suite passed: 22 tests, 0 failures/errors. Samsung Android 13 instrumentation suite passed: 7 tests, 0 failures/errors.
- Device smoke: launch reached local home; foreground toolbar service promoted successfully, notification1901 has color0xffa41b00; tapping Favorites selects local Favorite tab.
- Device Firebase Installations/Remote Config requests failed with service-unavailable/network errors. Built-in configuration fallback remains active; real FCM delivery and remote fetch were not verified.

- Release attempt1 failed in R8 with Java heap space at the existing4GB heap. Retry uses command-only8GB/2workers/4activeprocessors; project Gradle settings remain unchanged.

- Final verification GREEN: Debug and unsigned Release APKs assembled; unit22/22 and Samsung Android13 instrumentation7/7 passed after the final changes. Both APK ZIP integrity checks passed; R8 mapping retains all LocalPushConfig nested models.
- Verification command: cached Gradle8.11.1 on JDK17, tasks :app:assembleDebug :app:testDebugUnitTest :app:connectedDebugAndroidTest :app:assembleRelease, --max-workers=2, command-only JVM -Xmx8g -XX:ActiveProcessorCount=4. BUILD SUCCESSFUL in20m51s.
- Final exclusion/baseline audit passed; git diff --check passed. Work remains uncommitted on codex/minty-push-migration; no merge/push or changes to remote configuration.
