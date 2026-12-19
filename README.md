<div align="center">

  <p align="center">
    <img src="art/icon.png" width="128" alt="FuckAAC">
  </p>

  <h1 align="center">FuckAAC</h1>

  <p align="center">
    <strong>Tus auriculares, con el códec que tú elijas. Siempre.</strong>
    <br />
    <em>Cada vez que conectas unos auriculares Bluetooth, Android decide el códec por ti, y muchas veces elige AAC. FuckAAC lo cambia al instante por el que tú quieras: SBC, LDAC, aptX… con un botón y sin tener que abrir nada más.</em>
  </p>

  <p align="center">
    <a href="#funcionalidades"><b>Funcionalidades</b></a> •
    <a href="#capturas"><b>Capturas</b></a> •
    <a href="#descargar"><b>Descargar</b></a> •
    <a href="#puesta-en-marcha"><b>Puesta en marcha</b></a> •
    <a href="#idiomas"><b>Idiomas</b></a>
  </p>

  <div align="center">
    <img src="https://img.shields.io/badge/versi%C3%B3n-0.1-FF4A3D?style=for-the-badge&labelColor=0E0E10" alt="Versión 0.1" />
    <img src="https://img.shields.io/badge/Android-13%2B-FF4A3D?style=for-the-badge&labelColor=0E0E10&logo=android" alt="Android 13 o superior" />
    <img src="https://img.shields.io/badge/Kotlin-sin%20dependencias-FF4A3D?style=for-the-badge&labelColor=0E0E10&logo=kotlin" alt="Kotlin, sin dependencias" />
    <a href="LICENSE"><img src="https://img.shields.io/badge/licencia-GPL--3.0-FF4A3D?style=for-the-badge&labelColor=0E0E10" alt="Licencia GPL-3.0" /></a>
    <br />
    <img src="https://img.shields.io/badge/anuncios-0-F2F2F4?style=for-the-badge&labelColor=0E0E10" alt="Sin anuncios" />
    <img src="https://img.shields.io/badge/rastreadores-0-F2F2F4?style=for-the-badge&labelColor=0E0E10" alt="Sin rastreadores" />
    <img src="https://img.shields.io/badge/internet-no%20lo%20usa-F2F2F4?style=for-the-badge&labelColor=0E0E10" alt="No usa internet" />
    <img src="https://img.shields.io/badge/idiomas-7-F2F2F4?style=for-the-badge&labelColor=0E0E10" alt="7 idiomas" />
  </div>

  <p align="center">
    <b>Español</b> ·
    <a href="docs/readme/README.en.md">English</a> ·
    <a href="docs/readme/README.fr.md">Français</a> ·
    <a href="docs/readme/README.it.md">Italiano</a> ·
    <a href="docs/readme/README.de.md">Deutsch</a> ·
    <a href="docs/readme/README.pt.md">Português</a> ·
    <a href="docs/readme/README.ru.md">Русский</a>
  </p>

</div>

<hr />

> [!IMPORTANT]
> **Android solo deja cambiar el códec a las apps vinculadas con cada auricular.** La primera vez que añadas unos, Android te pedirá permiso para vincularlos con FuckAAC: es un paso único por dispositivo y sin él la app no puede hacer nada.

---

**FuckAAC** hace una sola cosa y la hace bien. No es una app de ecualizadores, ni un panel con cien opciones que nadie toca: es un botón. Lo enciendes, eliges tu códec una vez y te olvidas, porque la app actúa sola cada vez que conectas tus auriculares, aunque esté cerrada.

Es **sencilla** porque lo importante cabe en una pantalla: un botón grande, un mensaje claro y, si quieres más, unos ajustes ordenados en tarjetas. Tiene un **diseño moderno** de verdad, no una plantilla: tema oscuro pensado para el móvil, tipografía Space Grotesk, animaciones que acompañan cada toque, respuesta háptica, hojas que se cierran deslizando y siete colores de acento para hacerla tuya. Y **hace lo que promete**: después de pedir el cambio, comprueba que el códec se ha aplicado de verdad; si tus auriculares no lo aceptan, vuelve a SBC y te avisa en lugar de fallar en silencio.

Todo eso **gratis, sin anuncios y para siempre**. FuckAAC no tiene versión de pago, no lleva rastreadores, no usa ninguna librería de terceros y ni siquiera pide permiso para acceder a internet: no hay nada que mandar a ningún sitio.

```
conectas los auriculares
  └─▶ Android despierta a FuckAAC ··· aunque la app esté cerrada
        └─▶ ¿están vinculados? ······· si no, te avisa para añadirlos
              └─▶ códec elegido ······ el del dispositivo o el general
                    ├─▶ aplicado y comprobado ──▶ listo
                    └─▶ no lo admiten ──────────▶ SBC + aviso
```

---

## 📸 Capturas

<div align="center" id="capturas">

<img src="art/screenshots/es/main.png" alt="Pantalla principal: el botón encendido y «AAC KILLED»" width="32%" />
<img src="art/screenshots/es/settings.png" alt="Ajustes: los códecs que admiten el móvil y los auriculares; los demás, en gris" width="32%" />
<img src="art/screenshots/es/credits.png" alt="Créditos: sin anuncios ni rastreadores, gratis y de código abierto" width="32%" />

</div>

---

## ✨ Funcionalidades

<div align="center" id="funcionalidades">

<table>
  <tr>
    <td width="50%" valign="top">
      <div align="left">
        <h3>El códec que tú elijas</h3>
        <ul>
          <li>SBC, LDAC, aptX, aptX HD, LC3, Opus y Samsung SSC</li>
          <li>Los que no admiten tu móvil o tus auriculares salen en gris, con el motivo</li>
          <li>AAC también está, aparte. Por si acaso. ¿En serio?</li>
          <li>Si el códec falla, vuelve a SBC y te avisa</li>
        </ul>
      </div>
    </td>
    <td width="50%" valign="top">
      <div align="left">
        <h3>LDAC a tu medida</h3>
        <ul>
          <li>Automático, Hi-Res, Máxima fidelidad, Equilibrado y Estable</li>
          <li>Personalizado: frecuencia, bits y calidad, uno a uno</li>
          <li>Guarda tus combinaciones como preajustes con su nombre</li>
          <li>Reordénalos arrastrando y bórralos deslizando a la derecha</li>
        </ul>
      </div>
    </td>
  </tr>
  <tr>
    <td width="50%" valign="top">
      <div align="left">
        <h3>Cada dispositivo, a su manera</h3>
        <ul>
          <li>Añade todos tus auriculares, altavoces y amplificadores</li>
          <li>Dale a cada uno su códec y su preajuste de LDAC</li>
          <li>Configúralos sin tenerlos conectados: se aplica la próxima vez</li>
          <li>Los que no configures usan los ajustes generales</li>
        </ul>
      </div>
    </td>
    <td width="50%" valign="top">
      <div align="left">
        <h3>Funciona sola</h3>
        <ul>
          <li>Actúa al conectar, aunque la app esté cerrada</li>
          <li>Sin servicio permanente: Android la despierta solo cuando hace falta</li>
          <li>Te avisa si conectas un dispositivo nuevo (y puedes desactivarlo)</li>
          <li>Te ayuda a quitar las restricciones de batería</li>
        </ul>
      </div>
    </td>
  </tr>
  <tr>
    <td width="50%" valign="top">
      <div align="left">
        <h3>Diseño</h3>
        <ul>
          <li>Un botón grande con animaciones al encender y apagar</li>
          <li>Tema oscuro, tipografía Space Grotesk y siete colores de acento</li>
          <li>Vibración ajustable del 0 al 100 %</li>
          <li>Hojas que se cierran deslizando hacia abajo</li>
        </ul>
      </div>
    </td>
    <td width="50%" valign="top">
      <div align="left">
        <h3>Tuya de verdad</h3>
        <ul>
          <li>Sin anuncios, sin rastreadores y sin acceso a internet</li>
          <li>Gratis y de código abierto, para siempre</li>
          <li>En español, inglés, francés, italiano, alemán, portugués y ruso</li>
          <li>Accesible con TalkBack, también para reordenar y borrar</li>
        </ul>
      </div>
    </td>
  </tr>
</table>

</div>

---

## 📥 Descargar

<div align="center" id="descargar">

<table>
  <thead>
    <tr>
      <th align="center">Android 13 o superior</th>
    </tr>
  </thead>
  <tbody>
    <tr>
      <td align="center">
        <img src="https://img.shields.io/badge/Pr%C3%B3ximamente-APK-FF4A3D?style=for-the-badge&labelColor=0E0E10" height="40" alt="Próximamente" />
        <br />
        <sub>Mientras tanto, puedes compilarla tú mismo en un par de minutos.</sub>
      </td>
    </tr>
  </tbody>
</table>

</div>

> [!NOTE]
> LDAC, aptX y los demás dependen de tu móvil y de tus auriculares, no de la app. Algunos auriculares solo ofrecen LDAC si lo activas antes en la app de su fabricante.

---

## 🚀 Puesta en marcha

<div id="puesta-en-marcha"></div>

**Requisitos:**

* JDK 17 o superior.
* Android SDK con la plataforma 36 (por ejemplo, el que instala Android Studio).
* Un móvil con Android 13 o superior y la depuración USB activada.

```bash
git clone https://github.com/ashVertex/FuckAAC.git
cd FuckAAC

# Compila la app (en Windows: gradlew.bat assembleDebug)
./gradlew assembleDebug

# Instálala en el móvil conectado por USB
adb install app/build/outputs/apk/debug/app-debug.apk
```

Si Gradle no encuentra el SDK, crea un archivo `local.properties` con la línea `sdk.dir=` y la ruta de tu SDK, o define la variable `ANDROID_HOME`.

**La primera vez:**

1. Abre FuckAAC y acepta los permisos de **Dispositivos cercanos** y **Notificaciones**.
2. Entra en los ajustes (la rueda de arriba a la derecha) y toca **Añadir auriculares**.
3. Elige tus auriculares y acepta la vinculación que te propone Android.
4. Elige el códec. A partir de ahí, FuckAAC lo aplica cada vez que los conectes.

---

## 🗺️ Estado

| Parte | Estado |
|---|---|
| Cambio de códec al conectar | ✅ Probado en un Galaxy S25 con unos CMF Buds Pro 2 |
| Funcionamiento con la app cerrada | ✅ Probado |
| Vuelta a SBC y aviso si el códec falla | ✅ Probado |
| Preajustes de LDAC y preajustes propios | ✅ Probado |
| Ajustes por dispositivo | 🔍 Hecho; falta probarlo en una conexión real |
| Siete idiomas | ✅ Hecho |
| APK firmado para descargar | ⏳ Pendiente |

---

## 🛠️ Arquitectura y desarrollo

```
           HeadphonesReceiver                 MainActivity · SettingsActivity
   (Android lo despierta al conectar)           el botón y los ajustes
                    │                                    │
                    └──────────────┬─────────────────────┘
                                   │
                             CodecSwitcher
          comprueba la vinculación, pide el códec y verifica el resultado
                                   │
                  BluetoothA2dp.setCodecConfigPreference
```

Android no ofrece una API pública para elegir el códec, así que FuckAAC usa la que emplean los ajustes de desarrollador del sistema, a la que llega por reflexión. Android solo la permite a las apps vinculadas con el dispositivo mediante `CompanionDeviceManager`, y por eso cada auricular se añade una vez. El aviso de conexión llega con un receptor declarado en el manifiesto, sin servicios en segundo plano.

| Área | Tecnología |
|---|---|
| Lenguaje | Kotlin |
| Interfaz | Vistas de Android, sin AndroidX ni librerías externas |
| Versiones | Mínima Android 13 (API 33), objetivo API 36 |
| Compilación | Gradle 9 y Android Gradle Plugin 9 |

| Archivo | Qué hace |
|---|---|
| `CodecSwitcher.kt` | Lee y cambia el códec, y comprueba que el cambio se ha aplicado |
| `HeadphonesReceiver.kt` | Recibe la conexión de unos auriculares y aplica el códec |
| `Settings.kt` | Ajustes generales, por dispositivo y preajustes de LDAC |
| `SettingsActivity.kt` | La pantalla de ajustes |
| `Sheet.kt` · `SwipeList.kt` | Hojas deslizables y listas que se reordenan y se borran deslizando |

**Comprobación:**

```bash
./gradlew lintDebug
```

---

<div id="idiomas"></div>

## 🌍 Idiomas

| Idioma | README |
|---|---|
| Español | Este documento |
| English | [README.en.md](docs/readme/README.en.md) |
| Français | [README.fr.md](docs/readme/README.fr.md) |
| Italiano | [README.it.md](docs/readme/README.it.md) |
| Deutsch | [README.de.md](docs/readme/README.de.md) |
| Português | [README.pt.md](docs/readme/README.pt.md) |
| Русский | [README.ru.md](docs/readme/README.ru.md) |

La app usa el idioma del móvil. También puedes elegir otro solo para FuckAAC en **Ajustes de Android → Aplicaciones → FuckAAC → Idioma**.

---

## 📄 Licencia

FuckAAC es software libre con licencia [GPL-3.0](LICENSE). Puedes usarlo, estudiarlo, modificarlo y compartirlo, también dentro de otros proyectos, con dos condiciones:

- Mantener el aviso de copyright: `Copyright (C) 2026 ashVertex · https://github.com/ashVertex/FuckAAC`.
- Publicar el código de tu versión con la misma licencia, GPL-3.0.

Nadie puede coger FuckAAC, cerrarlo y venderlo como algo suyo.

---

### Agradecimientos

FuckAAC se apoya en el trabajo de estos proyectos:

- [Space Grotesk](https://github.com/floriankarsten/space-grotesk), de Florian Karsten, la tipografía de toda la app (SIL Open Font License 1.1).
- [Kotlin](https://kotlinlang.org) y su biblioteca estándar, de JetBrains (Apache 2.0).
- El [Android Open Source Project](https://source.android.com), de Google (Apache 2.0).
- [Gradle](https://gradle.org) y el Android Gradle Plugin (Apache 2.0).

---

## ⚖️ Aviso legal

- FuckAAC es un proyecto independiente y no está afiliado a Google, Sony, Qualcomm, Samsung, Nothing ni Fraunhofer. Android es una marca de Google LLC; LDAC, de Sony; aptX, de Qualcomm; AAC es un formato desarrollado, entre otros, por Fraunhofer IIS.
- FuckAAC usa una función de Android que no es pública. Una actualización del sistema podría cambiarla o bloquearla.
- El software se ofrece tal cual, sin garantía.

---

<div align="center">
  <img src="art/icon.png" width="64" alt="FuckAAC">
  <br />
  <sub>Hecho por <a href="https://github.com/ashVertex">ashVertex</a></sub>
</div>
