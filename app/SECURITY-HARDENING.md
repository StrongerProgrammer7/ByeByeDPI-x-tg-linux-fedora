# Android security hardening

Scope: Android app only. No Linux, shared native source, or submodule changes.

## Findings and changes

- The source manifest does not declare SMS, contact, camera or microphone permissions. This does not establish that a specific installed APK is safe; inspect the merged APK manifest and verify the signing certificate.
- Android 11+: remove all-files access. Import/export still uses the Storage Access Framework. For strategy file arguments, import a document in Settings > Permissions; the app copies the selected file (16 MiB limit) into private storage and copies the new path. Existing strategies using absolute shared-storage paths need updating. Devices without a document picker use app-specific export folders for import/export; arbitrary strategy-file selection requires a document provider. Android 10 and earlier retain legacy storage access for the existing compatibility picker.
- Close the Settings activity to outside callers and make status broadcasts app-private across processes. Public ToggleActivity automation is disabled unless the user enables it in Settings > Automation. It can still be invoked by any app after that opt-in; enable it only when needed. Launcher shortcuts use a non-exported activity and keep their behavior after shortcuts refresh.
- Disable automatic backup and exclude app data from cloud backup/device transfer. Explicit JSON export and import remain available but leave the MTProto secret and external-automation grant local. Existing exported files are not retroactively cleaned.
- Redact long hexadecimal keys in logs and copied/exported diagnostics where the redactor is applied; not a comprehensive sanitization of all possible native logs. The sensitive clipboard flag hides clipboard previews on supporting Android versions, not clipboard access itself. Do not send the MTProto secret through the automatic web fallback; use the explicit Telegram client chooser or copy the configured link locally.
- TLS becomes the default for new or unset TG WS settings. Previously saved choices are respected, and the explicit compatibility mode remains available (it uses an unencrypted transport to Cloudflare). Some networks may require the existing compatibility mode.
- Retain VPN, internet, foreground service, boot, notification, battery-exclusion and package-visibility permissions needed for advertised functionality, including filtering installed apps. Do not remove them solely to change scanner scores.

## Validation checklist before merge

- Run `./gradlew testDebugUnitTest lintDebug assembleRelease` and connected Android instrumentation tests.
- Test VPN permission/start/stop/restart, proxy-only mode, quick tile, launcher/pinned shortcuts, package filtering, autostart, and opt-in external automation.
- Test TG WS with TLS and explicit compatibility mode, multiple Telegram clients, no-handler clipboard fallback, log export, and settings import/export (secret stays local).
- On Android 11+ verify no all-files access request; import a strategy file and use its copied path. On older Android and TV test legacy and missing-picker behavior.
- Verify the final signed APK permissions, signature and dependency integrity. Compare the warning with its exact classification and APK hash on HONOR 200 Pro; do not disable scanner protections.

Residual risks: prebuilt Rust native libraries, JNI/submodule behavior, dependencies and actual network traffic require a separate source/binary and runtime review. A source change cannot guarantee removal of a vendor antivirus warning. The upstream release workflow already rejects the previously exposed release certificate; APK distribution and new signing-key provenance should be validated separately.
