<div align="center">

  <p align="center">
    <img src="../../art/icon.png" width="128" alt="FuckAAC">
  </p>

  <h1 align="center">FuckAAC</h1>

  <p align="center">
    <strong>Ваши наушники — с кодеком, который выбрали вы. Всегда.</strong>
    <br />
    <em>Каждый раз, когда вы подключаете Bluetooth-наушники, Android сам выбирает кодек, и часто это AAC. FuckAAC тут же меняет его на нужный вам: SBC, LDAC, aptX… одной кнопкой, не открывая ничего больше.</em>
  </p>

  <p align="center">
    <a href="#funcionalidades"><b>Возможности</b></a> •
    <a href="#capturas"><b>Скриншоты</b></a> •
    <a href="#descargar"><b>Скачать</b></a> •
    <a href="#puesta-en-marcha"><b>Начало работы</b></a> •
    <a href="#idiomas"><b>Языки</b></a>
  </p>

  <div align="center">
    <img src="https://img.shields.io/badge/%D0%B2%D0%B5%D1%80%D1%81%D0%B8%D1%8F-0.1-FF4A3D?style=for-the-badge&labelColor=0E0E10" alt="версия 0.1" />
    <img src="https://img.shields.io/badge/Android-13%2B-FF4A3D?style=for-the-badge&labelColor=0E0E10&logo=android" alt="Android 13+" />
    <img src="https://img.shields.io/badge/Kotlin-%D0%B1%D0%B5%D0%B7%20%D0%B7%D0%B0%D0%B2%D0%B8%D1%81%D0%B8%D0%BC%D0%BE%D1%81%D1%82%D0%B5%D0%B9-FF4A3D?style=for-the-badge&labelColor=0E0E10&logo=kotlin" alt="Kotlin" />
    <a href="../../LICENSE"><img src="https://img.shields.io/badge/%D0%BB%D0%B8%D1%86%D0%B5%D0%BD%D0%B7%D0%B8%D1%8F-GPL--3.0-FF4A3D?style=for-the-badge&labelColor=0E0E10" alt="лицензия GPL-3.0" /></a>
    <br />
    <img src="https://img.shields.io/badge/%D1%80%D0%B5%D0%BA%D0%BB%D0%B0%D0%BC%D0%B0-0-F2F2F4?style=for-the-badge&labelColor=0E0E10" alt="реклама" />
    <img src="https://img.shields.io/badge/%D1%82%D1%80%D0%B5%D0%BA%D0%B5%D1%80%D1%8B-0-F2F2F4?style=for-the-badge&labelColor=0E0E10" alt="трекеры" />
    <img src="https://img.shields.io/badge/internet-%D0%BD%D0%B5%20%D0%BD%D1%83%D0%B6%D0%B5%D0%BD-F2F2F4?style=for-the-badge&labelColor=0E0E10" alt="internet" />
    <img src="https://img.shields.io/badge/%D1%8F%D0%B7%D1%8B%D0%BA%D0%B8-7-F2F2F4?style=for-the-badge&labelColor=0E0E10" alt="языки" />
  </div>

  <p align="center">
    <a href="../../README.md">Español</a> ·
    <a href="README.en.md">English</a> ·
    <a href="README.fr.md">Français</a> ·
    <a href="README.it.md">Italiano</a> ·
    <a href="README.de.md">Deutsch</a> ·
    <a href="README.pt.md">Português</a> ·
    <b>Русский</b>
  </p>

</div>

<hr />

> [!IMPORTANT]
> **Android разрешает менять кодек только приложениям, связанным с конкретными наушниками.** Когда вы впервые добавляете наушники, Android попросит связать их с FuckAAC: это делается один раз для каждого устройства, и без этого приложение ничего не сможет.

---

**FuckAAC** делает одну вещь и делает её хорошо. Это не эквалайзер и не панель со ста настройками, которые никто не трогает: это кнопка. Включаете, один раз выбираете кодек и забываете — приложение срабатывает само при каждом подключении наушников, даже когда закрыто.

Оно **простое**: всё важное умещается на одном экране — большая кнопка, понятное сообщение и, если нужно больше, аккуратные настройки на карточках. У него по-настоящему **современный дизайн**, а не шаблон: тёмная тема для телефона, шрифт Space Grotesk, анимации на каждое касание, тактильный отклик, панели, которые закрываются смахиванием, и семь акцентных цветов, чтобы сделать его своим. И оно **делает то, что обещает**: после смены кодека проверяет, что он действительно применился; если наушники его не принимают, возвращается к SBC и сообщает об этом, а не молчит.

И всё это **бесплатно, без рекламы и навсегда**. У FuckAAC нет платной версии, трекеров и сторонних библиотек, и оно даже не просит доступ в интернет: отправлять куда-либо просто нечего.

```
вы подключаете наушники
  └─▶ Android будит FuckAAC ·········· даже если приложение закрыто
        └─▶ они связаны? ············· если нет — уведомление, чтобы добавить
              └─▶ выбранный кодек ···· свой для устройства или общий
                    ├─▶ применён и проверен ──▶ готово
                    └─▶ не поддерживается ────▶ SBC + уведомление
```

---

## 📸 Скриншоты

<div align="center" id="capturas">

<img src="../../art/screenshots/ru/main.png" alt="Главный экран: кнопка включена, «AAC KILLED»" width="32%" />
<img src="../../art/screenshots/ru/settings.png" alt="Настройки: кодеки, которые поддерживают телефон и наушники; остальные — серым" width="32%" />
<img src="../../art/screenshots/ru/credits.png" alt="Авторы: без рекламы и трекеров, бесплатно и с открытым кодом" width="32%" />

</div>

---

## ✨ Возможности

<div align="center" id="funcionalidades">

<table>
  <tr>
    <td width="50%" valign="top">
      <div align="left">
        <h3>Кодек на ваш выбор</h3>
        <ul>
          <li>SBC, LDAC, aptX, aptX HD, LC3, Opus и Samsung SSC</li>
          <li>То, что не поддерживает телефон или наушники, показано серым — с причиной</li>
          <li>AAC тоже есть, отдельно. На всякий случай. Серьёзно?</li>
          <li>Если кодек не сработал — возврат к SBC с уведомлением</li>
        </ul>
      </div>
    </td>
    <td width="50%" valign="top">
      <div align="left">
        <h3>LDAC под вас</h3>
        <ul>
          <li>Автоматически, Hi-Res, Максимальная точность, Сбалансированный и Стабильный</li>
          <li>Свой вариант: частота, разрядность и качество по отдельности</li>
          <li>Сохраняйте свои сочетания как пресеты с названием</li>
          <li>Меняйте порядок перетаскиванием, удаляйте смахиванием вправо</li>
        </ul>
      </div>
    </td>
  </tr>
  <tr>
    <td width="50%" valign="top">
      <div align="left">
        <h3>У каждого устройства — своё</h3>
        <ul>
          <li>Добавьте все свои наушники, колонки и усилители</li>
          <li>Задайте каждому свой кодек и пресет LDAC</li>
          <li>Настраивайте их без подключения: применится в следующий раз</li>
          <li>Ненастроенные устройства используют общие настройки</li>
        </ul>
      </div>
    </td>
    <td width="50%" valign="top">
      <div align="left">
        <h3>Работает само</h3>
        <ul>
          <li>Срабатывает при подключении, даже когда приложение закрыто</li>
          <li>Никакой постоянной службы: Android будит его только по делу</li>
          <li>Сообщает о подключении нового устройства (можно отключить)</li>
          <li>Помогает снять ограничения батареи</li>
        </ul>
      </div>
    </td>
  </tr>
  <tr>
    <td width="50%" valign="top">
      <div align="left">
        <h3>Дизайн</h3>
        <ul>
          <li>Большая кнопка с анимацией при включении и выключении</li>
          <li>Тёмная тема, шрифт Space Grotesk и семь акцентных цветов</li>
          <li>Вибрация от 0 до 100 %</li>
          <li>Панели, которые закрываются смахиванием вниз</li>
        </ul>
      </div>
    </td>
    <td width="50%" valign="top">
      <div align="left">
        <h3>По-настоящему ваше</h3>
        <ul>
          <li>Без рекламы, без трекеров и без доступа в интернет</li>
          <li>Бесплатно и с открытым кодом — навсегда</li>
          <li>На испанском, английском, французском, итальянском, немецком, португальском и русском</li>
          <li>Работает с TalkBack, в том числе сортировка и удаление</li>
        </ul>
      </div>
    </td>
  </tr>
</table>

</div>

---

## 📥 Скачать

<div align="center" id="descargar">

<table>
  <thead>
    <tr>
      <th align="center">Android 13 или новее</th>
    </tr>
  </thead>
  <tbody>
    <tr>
      <td align="center">
        <img src="https://img.shields.io/badge/%D0%A1%D0%BA%D0%BE%D1%80%D0%BE-APK-FF4A3D?style=for-the-badge&labelColor=0E0E10" height="40" alt="Скоро" />
        <br />
        <sub>А пока можно собрать его самостоятельно за пару минут.</sub>
      </td>
    </tr>
  </tbody>
</table>

</div>

> [!NOTE]
> LDAC, aptX и другие кодеки зависят от телефона и наушников, а не от приложения. Некоторые наушники предлагают LDAC, только если сначала включить его в приложении производителя.

---

## 🚀 Начало работы

<div id="puesta-en-marcha"></div>

**Что понадобится:**

* JDK 17 или новее.
* Android SDK с платформой 36 (например, тот, что ставит Android Studio).
* Телефон с Android 13 или новее и включённой отладкой по USB.

```bash
git clone https://github.com/ashVertex/FuckAAC.git
cd FuckAAC

# Сборка приложения (в Windows: gradlew.bat assembleDebug)
./gradlew assembleDebug

# Установка на телефон, подключённый по USB
adb install app/build/outputs/apk/debug/app-debug.apk
```

Если Gradle не находит SDK, создайте файл `local.properties` со строкой `sdk.dir=` и путём к SDK или задайте переменную `ANDROID_HOME`.

**В первый раз:**

1. Откройте FuckAAC и разрешите доступ к **устройствам поблизости** и **уведомлениям**.
2. Откройте настройки (шестерёнка справа вверху) и нажмите **Добавить наушники**.
3. Выберите наушники и подтвердите связь, которую предложит Android.
4. Выберите кодек. Дальше FuckAAC будет применять его при каждом подключении.

---

## 🗺️ Состояние

| Часть | Состояние |
|---|---|
| Смена кодека при подключении | ✅ Проверено на Galaxy S25 с CMF Buds Pro 2 |
| Работа при закрытом приложении | ✅ Проверено |
| Возврат к SBC с уведомлением при сбое | ✅ Проверено |
| Пресеты LDAC и свои пресеты | ✅ Проверено |
| Настройки для каждого устройства | 🔍 Готово; осталось проверить на реальном подключении |
| Семь языков | ✅ Готово |
| Подписанный APK для скачивания | ⏳ В планах |

---

## 🛠️ Архитектура и разработка

```
           HeadphonesReceiver                 MainActivity · SettingsActivity
   (Android будит его при подключении)         кнопка и настройки
                    │                                    │
                    └──────────────┬─────────────────────┘
                                   │
                             CodecSwitcher
        проверяет связь, запрашивает кодек и проверяет результат
                                   │
                  BluetoothA2dp.setCodecConfigPreference
```

В Android нет публичного API для выбора кодека, поэтому FuckAAC использует тот, что применяют системные параметры разработчика, и обращается к нему через рефлексию. Android разрешает его только приложениям, связанным с устройством через `CompanionDeviceManager`, — поэтому каждые наушники добавляются один раз. Событие подключения приходит через приёмник, объявленный в манифесте, без фоновых служб.

| Область | Технология |
|---|---|
| Язык | Kotlin |
| Интерфейс | Стандартные View Android, без AndroidX и сторонних библиотек |
| Версии | Минимум Android 13 (API 33), целевая API 36 |
| Сборка | Gradle 9 и Android Gradle Plugin 9 |

| Файл | Что делает |
|---|---|
| `CodecSwitcher.kt` | Читает и меняет кодек, проверяет, что смена применилась |
| `HeadphonesReceiver.kt` | Получает событие подключения наушников и применяет кодек |
| `Settings.kt` | Общие настройки, настройки устройств и пресеты LDAC |
| `SettingsActivity.kt` | Экран настроек |
| `Sheet.kt` · `SwipeList.kt` | Выдвижные панели и списки с сортировкой и удалением смахиванием |

**Проверка:**

```bash
./gradlew lintDebug
```

---

<div id="idiomas"></div>

## 🌍 Языки

| Язык | README |
|---|---|
| Español | [README.md](../../README.md) |
| English | [README.en.md](README.en.md) |
| Français | [README.fr.md](README.fr.md) |
| Italiano | [README.it.md](README.it.md) |
| Deutsch | [README.de.md](README.de.md) |
| Português | [README.pt.md](README.pt.md) |
| Русский | Этот документ |

Приложение использует язык телефона. Можно выбрать другой язык только для FuckAAC в **Настройках Android → Приложения → FuckAAC → Язык**.

---

## 📄 Лицензия

FuckAAC — свободная программа под лицензией [GPL-3.0](../../LICENSE). Её можно использовать, изучать, изменять и распространять, в том числе в других проектах, при двух условиях:

- Сохранять уведомление об авторских правах: `Copyright (C) 2026 ashVertex · https://github.com/ashVertex/FuckAAC`.
- Публиковать код своей версии под той же лицензией GPL-3.0.

Никто не может взять FuckAAC, закрыть код и продавать его как своё.

---

### Благодарности

FuckAAC опирается на работу этих проектов:

- [Space Grotesk](https://github.com/floriankarsten/space-grotesk) Флориана Карстена — шрифт всего приложения (SIL Open Font License 1.1).
- [Kotlin](https://kotlinlang.org) и его стандартная библиотека от JetBrains (Apache 2.0).
- [Android Open Source Project](https://source.android.com) от Google (Apache 2.0).
- [Gradle](https://gradle.org) и Android Gradle Plugin (Apache 2.0).

---

## ⚖️ Правовая информация

- FuckAAC — независимый проект, не связанный с Google, Sony, Qualcomm, Samsung, Nothing или Fraunhofer. Android — товарный знак Google LLC; LDAC — Sony; aptX — Qualcomm; AAC — формат, разработанный в том числе Fraunhofer IIS.
- FuckAAC использует непубличную функцию Android. Обновление системы может её изменить или заблокировать.
- Программа предоставляется «как есть», без гарантий.

---

<div align="center">
  <img src="../../art/icon.png" width="64" alt="FuckAAC">
  <br />
  <sub>Автор — <a href="https://github.com/ashVertex">ashVertex</a></sub>
</div>
