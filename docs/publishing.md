# Publishing FrameTune

## Every release
1. Bump `versionCode` (+1) and `versionName` in `app/build.gradle.kts`.
2. `gradle :app:testDebugUnitTest :app:assembleRelease` (signs with `~/.frametune/keystore.properties`).
3. Package: `bash installer/package.sh` → `dist/FrameTune-<version>.apk` and `dist/FrameTune-<version>-installer.zip`.
4. GitHub: **Releases → Draft a new release**, tag `v<version>`, attach the APK and the installer ZIP.
5. SideQuest: App Studio → FrameTune → **Distribution**, add the new APK link.

**The signing key** lives in `~/.frametune/` (`frametune-release.jks` + `keystore.properties`), outside the repo. Keep a backup: without it, installed copies cannot be updated (people would have to uninstall and lose their profiles).

## Store assets
- Icon: `docs/brand/icon-512.png`. Banner: `docs/brand/banner-1920x1080.png`.
- Screenshots: `docs/screenshots/` (regenerate with `ScreenshotsTest`).
