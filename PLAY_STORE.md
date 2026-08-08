# 📦 Publishing NPS Orbit to Google Play

Everything you need to upload this app to the Play Store.

---

## 1. Privacy Policy (required)
Google Play requires a **public URL** for your privacy policy.

- The policy lives at `privacy-policy.html` (repo root) and inside the app
  (`app/src/main/assets/privacy-policy.html`, shown offline from the Learn tab).
- **Host it for free with GitHub Pages:**
  1. Push this repo to GitHub.
  2. Repo → **Settings → Pages** → Source: `Deploy from a branch` → Branch: `main` → `/root` → Save.
  3. Your URL becomes: **https://chemyukti.github.io/nps-orbit/privacy-policy.html**
- That exact URL is already referenced in `MainActivity.kt` (`privacyPolicyUrl`). If your
  Pages URL differs, update that one line.
- Paste the URL into Play Console → **App content → Privacy policy**.

---

## 2. Data safety form (Play Console → App content → Data safety)
Answer it like this (matches how the app actually behaves):

| Question | Answer |
|---|---|
| Does your app collect or share user data? | **Yes** (because the Ads SDK does) |
| Data collected by **you** (the developer) | **None** — the app stores inputs only on-device |
| Data collected by **AdMob** | Device or other IDs (advertising ID) — for **Advertising / marketing** |
| Is data encrypted in transit? | **Yes** |
| Can users request deletion? | Data stays on-device; uninstalling removes it |
| Is data shared with third parties? | **Yes** — Google AdMob (ads) |

> The advertising ID is collected by the AdMob SDK, not by your code. You must still
> declare it. Add the **AD_ID** permission note below.

---

## 3. Ads
- AdMob **App ID** is set in `AndroidManifest.xml`: `ca-app-pub-8499432704301966~5291878755`
- Ad units (real, used in **release** builds):
  - Banner `ca-app-pub-8499432704301966/7338357516`
  - Rewarded `ca-app-pub-8499432704301966/2803220283`
  - Native `ca-app-pub-8499432704301966/7919815591`
- **Debug builds automatically use Google TEST ads** — never click your own live ads.
- On Android 13+, the `com.google.android.gms.permission.AD_ID` permission is added
  automatically by the Ads SDK. Declare "advertising ID" in the Data safety form (above).
- In Play Console → **App content → Ads**, answer **Yes, my app contains ads**.

---

## 4. Content rating
Play Console → **App content → Content rating** → questionnaire.
- Category: **Utility / Reference / Finance**
- No violence, no user-generated content, no gambling → expect **Everyone / PEGI 3**.

---

## 5. Build a signed release (AAB)
Google Play requires an **Android App Bundle (.aab)**.

1. In Android Studio: **Build → Generate Signed Bundle / APK → Android App Bundle**.
2. Create a new **keystore** (keep the `.jks` file and passwords safe — you need them
   for every future update) and finish the wizard.
3. Upload the resulting `app-release.aab` to Play Console.

The release build already has **R8** (code shrinking + obfuscation) and resource
shrinking enabled in `app/build.gradle`.

---

## 6. Store listing (suggested copy)
**App name:** NPS Orbit — Retirement & Pension Planner

**Short description (≤80 chars):**
> Plan your NPS retirement in simple language. Pension calculator + AI advisor.

**Full description:**
> NPS Orbit makes retirement planning simple for everyone.
>
> ✅ See how much money you'll have at 60 (Tier 1 & Tier 2)
> ✅ 2,000-scenario Monte Carlo simulation — realistic best/worst case
> ✅ AI Advisor suggests your personal FD / NPS / Mutual Fund mix
> ✅ Compare FD vs NPS vs Mutual Funds side by side
> ✅ Download your plan as a PDF
> ✅ 9 Indian languages + voice read-aloud
> ✅ Works offline · Clean, friendly design
>
> NPS Orbit is an educational calculator. Returns are assumptions, not guarantees.
> Please consult a SEBI-registered advisor before investing.

**Category:** Finance
**Tags:** NPS, pension, retirement, calculator, investment

---

## 7. Graphic assets you still need to create
- **App icon** 512×512 (a high-res version of `mipmap` icon)
- **Feature graphic** 1024×500
- **Phone screenshots** (min 2, 1080×1920 recommended) — capture Calculator, results,
  AI Advisor, Compare tabs
- (Optional) 7" / 10" tablet screenshots

---

## 8. Pre-launch checklist
- [ ] Privacy policy URL live and pasted in Play Console
- [ ] Data safety form completed (advertising ID declared)
- [ ] Content rating questionnaire done
- [ ] Ads declaration = Yes
- [ ] Target audience set (13+)
- [ ] Signed `.aab` uploaded
- [ ] Store listing text + graphics added
- [ ] Tested a release build on a real device with **test ads** first
