# AirMouse

Two-device Android air mouse starter. Phone 1 runs the GitHub Pages hand tracker; Phone 2 runs the Kotlin receiver app.

## Setup
1. Open `android/` in Android Studio (Android Studio Ladybug or newer), sync Gradle, build and install on Phone 2.
2. Open AirMouse, press **Start receiver**, and note the `ws://IP:8765` address.
3. In Android Settings → Accessibility → Installed apps/services, enable **AirMouse Control**.
4. Publish this repository with GitHub Pages (Settings → Pages → Deploy from branch → `main` → `/ (root)`).
5. On Phone 1, open `https://yogit-dev.github.io/airmouse/tracker/`.
6. Enter Phone 2's WebSocket address, connect, grant camera access, and start the camera.
7. Keep both phones on the same Wi-Fi.

## Gestures
- Index finger movement moves the floating cursor.
- Pinch thumb + index for a tap.
- Move while pinched, then release, to perform a swipe/drag gesture.

## Notes
This version uses a local WebSocket on port 8765 and is intended for a trusted home Wi-Fi network. It is not an internet relay and should not be exposed to the public internet. Some routers isolate wireless clients. Android Accessibility permission is required for system-wide cursor overlay and gesture dispatch. The receiver app does not read screen contents.

Production hardening still needed: authenticated pairing, encrypted transport, reconnect handling, device-specific calibration, and testing across Android versions/manufacturers. Camera access in browsers requires HTTPS or localhost; GitHub Pages is HTTPS.

## Website landing page and downloads
The repository root contains `index.html`, so the Pages homepage shows Tracker and Receiver links. Uploading files in any order does not matter; GitHub serves the committed repository tree once committed.

- Tracker web app: `tracker/index.html` (open it over GitHub Pages HTTPS).
- Downloadable tracker source: `tracker.html` (camera access may be blocked when opened directly as a local file; use the hosted Tracker button).
- Android receiver source: `android/`. The APK is built by `.github/workflows/android-release.yml` when you push a version tag such as `v1.0.0`. The workflow publishes `AirMouse.apk`.
- The landing page download links point to the `yogit-dev/AirMouse` GitHub Releases page. The APK becomes downloadable after the first successful tagged build.

## Publish the APK
After the repository is uploaded and Actions are enabled, create and push a tag:
```bash
git tag v1.0.0
git push origin v1.0.0
```
The GitHub Actions workflow builds a debug APK and attaches it to a GitHub Release. This is a prototype APK, not a Play Store release.
