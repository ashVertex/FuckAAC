<div align="center">

  <p align="center">
    <img src="../../art/icon.png" width="128" alt="FuckAAC">
  </p>

  <h1 align="center">FuckAAC</h1>

  <p align="center">
    <strong>Your headphones, with the codec you choose. Always.</strong>
    <br />
    <em>Every time you connect Bluetooth headphones, Android picks the codec for you, and it often picks AAC. FuckAAC switches it instantly to the one you want: SBC, LDAC, aptX… with one button and nothing else to open.</em>
  </p>

  <p align="center">
    <a href="#funcionalidades"><b>Features</b></a> •
    <a href="#capturas"><b>Screenshots</b></a> •
    <a href="#descargar"><b>Download</b></a> •
    <a href="#puesta-en-marcha"><b>Getting started</b></a> •
    <a href="#idiomas"><b>Languages</b></a>
  </p>

  <div align="center">
    <img src="https://img.shields.io/badge/version-0.1-FF4A3D?style=for-the-badge&labelColor=0E0E10" alt="version 0.1" />
    <img src="https://img.shields.io/badge/Android-13%2B-FF4A3D?style=for-the-badge&labelColor=0E0E10&logo=android" alt="Android 13+" />
    <img src="https://img.shields.io/badge/Kotlin-no%20dependencies-FF4A3D?style=for-the-badge&labelColor=0E0E10&logo=kotlin" alt="Kotlin" />
    <a href="../../LICENSE"><img src="https://img.shields.io/badge/license-GPL--3.0-FF4A3D?style=for-the-badge&labelColor=0E0E10" alt="license GPL-3.0" /></a>
    <br />
    <img src="https://img.shields.io/badge/ads-0-F2F2F4?style=for-the-badge&labelColor=0E0E10" alt="ads" />
    <img src="https://img.shields.io/badge/trackers-0-F2F2F4?style=for-the-badge&labelColor=0E0E10" alt="trackers" />
    <img src="https://img.shields.io/badge/internet-not%20used-F2F2F4?style=for-the-badge&labelColor=0E0E10" alt="internet" />
    <img src="https://img.shields.io/badge/languages-7-F2F2F4?style=for-the-badge&labelColor=0E0E10" alt="languages" />
  </div>

  <p align="center">
    <a href="../../README.md">Español</a> ·
    <b>English</b> ·
    <a href="README.fr.md">Français</a> ·
    <a href="README.it.md">Italiano</a> ·
    <a href="README.de.md">Deutsch</a> ·
    <a href="README.pt.md">Português</a> ·
    <a href="README.ru.md">Русский</a>
  </p>

</div>

<hr />

> [!IMPORTANT]
> **Android only lets apps linked to each pair of headphones change the codec.** The first time you add a pair, Android will ask you to link it with FuckAAC: it's a one-time step per device, and without it the app can't do anything.

---

**FuckAAC** does one thing and does it well. It isn't an equalizer app or a panel with a hundred options nobody touches: it's a button. Turn it on, choose your codec once and forget about it, because the app acts on its own every time you connect your headphones, even when it's closed.

It's **simple** because everything that matters fits on one screen: a big button, a clear message and, if you want more, settings neatly organized in cards. It has a genuinely **modern design**, not a template: a dark theme built for phones, the Space Grotesk typeface, animations that follow every tap, haptic feedback, sheets you close with a swipe and seven accent colors to make it yours. And it **does what it promises**: after requesting the change, it checks that the codec was actually applied; if your headphones don't accept it, it falls back to SBC and tells you instead of failing silently.

All of that **free, without ads, forever**. FuckAAC has no paid version, no trackers, no third-party libraries, and it doesn't even ask for internet access: there's nothing to send anywhere.

```
you connect your headphones
  └─▶ Android wakes FuckAAC up ··· even if the app is closed
        └─▶ are they linked? ······· if not, you get a notice to add them
              └─▶ chosen codec ····· the device's own or the general one
                    ├─▶ applied and verified ──▶ done
                    └─▶ not supported ─────────▶ SBC + notice
```

---

## 📸 Screenshots

<div align="center" id="capturas">

<img src="../../art/screenshots/en/main.png" alt="Main screen: the button on and “AAC KILLED”" width="32%" />
<img src="../../art/screenshots/en/settings.png" alt="Settings: the codecs your phone and headphones support; the rest, greyed out" width="32%" />
<img src="../../art/screenshots/en/credits.png" alt="Credits: no ads, no trackers, free and open source" width="32%" />

</div>

---

## ✨ Features

<div align="center" id="funcionalidades">

<table>
  <tr>
    <td width="50%" valign="top">
      <div align="left">
        <h3>The codec you choose</h3>
        <ul>
          <li>SBC, LDAC, aptX, aptX HD, LC3, Opus and Samsung SSC</li>
          <li>The ones your phone or headphones don't support are greyed out, with the reason</li>
          <li>AAC is there too, set apart. Just in case. You must be kidding me</li>
          <li>If the codec fails, it falls back to SBC and tells you</li>
        </ul>
      </div>
    </td>
    <td width="50%" valign="top">
      <div align="left">
        <h3>LDAC your way</h3>
        <ul>
          <li>Automatic, Hi-Res, Maximum fidelity, Balanced and Stable</li>
          <li>Custom: sample rate, bits and quality, one by one</li>
          <li>Save your combinations as named presets</li>
          <li>Reorder them by dragging and delete them by swiping right</li>
        </ul>
      </div>
    </td>
  </tr>
  <tr>
    <td width="50%" valign="top">
      <div align="left">
        <h3>Every device, its own way</h3>
        <ul>
          <li>Add all your headphones, speakers and amplifiers</li>
          <li>Give each one its own codec and LDAC preset</li>
          <li>Set them up without connecting them: it applies next time</li>
          <li>The ones you don't set up use the general settings</li>
        </ul>
      </div>
    </td>
    <td width="50%" valign="top">
      <div align="left">
        <h3>Works on its own</h3>
        <ul>
          <li>Acts on connection, even when the app is closed</li>
          <li>No permanent service: Android wakes it up only when needed</li>
          <li>Tells you when you connect a new device (and you can turn it off)</li>
          <li>Helps you remove battery restrictions</li>
        </ul>
      </div>
    </td>
  </tr>
  <tr>
    <td width="50%" valign="top">
      <div align="left">
        <h3>Design</h3>
        <ul>
          <li>A big button with animations when turning on and off</li>
          <li>Dark theme, Space Grotesk typeface and seven accent colors</li>
          <li>Adjustable vibration from 0 to 100 %</li>
          <li>Sheets you close by swiping down</li>
        </ul>
      </div>
    </td>
    <td width="50%" valign="top">
      <div align="left">
        <h3>Truly yours</h3>
        <ul>
          <li>No ads, no trackers and no internet access</li>
          <li>Free and open source, forever</li>
          <li>In Spanish, English, French, Italian, German, Portuguese and Russian</li>
          <li>Accessible with TalkBack, including reordering and deleting</li>
        </ul>
      </div>
    </td>
  </tr>
</table>

</div>

---

## 📥 Download

<div align="center" id="descargar">

<table>
  <thead>
    <tr>
      <th align="center">Android 13 or later</th>
    </tr>
  </thead>
  <tbody>
    <tr>
      <td align="center">
        <img src="https://img.shields.io/badge/Coming%20soon-APK-FF4A3D?style=for-the-badge&labelColor=0E0E10" height="40" alt="Coming soon" />
        <br />
        <sub>In the meantime, you can build it yourself in a couple of minutes.</sub>
      </td>
    </tr>
  </tbody>
</table>

</div>

> [!NOTE]
> LDAC, aptX and the rest depend on your phone and your headphones, not on the app. Some headphones only offer LDAC if you enable it first in the manufacturer's app.

---

## 🚀 Getting started

<div id="puesta-en-marcha"></div>

**Requirements:**

* JDK 17 or later.
* Android SDK with platform 36 (for example, the one Android Studio installs).
* A phone with Android 13 or later and USB debugging enabled.

```bash
git clone https://github.com/ashVertex/FuckAAC.git
cd FuckAAC

# Build the app (on Windows: gradlew.bat assembleDebug)
./gradlew assembleDebug

# Install it on the phone connected over USB
adb install app/build/outputs/apk/debug/app-debug.apk
```

If Gradle can't find the SDK, create a `local.properties` file with the line `sdk.dir=` followed by your SDK path, or set the `ANDROID_HOME` variable.

**The first time:**

1. Open FuckAAC and accept the **Nearby devices** and **Notifications** permissions.
2. Open the settings (the gear at the top right) and tap **Add headphones**.
3. Choose your headphones and accept the link Android offers.
4. Choose the codec. From then on, FuckAAC applies it every time you connect them.

---

## 🗺️ Status

| Part | Status |
|---|---|
| Codec switch on connection | ✅ Tested on a Galaxy S25 with CMF Buds Pro 2 |
| Works with the app closed | ✅ Tested |
| Falls back to SBC with a notice if the codec fails | ✅ Tested |
| LDAC presets and custom presets | ✅ Tested |
| Per-device settings | 🔍 Done; still to be tested on a real connection |
| Seven languages | ✅ Done |
| Signed APK to download | ⏳ Pending |

---

## 🛠️ Architecture and development

```
           HeadphonesReceiver                 MainActivity · SettingsActivity
   (Android wakes it up on connection)        the button and the settings
                    │                                    │
                    └──────────────┬─────────────────────┘
                                   │
                             CodecSwitcher
        checks the link, requests the codec and verifies the result
                                   │
                  BluetoothA2dp.setCodecConfigPreference
```

Android has no public API to choose the codec, so FuckAAC uses the one the system's developer options use, which it reaches through reflection. Android only allows it for apps linked to the device through `CompanionDeviceManager`, which is why each pair of headphones is added once. The connection event arrives through a receiver declared in the manifest, with no background services.

| Area | Technology |
|---|---|
| Language | Kotlin |
| Interface | Android views, no AndroidX or external libraries |
| Versions | Minimum Android 13 (API 33), target API 36 |
| Build | Gradle 9 and Android Gradle Plugin 9 |

| File | What it does |
|---|---|
| `CodecSwitcher.kt` | Reads and changes the codec, and checks the change was applied |
| `HeadphonesReceiver.kt` | Receives a headphone connection and applies the codec |
| `Settings.kt` | General settings, per-device settings and LDAC presets |
| `SettingsActivity.kt` | The settings screen |
| `Sheet.kt` · `SwipeList.kt` | Swipeable sheets and lists you reorder and delete by swiping |

**Checks:**

```bash
./gradlew lintDebug
```

---

<div id="idiomas"></div>

## 🌍 Languages

| Language | README |
|---|---|
| Español | [README.md](../../README.md) |
| English | This document |
| Français | [README.fr.md](README.fr.md) |
| Italiano | [README.it.md](README.it.md) |
| Deutsch | [README.de.md](README.de.md) |
| Português | [README.pt.md](README.pt.md) |
| Русский | [README.ru.md](README.ru.md) |

The app uses your phone's language. You can also pick a different one just for FuckAAC in **Android Settings → Apps → FuckAAC → Language**.

---

## 📄 License

FuckAAC is free software licensed under the [GPL-3.0](../../LICENSE). You can use, study, modify and share it, including inside other projects, on two conditions:

- Keep the copyright notice: `Copyright (C) 2026 ashVertex · https://github.com/ashVertex/FuckAAC`.
- Publish the code of your version under the same license, GPL-3.0.

Nobody can take FuckAAC, close it and sell it as their own.

---

### Acknowledgements

FuckAAC builds on the work of these projects:

- [Space Grotesk](https://github.com/floriankarsten/space-grotesk), by Florian Karsten, the typeface of the whole app (SIL Open Font License 1.1).
- [Kotlin](https://kotlinlang.org) and its standard library, by JetBrains (Apache 2.0).
- The [Android Open Source Project](https://source.android.com), by Google (Apache 2.0).
- [Gradle](https://gradle.org) and the Android Gradle Plugin (Apache 2.0).

---

## ⚖️ Legal notice

- FuckAAC is an independent project and is not affiliated with Google, Sony, Qualcomm, Samsung, Nothing or Fraunhofer. Android is a trademark of Google LLC; LDAC, of Sony; aptX, of Qualcomm; AAC is a format developed by, among others, Fraunhofer IIS.
- FuckAAC uses a non-public Android feature. A system update could change or block it.
- The software is provided as is, without warranty.

---

<div align="center">
  <img src="../../art/icon.png" width="64" alt="FuckAAC">
  <br />
  <sub>Made by <a href="https://github.com/ashVertex">ashVertex</a></sub>
</div>
