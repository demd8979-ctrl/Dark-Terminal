# Dark Terminal — Learn • Code • Hack • Secure

An offline-first Android learning platform for Termux, Linux fundamentals, defensive cybersecurity, ethical security testing concepts, downloadable study guides, and an integrated **Admin Panel & Real-Time Analytics Studio**.

## Implemented Screens & Features
- **Home Dashboard**: Hero banner, live database metrics, featured tutorials carousel, popular tools bar, quick shortcuts, and ethical safety banner.
- **Tutorials & Guides**: Category filters (`All`, `Linux`, `Security`, `Networking`), progress tracking, video tutorial links, lesson reader with copyable lab commands, table of contents, Text-to-Speech read-aloud, bookmarks, local notes, lab authorization confirmation, and knowledge-check quizzes.
- **Powerful Tools Hub**: Responsive tool grid (12+ tools), category filters (`All`, `Scanning`, `Exploitation`, `Wireless`), live Tool Information panel, and full Tool Details (purpose, authorized use, platforms, prerequisites, Android limitations, and official documentation links).
- **Cyber Security Hub**: 5 defensive modules (`Security Basics`, `Network Security`, `Web Application Security`, `Penetration Testing`, `Digital Forensics`) with interactive checklists and rotating security tips.
- **Downloads**: Trusted HTTPS resource catalog with real OkHttp downloads into app-scoped storage, live progress, cancel/retry, SHA-256 verification, in-app text preview, FileProvider Open & Share, and confirmation-guarded deletion.
- **Community & About**: Configurable community platform cards (`Telegram`, `Discord`, `YouTube`, `Facebook`), real Gradle version metadata, Privacy Policy, Terms of Use, Open Source Notices, and App Permissions disclosures.
- **Global Search & Settings**: Debounced offline search across all content; DataStore-persisted theme switching (`Dark Terminal`, `High-Contrast Neon`, `Clean Light Mode`), opt-in notifications, analytics toggle, and TTS speech rate.
- **Admin Panel & Real-Time Analytics Studio**:
  - Live KPI metrics, Compose Canvas activity bar chart, top content rankings, and real-time event stream powered by Room `Flow`.
  - Full CRUD for Tutorials & Video URLs, Lessons, Tools, Download Catalog Resources, and Site/Community URLs.
  - Optional Admin PIN lock, JSON catalog export, and optional HTTPS remote catalog sync.

## Configuration
Open **Navigation Drawer → Admin Panel & Analytics → Resources & Site** (or edit `AppConfigDefaults.kt` / `SeedData.kt`) to supply your own:
- Developer name, Website URL (`https://...`), Support email
- Community URLs (`Telegram`, `Discord`, `YouTube`, `Facebook`, `Community Landing`)
- Tutorial video URLs (`https://...`)
- Optional Remote Catalog JSON URL (`https://...`)

Unconfigured community/website links honestly display `"Not configured yet"` instead of placeholder links.

## Android & Ethical Scope Limitations
- Non-rooted Android devices cannot perform raw Wi-Fi monitor mode or raw SYN scans (`Aircrack-ng`, `Wireshark` live capture, `Hashcat` GPU cracking). Tool Details document desktop/VM requirements accurately.
- The app never executes downloaded binaries or `.apk`/`.dex` files and never provides unauthorized target scanning.

## Build & Test Commands
```bash
# Run unit & Robolectric UI tests
./gradlew :app:testDebugUnitTest

# Build Debug APK
./gradlew assembleDebug
```
Expected APK path:
```text
app/build/outputs/apk/debug/app-debug.apk
```
