<div align="center">

  <p align="center">
    <img src="../../art/icon.png" width="128" alt="FuckAAC">
  </p>

  <h1 align="center">FuckAAC</h1>

  <p align="center">
    <strong>Vos écouteurs, avec le codec que vous choisissez. Toujours.</strong>
    <br />
    <em>Chaque fois que vous connectez des écouteurs Bluetooth, Android choisit le codec à votre place, et il choisit souvent AAC. FuckAAC le remplace aussitôt par celui que vous voulez : SBC, LDAC, aptX… d’un seul bouton, sans rien ouvrir d’autre.</em>
  </p>

  <p align="center">
    <a href="#funcionalidades"><b>Fonctionnalités</b></a> •
    <a href="#capturas"><b>Captures</b></a> •
    <a href="#descargar"><b>Télécharger</b></a> •
    <a href="#puesta-en-marcha"><b>Démarrage</b></a> •
    <a href="#idiomas"><b>Langues</b></a>
  </p>

  <div align="center">
    <img src="https://img.shields.io/badge/version-1.0-FF4A3D?style=for-the-badge&labelColor=0E0E10" alt="version 1.0" />
    <img src="https://img.shields.io/badge/Android-13%2B-FF4A3D?style=for-the-badge&labelColor=0E0E10&logo=android" alt="Android 13+" />
    <img src="https://img.shields.io/badge/Kotlin-sans%20d%C3%A9pendances-FF4A3D?style=for-the-badge&labelColor=0E0E10&logo=kotlin" alt="Kotlin" />
    <a href="../../LICENSE"><img src="https://img.shields.io/badge/licence-GPL--3.0-FF4A3D?style=for-the-badge&labelColor=0E0E10" alt="licence GPL-3.0" /></a>
  </div>

  <p align="center">
    <a href="../../README.md">Español</a> ·
    <a href="README.en.md">English</a> ·
    <b>Français</b> ·
    <a href="README.it.md">Italiano</a> ·
    <a href="README.de.md">Deutsch</a> ·
    <a href="README.pt.md">Português</a> ·
    <a href="README.ru.md">Русский</a>
  </p>

</div>

<hr />

> [!IMPORTANT]
> **Android ne laisse changer le codec qu’aux applis associées à chaque paire d’écouteurs.** La première fois que vous en ajoutez, Android vous demandera de les associer à FuckAAC : c’est une étape unique par appareil, et sans elle l’appli ne peut rien faire.

---

**FuckAAC** fait une seule chose, et la fait bien. Ce n’est ni un égaliseur ni un panneau rempli d’options : c’est un bouton. On l’active, on choisit le codec une fois et l’appli s’occupe du reste : elle agit seule à chaque connexion de vos écouteurs, même fermée.

FuckAAC est né d’un besoin : trouver une alternative simple et efficace à AAC, le codec qu’Android choisit **toujours** par défaut, même si vous le changez dans les options pour les développeurs (à chaque déconnexion et reconnexion de l’appareil Bluetooth, il revient à AAC). Il m’a posé des problèmes sur toutes les enceintes et tous les écouteurs Bluetooth que j’ai eus : artefacts, compression forte dans les aigus et un son qui finit par ressembler à un MP3 à 128 kbit/s.

Elle est **simple**, parce que l’essentiel tient sur un seul écran : un grand bouton, un message clair et, si vous en voulez plus, des réglages rangés en cartes. Elle a un **design moderne** : thème sombre pensé pour le téléphone, police Space Grotesk, animations qui accompagnent chaque toucher, retour haptique, panneaux qui se ferment d’un glissement et sept couleurs d’accent ou une personnalisée. Et elle **fait ce qu’elle promet** : après avoir demandé le changement, elle vérifie que le codec a réellement été appliqué ; si les écouteurs le refusent, elle revient à SBC et prévient au lieu d’échouer en silence.

Tout cela **gratuitement, sans publicité et pour toujours**. FuckAAC n’a pas de version payante, pas de traqueurs, aucune bibliothèque tierce, et ne demande pas l’accès à Internet.

```
vous connectez vos écouteurs
  └─▶ Android réveille FuckAAC ··· même si l’appli est fermée
        └─▶ sont-ils associés ? ···· sinon, un avis pour les ajouter
              └─▶ codec choisi ····· celui de l’appareil ou le général
                    ├─▶ appliqué et vérifié ──▶ terminé
                    └─▶ non pris en charge ──▶ SBC + avis
```

---

## 📸 Captures

<div align="center" id="capturas">

<img src="../../art/screenshots/fr/main.png" alt="Écran principal : le bouton activé et « AAC KILLED »" width="32%" />
<img src="../../art/screenshots/fr/settings.png" alt="Réglages : les codecs pris en charge par le téléphone et les écouteurs ; les autres, grisés" width="32%" />
<img src="../../art/screenshots/fr/credits.png" alt="Crédits : sans publicité ni traqueurs, gratuit et open source" width="32%" />

</div>

---

## ✨ Fonctionnalités

<div align="center" id="funcionalidades">

<table>
  <tr>
    <td width="50%" valign="top">
      <div align="left">
        <h3>Le codec de votre choix</h3>
        <ul>
          <li>SBC, LDAC, aptX, aptX HD, LC3, Opus et Samsung SSC</li>
          <li>Ceux que votre téléphone ou vos écouteurs ne prennent pas en charge sont grisés, avec la raison</li>
          <li>AAC est aussi disponible, séparé des autres</li>
          <li>Si le codec échoue, retour à SBC avec un avis</li>
        </ul>
      </div>
    </td>
    <td width="50%" valign="top">
      <div align="left">
        <h3>LDAC sur mesure</h3>
        <ul>
          <li>Automatique, Hi-Res, Fidélité maximale, Équilibré et Stable</li>
          <li>Personnalisé : fréquence, bits et qualité, un par un</li>
          <li>Enregistrez vos combinaisons comme préréglages nommés</li>
          <li>Réorganisez-les en les faisant glisser, supprimez-les d’un glissement vers la droite</li>
        </ul>
      </div>
    </td>
  </tr>
  <tr>
    <td width="50%" valign="top">
      <div align="left">
        <h3>Chaque appareil à sa façon</h3>
        <ul>
          <li>Ajoutez tous vos écouteurs, enceintes et amplificateurs</li>
          <li>Donnez à chacun son codec et son préréglage LDAC</li>
          <li>Configurez-les sans les connecter : appliqué à la prochaine connexion</li>
          <li>Ceux que vous ne configurez pas utilisent les réglages généraux</li>
        </ul>
      </div>
    </td>
    <td width="50%" valign="top">
      <div align="left">
        <h3>Elle fonctionne seule</h3>
        <ul>
          <li>Agit à la connexion, même appli fermée</li>
          <li>Aucun service permanent : Android la réveille seulement quand il faut</li>
          <li>Vous prévient quand vous connectez un nouvel appareil (désactivable)</li>
          <li>Vous aide à lever les restrictions de batterie</li>
        </ul>
      </div>
    </td>
  </tr>
  <tr>
    <td width="50%" valign="top">
      <div align="left">
        <h3>Design</h3>
        <ul>
          <li>Un grand bouton animé à l’activation et à la désactivation</li>
          <li>Thème sombre, police Space Grotesk et sept couleurs d’accent ou une personnalisée</li>
          <li>Vibration réglable de 0 à 100 %</li>
          <li>Panneaux qui se ferment en glissant vers le bas</li>
        </ul>
      </div>
    </td>
    <td width="50%" valign="top">
      <div align="left">
        <h3>Confidentialité et accessibilité</h3>
        <ul>
          <li>Sans publicité, sans traqueurs et sans accès à Internet</li>
          <li>Gratuite et open source, pour toujours</li>
          <li>En espagnol, anglais, français, italien, allemand, portugais et russe</li>
          <li>Accessible avec TalkBack, y compris pour réorganiser et supprimer</li>
        </ul>
      </div>
    </td>
  </tr>
</table>

</div>

---

## 📥 Télécharger

<div align="center" id="descargar">

<table>
  <thead>
    <tr>
      <th align="center">Android 13 ou ultérieur</th>
    </tr>
  </thead>
  <tbody>
    <tr>
      <td align="center">
        <a href="https://github.com/ashVertex/FuckAAC/releases/latest"><img src="https://img.shields.io/badge/T%C3%A9l%C3%A9charger-APK-FF4A3D?style=for-the-badge&labelColor=0E0E10" height="40" alt="Télécharger" /></a>
        <br />
        <sub>Récupérez la dernière version dans Releases. Android vous demandera d’autoriser l’installation. Vous pouvez aussi la compiler à partir du code source.</sub>
      </td>
    </tr>
  </tbody>
</table>

</div>

> [!NOTE]
> LDAC, aptX et les autres dépendent de votre téléphone et de vos écouteurs, pas de l’appli. Certains écouteurs ne proposent LDAC que si vous l’activez d’abord dans l’appli du fabricant.

---

## 🚀 Démarrage

<div id="puesta-en-marcha"></div>

**Prérequis :**

* JDK 17 ou ultérieur.
* SDK Android avec la plateforme 36 (par exemple celui qu’installe Android Studio).
* Un téléphone sous Android 13 ou ultérieur avec le débogage USB activé.

```bash
git clone https://github.com/ashVertex/FuckAAC.git
cd FuckAAC

# Compiler l’appli (sous Windows : gradlew.bat assembleDebug)
./gradlew assembleDebug

# L’installer sur le téléphone branché en USB
adb install app/build/outputs/apk/debug/app-debug.apk
```

Si Gradle ne trouve pas le SDK, créez un fichier `local.properties` avec la ligne `sdk.dir=` suivie du chemin de votre SDK, ou définissez la variable `ANDROID_HOME`.

**La première fois :**

1. Ouvrez FuckAAC et acceptez les autorisations **Appareils à proximité** et **Notifications**.
2. Ouvrez les réglages (l’engrenage en haut à droite) et touchez **Ajouter des écouteurs**.
3. Choisissez vos écouteurs et acceptez l’association proposée par Android.
4. Choisissez le codec. Dès lors, FuckAAC l’applique à chaque connexion.

---

## 🗺️ État

| Partie | État |
|---|---|
| Changement de codec à la connexion | ✅ Testé sur Samsung Galaxy S25 avec CMF Buds Pro 2 |
| Fonctionnement appli fermée | ✅ Testé |
| Retour à SBC avec avis si le codec échoue | ✅ Testé |
| Préréglages LDAC et préréglages personnels | ✅ Testé |
| Réglages par appareil | ✅ Testé |
| Thème clair et sombre, couleur d’accent personnalisée | ✅ Testé |
| Sept langues | ✅ Fait |
| APK signé à télécharger | ✅ Publié : v1.0 |

---

## 🛠️ Architecture et développement

```
           HeadphonesReceiver                 MainActivity · SettingsActivity
   (Android le réveille à la connexion)        le bouton et les réglages
                    │                                    │
                    └──────────────┬─────────────────────┘
                                   │
                             CodecSwitcher
        vérifie l’association, demande le codec et contrôle le résultat
                                   │
                  BluetoothA2dp.setCodecConfigPreference
```

Android n’offre aucune API publique pour choisir le codec : FuckAAC utilise donc celle des options pour les développeurs du système, qu’il atteint par réflexion. Android ne l’autorise qu’aux applis associées à l’appareil via `CompanionDeviceManager`, d’où l’ajout unique de chaque paire d’écouteurs. L’événement de connexion arrive par un récepteur déclaré dans le manifeste, sans service en arrière-plan.

| Domaine | Technologie |
|---|---|
| Langage | Kotlin |
| Interface | Vues Android, sans AndroidX ni bibliothèques externes |
| Versions | Minimum Android 13 (API 33), cible API 36 |
| Compilation | Gradle 9 et Android Gradle Plugin 9 |

| Fichier | Rôle |
|---|---|
| `CodecSwitcher.kt` | Lit et change le codec, et vérifie que le changement est appliqué |
| `HeadphonesReceiver.kt` | Reçoit la connexion d’écouteurs et applique le codec |
| `Settings.kt` | Réglages généraux, par appareil et préréglages LDAC |
| `SettingsActivity.kt` | L’écran des réglages |
| `Sheet.kt` · `SwipeList.kt` | Panneaux à glisser et listes qu’on réorganise et supprime d’un glissement |

**Vérification :**

```bash
./gradlew lintDebug
```

---

<div id="idiomas"></div>

## 🌍 Langues

| Langue | README |
|---|---|
| Español | [README.md](../../README.md) |
| English | [README.en.md](README.en.md) |
| Français | Ce document |
| Italiano | [README.it.md](README.it.md) |
| Deutsch | [README.de.md](README.de.md) |
| Português | [README.pt.md](README.pt.md) |
| Русский | [README.ru.md](README.ru.md) |

L’appli utilise la langue du téléphone. Vous pouvez aussi en choisir une autre uniquement pour FuckAAC dans **Paramètres Android → Applications → FuckAAC → Langue**.

---

## 📄 Licence

FuckAAC est un logiciel libre sous licence [GPL-3.0](../../LICENSE). Vous pouvez l’utiliser, l’étudier, le modifier et le partager, y compris dans d’autres projets, à deux conditions :

- Conserver l’avis de copyright : `Copyright (C) 2026 ashVertex · https://github.com/ashVertex/FuckAAC`.
- Publier le code de votre version sous la même licence, GPL-3.0.

---

### Remerciements

FuckAAC s’appuie sur le travail de ces projets :

- [Space Grotesk](https://github.com/floriankarsten/space-grotesk), de Florian Karsten, la police de toute l’appli (SIL Open Font License 1.1).
- [Kotlin](https://kotlinlang.org) et sa bibliothèque standard, de JetBrains (Apache 2.0).
- L’[Android Open Source Project](https://source.android.com), de Google (Apache 2.0).
- [Gradle](https://gradle.org) et l’Android Gradle Plugin (Apache 2.0).

---

## ⚖️ Mentions légales

- FuckAAC est un projet indépendant, sans lien avec Google, Sony, Qualcomm, Samsung, Nothing ou Fraunhofer. Android est une marque de Google LLC ; LDAC, de Sony ; aptX, de Qualcomm ; AAC est un format développé notamment par le Fraunhofer IIS.
- FuckAAC utilise une fonction non publique d’Android. Une mise à jour du système pourrait la modifier ou la bloquer.
- Le logiciel est fourni tel quel, sans garantie.

---

<div align="center">
  <img src="../../art/icon.png" width="64" alt="FuckAAC">
  <br />
  <sub>Créé par <a href="https://github.com/ashVertex">ashVertex</a></sub>
</div>
