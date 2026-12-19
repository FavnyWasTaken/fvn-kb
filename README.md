<div align="center">

# fvn-kb

**A minimal Android tablet keyboard styled after Gboard — zero bloat, zero internet, zero nonsense.**

![APK Size](https://img.shields.io/badge/APK-~162%20KB-A8C8FB?style=for-the-badge&logo=android&logoColor=1E1F21)
![Languages](https://img.shields.io/badge/Languages-RU%20%7C%20EN-38393B?style=for-the-badge)
![Android](https://img.shields.io/badge/Android-8.0%2B%20(API%2026)-454746?style=for-the-badge)
![Kotlin](https://img.shields.io/badge/Kotlin-Pure%20SDK-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)

![GitHub Actions](https://img.shields.io/github/actions/workflow/status/FavnyWasTaken/fvn-kb/build.yml?style=flat-square&label=build)
![Release](https://img.shields.io/github/v/release/FavnyWasTaken/fvn-kb?style=flat-square&color=A8C8FB)
![Dependencies](https://img.shields.io/badge/dependencies-0-brightgreen?style=flat-square)
![Permissions](https://img.shields.io/badge/internet-none-lightgrey?style=flat-square)

</div>

---

## What is this

`fvn-kb` is a lightweight Android keyboard built on the pure Android SDK (`InputMethodService`). No Jetpack Compose, no AppCompat, no Material, no external libs. Every shape and icon is drawn via code (`GradientDrawable` + vector XML). After R8 shrinking, the release APK weighs just **162 KB**.

> [!NOTE]
> It intentionally ships with **only two languages: Russian (RU) and English (EN)**. And tbh, there's **no app UI, no settings screen, and no launcher icon** — just the keyboard itself.

---

## Features

| What | Details |
| :--- | :--- |
| **Size** | Release APK is **162 KB** (R8 + `shrinkResources`) |
| **Languages** | Only **RU** and **EN** |
| **Layout** | 4-row tablet grid matched to Gboard proportions, dark theme (`#1E1F21` / `#38393B` / `#454746` / `#A8C8FB`) |
| **Numbers** | No extra 5th row — digits `1–0` are tucked as hints on the top row (`й–з` / `q–p`) and typed via long-press |
| **The `Ё` key** | Long-press <kbd>е</kbd> pops up `ё`, `е`, `5` (respects `Shift` / `Caps Lock`) |
| **Layers** | 5 layers: `RU`, `EN`, `?123`, `=\<`, `1234` (3×4 numpad + math ops) |
| **Controls** | <kbd>Tab</kbd> types `\t`, <kbd>◀</kbd> <kbd>▶</kbd> move the cursor, <kbd>Backspace</kbd> & arrows repeat when held |
| **Enter** | Respects `EditorInfo.imeOptions` (turns into a search icon in search bars) |
| **Clipboard** | Local history (`clipboard.json`), **Pin** / **Delete**, auto-wipes unpinned items after **10 min** |
| **Privacy** | 0 network permissions, 0 trackers, 0 dependencies |

---

## Setup

There's **no launcher icon or settings screen** cuz it's purely a keyboard service — you just turn it on in Android settings:

1. Grab the latest `app-release.apk` from [**Releases**](../../releases) and install it.
2. Head into your device settings:

```text
Settings → System → Languages & input → On-screen keyboard → Manage keyboards → fvn-kb
```

3. Flip the **`fvn-kb`** toggle on.
4. Tap any text field and switch to **`fvn-kb`** using the little keyboard icon in the corner.

> [!TIP]
> Menu names vary slightly depending on your ROM — if you can't find it, just search **"On-screen keyboard"** or **"Input method"** in Settings.

> [!IMPORTANT]
> **Updating:** CI generates a fresh signing keystore on every run, so you'll need to uninstall the old `fvn-kb` before installing a new build.

---

## Layers

```text
1. RU      — ЙЦУКЕН + Tab / Caps Lock / Shift / Enter + digits 1–0 (long-press) + popup ё on «е»
2. EN      — QWERTY + Tab / Caps Lock / Shift / Enter + digits 1–0 (long-press)
3. ?123    — digits 1–0 and common symbols (@, #, ₽/$, _, &, -, +, (, ), *, ", ', :, ;, !, ?, ,, ., /)
4. =\<     — extra symbols (~, `, |, •, √, π, ÷, ×, §, ∆, £, €, $, ¢, ^, °, =, {, }, %, ©, ®, ™, ✓, [, ], <, >, \)
5. 1234    — 3×4 numpad + math operators (+, -, *, /, =)
```

---

## Project layout

```text
fvn-kb/
├── .github/workflows/build.yml        # CI build (Gradle 8.7) + auto-publish to Releases
├── app/
│   ├── build.gradle                   # minSdk 26, targetSdk 33, R8, shrinkResources
│   ├── proguard-rules.pro             # Minimal keep rule for KeyboardService
│   └── src/main/
│       ├── AndroidManifest.xml        # InputMethodService only (no Activity)
│       ├── java/com/fvn/kb/
│       │   ├── KeyboardService.kt     # IME service, commits text, Enter/Search, clipboard listener
│       │   ├── KeyboardView.kt        # Rendering, Gboard proportions (KeyRow), popup, long-press, repeat
│       │   ├── Layouts.kt             # All 5 layer matrices with exact key weights
│       │   ├── ClipboardStore.kt      # Local clipboard.json storage + 10-min auto-prune
│       │   ├── ClipboardPanel.kt      # Clipboard overlay UI
│       │   └── Ui.kt                  # Palette, dp helpers, programmatic drawables
│       └── res/
│           ├── drawable/              # Vector XML icons (no PNGs)
│           ├── values/strings.xml
│           └── xml/method.xml
├── build.gradle
├── gradle.properties
└── settings.gradle
```

---

## Building

Builds **without `gradle-wrapper.jar`** in GitHub Actions via `gradle/actions/setup-gradle@v4` (Gradle 8.7, Temurin JDK 17). If you wanna build it locally:

```bash
keytool -genkeypair \
  -keystore app/release.keystore \
  -alias fvn -keyalg RSA -keysize 2048 -validity 10000 \
  -storepass fvnkbpass -keypass fvnkbpass \
  -dname "CN=fvn-kb, O=fvn, C=US"

gradle assembleRelease --no-daemon
```

Output lands here:

```text
app/build/outputs/apk/release/app-release.apk
```

<details>
<summary><b>Tech specs</b></summary>

<br>

- **Package:** `com.fvn.kb`
- **minSdk / targetSdk / compileSdk:** `26 / 33 / 34`
- **AGP / Kotlin / Gradle:** `8.3.2 / 1.9.23 / 8.7`
- **AndroidX / Compose / Material:** `false` (pure Android SDK)
- **Clipboard file:** `context.filesDir/clipboard.json` (`id`, `text`, `timestamp`, `isPinned`)
- **Unpinned clip TTL:** `600_000` ms (10 minutes)

</details>
