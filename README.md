# 🚀 NPS Orbit — Android App

A clean, beginner-friendly **retirement planning** app for India. Native Android
app (Kotlin + WebView), fully offline, with AdMob ads.

## ✨ Features
- **Simple, clean interface** — plain-language questions, every field explained.
- **Monte Carlo simulation** — runs 2,000 possible market futures (works offline, no chart library/internet needed).
- **Download / Save as PDF** — exports your retirement report via Android's print-to-PDF.
- **FD vs NPS vs Mutual Fund** — honest side-by-side comparison.
- **AI Advisor** — recommends a personal FD/NPS/Mutual-Fund mix from the user's profile.
- **Learn** — jargon-free explanations of NPS, Monte Carlo, the 60/40 rule, tax savings.
- **Tier 1 / Tier 2** — choose your NPS account type; the withdrawal plan adjusts
  (Tier 1 = 60% cash + 40% lifelong pension; Tier 2 = take everything out any time).
- **Whole-app translation, 9 languages** — English, Hindi, Bengali, Tamil, Telugu,
  Marathi, Gujarati, Kannada, Punjabi. Uses **Google ML Kit on-device translation**,
  so *every* line of text changes to the chosen language. The first time you pick a
  language it downloads a small offline model (needs internet once); after that it
  works offline. (Punjabi has no ML Kit model, so it uses a built-in dictionary.)
- **Voice read-aloud** — uses the phone's **native Text-to-Speech** (the 🔊 button),
  reading the current screen in the chosen language. (Plain web speech doesn't work
  inside a WebView, which is why this is wired natively.)
- **Splash screen** — branded rocket logo on launch (back-ported to older Android).
- **Dark mode** — 🌙/☀️ toggle; follows the phone's theme by default.
- **Remembers your inputs** — age, contributions, risk, language and theme are saved and restored automatically.
- **Modern, playful UI** — animated background, count-up totals, 🎉 confetti on results,
  springy chips/buttons.
- **Onboarding & in-app tips** — a friendly welcome guide on first launch, one-time hints
  when you open each tab, and a **?** button to replay the guide any time.
- **Privacy built in** — a "Privacy & About" section plus a hosted privacy policy for the
  Play Store (see `PLAY_STORE.md`).
- **In-app updates** — uses Google Play's flexible in-app update flow.
- **Edge-to-edge** UI with safe-area insets, works on notch/gesture-bar devices.
- **16 KB page-size compliant** (Android 15 / Google Play requirement).
- **R8** code shrinking + obfuscation on release builds.
- **minSdk 23** → runs on ~99% of active Android phones (required by AdMob 24.x).

## 🏗️ How to build
1. Install **Android Studio** (Ladybug or newer).
2. **File → Open** this folder (`NPSOrbit`). Let Gradle sync.
   - If you don't have the Gradle wrapper jar, Android Studio creates it automatically,
     or run `gradle wrapper --gradle-version 8.9` once.
3. Press **Run ▶** to install on a device/emulator, or
   **Build → Generate Signed Bundle / APK** to create an `.aab` for Google Play.

## 📢 AdMob setup (already wired)
- **App ID** in `AndroidManifest.xml`: `ca-app-pub-8499432704301966~5291878755`
- Ad units (real, used in **release** builds — from `MainActivity.kt`):
  - Banner `ca-app-pub-8499432704301966/7338357516`
  - Rewarded `ca-app-pub-8499432704301966/2803220283`
  - Native `ca-app-pub-8499432704301966/7919815591`
- **Google Play policy is handled for you:** `debug` builds automatically serve Google's
  **TEST** ads, and `release` builds serve your real ads (switched via `BuildConfig.DEBUG`).
  Never click your own live ads while testing.

## 📄 Publishing to Google Play
See **`PLAY_STORE.md`** for the full step-by-step: privacy policy hosting, the Data
safety form answers, content rating, signing, and building the `.aab`.

## 🎨 App logo
Launcher icons are in `app/src/main/res/mipmap-*`. The in-app header logo is
`app/src/main/assets/logo.png`. Replace these to rebrand.

## 📁 Project structure
```
NPSOrbit/
├─ app/
│  ├─ build.gradle                  # compileSdk 35, 16 KB packaging, AdMob
│  └─ src/main/
│     ├─ AndroidManifest.xml        # AdMob App ID, permissions
│     ├─ java/com/npsorbit/app/MainActivity.kt   # WebView + insets + ads + PDF
│     ├─ assets/index.html          # the entire UI & logic (offline)
│     ├─ assets/logo.png
│     └─ res/...                     # icons, theme, layout, strings
├─ build.gradle  settings.gradle  gradle.properties
```

## ⚠️ Disclaimer
NPS Orbit is an **educational calculator**. Returns are assumptions, not
guarantees. Encourage users to consult a SEBI-registered advisor before investing.
