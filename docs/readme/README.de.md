<div align="center">

  <p align="center">
    <img src="../../art/icon.png" width="128" alt="FuckAAC">
  </p>

  <h1 align="center">FuckAAC</h1>

  <p align="center">
    <strong>Deine Kopfhörer, mit dem Codec deiner Wahl. Immer.</strong>
    <br />
    <em>Jedes Mal, wenn du Bluetooth-Kopfhörer verbindest, wählt Android den Codec für dich – und oft ist es AAC. FuckAAC wechselt sofort zu dem, den du willst: SBC, LDAC, aptX … mit einem Knopf, ohne sonst etwas zu öffnen.</em>
  </p>

  <p align="center">
    <a href="#funcionalidades"><b>Funktionen</b></a> •
    <a href="#capturas"><b>Screenshots</b></a> •
    <a href="#descargar"><b>Download</b></a> •
    <a href="#puesta-en-marcha"><b>Erste Schritte</b></a> •
    <a href="#idiomas"><b>Sprachen</b></a>
  </p>

  <div align="center">
    <img src="https://img.shields.io/badge/Version-1.0-FF4A3D?style=for-the-badge&labelColor=0E0E10" alt="Version 1.0" />
    <img src="https://img.shields.io/badge/Android-13%2B-FF4A3D?style=for-the-badge&labelColor=0E0E10&logo=android" alt="Android 13+" />
    <img src="https://img.shields.io/badge/Kotlin-keine%20Abh%C3%A4ngigkeiten-FF4A3D?style=for-the-badge&labelColor=0E0E10&logo=kotlin" alt="Kotlin" />
    <a href="../../LICENSE"><img src="https://img.shields.io/badge/Lizenz-GPL--3.0-FF4A3D?style=for-the-badge&labelColor=0E0E10" alt="Lizenz GPL-3.0" /></a>
  </div>

  <p align="center">
    <a href="../../README.md">Español</a> ·
    <a href="README.en.md">English</a> ·
    <a href="README.fr.md">Français</a> ·
    <a href="README.it.md">Italiano</a> ·
    <b>Deutsch</b> ·
    <a href="README.pt.md">Português</a> ·
    <a href="README.ru.md">Русский</a>
  </p>

</div>

<hr />

> [!IMPORTANT]
> **Android erlaubt den Codec-Wechsel nur Apps, die mit dem jeweiligen Kopfhörer verknüpft sind.** Wenn du zum ersten Mal Kopfhörer hinzufügst, fragt Android, ob du sie mit FuckAAC verknüpfen willst: ein einmaliger Schritt pro Gerät, ohne den die App nichts tun kann.

---

**FuckAAC** macht eine einzige Sache, und die macht es gut. Es ist kein Equalizer und kein Panel voller Optionen: Es ist ein Knopf. Einschalten, einmal den Codec wählen, und die App erledigt den Rest: Sie handelt von selbst, jedes Mal wenn du deine Kopfhörer verbindest, auch wenn sie geschlossen ist.

FuckAAC ist aus einem Bedürfnis entstanden: eine einfache und wirksame Alternative zu AAC, dem Codec, den Android **immer** standardmäßig wählt, auch wenn du ihn in den Entwickleroptionen änderst (bei jedem Trennen und erneuten Verbinden des Bluetooth-Geräts springt er zurück auf AAC). Er hat mir mit jedem Bluetooth-Lautsprecher und jedem Kopfhörer Probleme gemacht, den ich hatte: Artefakte, starke Kompression in den Höhen und ein Klang wie ein MP3 mit 128 kbit/s.

Sie ist **einfach**, weil alles Wichtige auf einen Bildschirm passt: ein großer Knopf, eine klare Meldung und, wenn du mehr willst, Einstellungen übersichtlich in Karten. Sie hat ein **modernes Design**: ein dunkles Theme fürs Handy, die Schrift Space Grotesk, Animationen bei jedem Tippen, haptisches Feedback, Fenster, die man mit einem Wisch schließt, und sieben Akzentfarben oder eine eigene. Und sie **hält, was sie verspricht**: Nach dem Wechsel prüft sie, ob der Codec tatsächlich angewendet wurde; akzeptieren die Kopfhörer ihn nicht, geht sie zurück zu SBC und gibt Bescheid, statt still zu scheitern.

Und das alles **kostenlos, ohne Werbung und für immer**. FuckAAC hat keine Bezahlversion, keine Tracker, keine Bibliotheken von Drittanbietern und fragt nicht nach Internetzugriff.

```
du verbindest deine Kopfhörer
  └─▶ Android weckt FuckAAC ········ auch wenn die App geschlossen ist
        └─▶ verknüpft? ·············· wenn nicht, ein Hinweis zum Hinzufügen
              └─▶ gewählter Codec ··· der des Geräts oder der allgemeine
                    ├─▶ angewendet und geprüft ──▶ fertig
                    └─▶ nicht unterstützt ───────▶ SBC + Hinweis
```

---

## 📸 Screenshots

<div align="center" id="capturas">

<img src="../../art/screenshots/de/main.png" alt="Startbildschirm: der Knopf an und „AAC KILLED“" width="32%" />
<img src="../../art/screenshots/de/settings.png" alt="Einstellungen: die Codecs, die Handy und Kopfhörer unterstützen; der Rest ausgegraut" width="32%" />
<img src="../../art/screenshots/de/credits.png" alt="Credits: keine Werbung, keine Tracker, kostenlos und Open Source" width="32%" />

</div>

---

## ✨ Funktionen

<div align="center" id="funcionalidades">

<table>
  <tr>
    <td width="50%" valign="top">
      <div align="left">
        <h3>Der Codec deiner Wahl</h3>
        <ul>
          <li>SBC, LDAC, aptX, aptX HD, LC3, Opus und Samsung SSC</li>
          <li>Was dein Handy oder deine Kopfhörer nicht können, ist ausgegraut – mit Grund</li>
          <li>AAC ist ebenfalls verfügbar, getrennt von den anderen</li>
          <li>Klappt der Codec nicht, geht es zurück zu SBC mit Hinweis</li>
        </ul>
      </div>
    </td>
    <td width="50%" valign="top">
      <div align="left">
        <h3>LDAC nach Maß</h3>
        <ul>
          <li>Automatisch, Hi-Res, Maximale Klangtreue, Ausgewogen und Stabil</li>
          <li>Benutzerdefiniert: Abtastrate, Bits und Qualität einzeln</li>
          <li>Speichere deine Kombinationen als benannte Voreinstellungen</li>
          <li>Ordne sie per Ziehen und lösche sie mit einem Wisch nach rechts</li>
        </ul>
      </div>
    </td>
  </tr>
  <tr>
    <td width="50%" valign="top">
      <div align="left">
        <h3>Jedes Gerät auf seine Art</h3>
        <ul>
          <li>Füge all deine Kopfhörer, Lautsprecher und Verstärker hinzu</li>
          <li>Gib jedem seinen eigenen Codec und seine LDAC-Voreinstellung</li>
          <li>Richte sie ein, ohne sie zu verbinden: Es gilt ab der nächsten Verbindung</li>
          <li>Nicht eingerichtete Geräte nutzen die allgemeinen Einstellungen</li>
        </ul>
      </div>
    </td>
    <td width="50%" valign="top">
      <div align="left">
        <h3>Läuft von allein</h3>
        <ul>
          <li>Handelt beim Verbinden, auch bei geschlossener App</li>
          <li>Kein Dauerdienst: Android weckt sie nur, wenn es nötig ist</li>
          <li>Meldet sich, wenn du ein neues Gerät verbindest (abschaltbar)</li>
          <li>Hilft dir, Akku-Einschränkungen aufzuheben</li>
        </ul>
      </div>
    </td>
  </tr>
  <tr>
    <td width="50%" valign="top">
      <div align="left">
        <h3>Design</h3>
        <ul>
          <li>Ein großer Knopf mit Animationen beim Ein- und Ausschalten</li>
          <li>Dunkles Theme, Schrift Space Grotesk und sieben Akzentfarben oder eine eigene</li>
          <li>Vibration einstellbar von 0 bis 100 %</li>
          <li>Fenster, die man nach unten wegwischt</li>
        </ul>
      </div>
    </td>
    <td width="50%" valign="top">
      <div align="left">
        <h3>Datenschutz und Barrierefreiheit</h3>
        <ul>
          <li>Keine Werbung, keine Tracker und kein Internetzugriff</li>
          <li>Kostenlos und Open Source, für immer</li>
          <li>Auf Spanisch, Englisch, Französisch, Italienisch, Deutsch, Portugiesisch und Russisch</li>
          <li>Mit TalkBack bedienbar, auch zum Sortieren und Löschen</li>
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
      <th align="center">Android 13 oder neuer</th>
    </tr>
  </thead>
  <tbody>
    <tr>
      <td align="center">
        <a href="https://github.com/ashVertex/FuckAAC/releases/latest"><img src="https://img.shields.io/badge/Herunterladen-APK-FF4A3D?style=for-the-badge&labelColor=0E0E10" height="40" alt="Herunterladen" /></a>
        <br />
        <sub>Die neueste Version gibt es unter Releases. Android fragt, ob du die Installation erlauben willst. Du kannst sie auch aus dem Quellcode bauen.</sub>
      </td>
    </tr>
  </tbody>
</table>

</div>

> [!NOTE]
> LDAC, aptX und Co. hängen von deinem Handy und deinen Kopfhörern ab, nicht von der App. Manche Kopfhörer bieten LDAC nur an, wenn du es vorher in der App des Herstellers aktivierst.

---

## 🚀 Erste Schritte

<div id="puesta-en-marcha"></div>

**Voraussetzungen:**

* JDK 17 oder neuer.
* Android SDK mit Plattform 36 (zum Beispiel das von Android Studio).
* Ein Handy mit Android 13 oder neuer und aktiviertem USB-Debugging.

```bash
git clone https://github.com/ashVertex/FuckAAC.git
cd FuckAAC

# App bauen (unter Windows: gradlew.bat assembleDebug)
./gradlew assembleDebug

# Auf dem per USB verbundenen Handy installieren
adb install app/build/outputs/apk/debug/app-debug.apk
```

Findet Gradle das SDK nicht, lege eine Datei `local.properties` mit der Zeile `sdk.dir=` und dem Pfad deines SDK an oder setze die Variable `ANDROID_HOME`.

**Beim ersten Mal:**

1. Öffne FuckAAC und erlaube **Geräte in der Nähe** und **Benachrichtigungen**.
2. Öffne die Einstellungen (Zahnrad oben rechts) und tippe auf **Kopfhörer hinzufügen**.
3. Wähle deine Kopfhörer und bestätige die Verknüpfung, die Android vorschlägt.
4. Wähle den Codec. Ab dann wendet FuckAAC ihn bei jeder Verbindung an.

---

## 🗺️ Stand

| Teil | Stand |
|---|---|
| Codec-Wechsel beim Verbinden | ✅ Getestet auf Samsung Galaxy S25 mit CMF Buds Pro 2 |
| Funktioniert bei geschlossener App | ✅ Getestet |
| Zurück zu SBC mit Hinweis, wenn der Codec scheitert | ✅ Getestet |
| LDAC-Voreinstellungen und eigene Voreinstellungen | ✅ Getestet |
| Einstellungen pro Gerät | ✅ Getestet |
| Helles und dunkles Design, eigene Akzentfarbe | ✅ Getestet |
| Sieben Sprachen | ✅ Fertig |
| Signierte APK zum Download | ✅ Veröffentlicht: v1.0 |

---

## 🛠️ Architektur und Entwicklung

```
           HeadphonesReceiver                 MainActivity · SettingsActivity
   (Android weckt ihn beim Verbinden)          der Knopf und die Einstellungen
                    │                                    │
                    └──────────────┬─────────────────────┘
                                   │
                             CodecSwitcher
      prüft die Verknüpfung, fordert den Codec an und prüft das Ergebnis
                                   │
                  BluetoothA2dp.setCodecConfigPreference
```

Android bietet keine öffentliche API zur Codec-Wahl. FuckAAC nutzt deshalb die der Entwickleroptionen des Systems, die es per Reflection erreicht. Android erlaubt sie nur Apps, die über `CompanionDeviceManager` mit dem Gerät verknüpft sind – deshalb fügt man jeden Kopfhörer einmal hinzu. Das Verbindungsereignis kommt über einen im Manifest deklarierten Receiver, ganz ohne Hintergrunddienste.

| Bereich | Technik |
|---|---|
| Sprache | Kotlin |
| Oberfläche | Android-Views, ohne AndroidX oder externe Bibliotheken |
| Versionen | Mindestens Android 13 (API 33), Ziel API 36 |
| Build | Gradle 9 und Android Gradle Plugin 9 |

| Datei | Aufgabe |
|---|---|
| `CodecSwitcher.kt` | Liest und ändert den Codec und prüft, ob der Wechsel angewendet wurde |
| `HeadphonesReceiver.kt` | Empfängt die Kopfhörer-Verbindung und wendet den Codec an |
| `Settings.kt` | Allgemeine Einstellungen, pro Gerät und LDAC-Voreinstellungen |
| `SettingsActivity.kt` | Der Einstellungsbildschirm |
| `Sheet.kt` · `SwipeList.kt` | Wischbare Fenster und Listen zum Sortieren und Löschen per Wisch |

**Prüfung:**

```bash
./gradlew lintDebug
```

---

<div id="idiomas"></div>

## 🌍 Sprachen

| Sprache | README |
|---|---|
| Español | [README.md](../../README.md) |
| English | [README.en.md](README.en.md) |
| Français | [README.fr.md](README.fr.md) |
| Italiano | [README.it.md](README.it.md) |
| Deutsch | Dieses Dokument |
| Português | [README.pt.md](README.pt.md) |
| Русский | [README.ru.md](README.ru.md) |

Die App nutzt die Sprache deines Handys. Du kannst auch nur für FuckAAC eine andere wählen unter **Android-Einstellungen → Apps → FuckAAC → Sprache**.

---

## 📄 Lizenz

FuckAAC ist freie Software unter der [GPL-3.0](../../LICENSE). Du darfst sie nutzen, untersuchen, verändern und weitergeben, auch in anderen Projekten, unter zwei Bedingungen:

- Den Copyright-Hinweis beibehalten: `Copyright (C) 2026 ashVertex · https://github.com/ashVertex/FuckAAC`.
- Den Code deiner Version unter derselben Lizenz, GPL-3.0, veröffentlichen.

---

### Danksagung

FuckAAC baut auf der Arbeit dieser Projekte auf:

- [Space Grotesk](https://github.com/floriankarsten/space-grotesk) von Florian Karsten, die Schrift der ganzen App (SIL Open Font License 1.1).
- [Kotlin](https://kotlinlang.org) und seine Standardbibliothek von JetBrains (Apache 2.0).
- Das [Android Open Source Project](https://source.android.com) von Google (Apache 2.0).
- [Gradle](https://gradle.org) und das Android Gradle Plugin (Apache 2.0).

---

## ⚖️ Rechtliche Hinweise

- FuckAAC ist ein unabhängiges Projekt und steht in keiner Verbindung zu Google, Sony, Qualcomm, Samsung, Nothing oder Fraunhofer. Android ist eine Marke von Google LLC; LDAC von Sony; aptX von Qualcomm; AAC ist ein Format, das unter anderem vom Fraunhofer IIS entwickelt wurde.
- FuckAAC nutzt eine nicht öffentliche Android-Funktion. Ein System-Update könnte sie ändern oder sperren.
- Die Software wird ohne Gewähr bereitgestellt.

---

<div align="center">
  <img src="../../art/icon.png" width="64" alt="FuckAAC">
  <br />
  <sub>Gemacht von <a href="https://github.com/ashVertex">ashVertex</a></sub>
</div>
