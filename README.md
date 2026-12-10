<div align="center">

<img src="docs/lumidrive-cover.svg" width="100%" alt="LumiDrive — dark purple Android media dashboard illustration" />

### ✦ Your media. One beautiful dashboard.
### Твои медиа. Один красивый главный экран.

**A modern, experimental Android multimedia experience.**  
**Современный экспериментальный медиаплеер для Android.**

![Latest release](https://img.shields.io/github/v/release/serge9900/LumiDrive-build?style=flat-square&label=latest&color=bd87ff)
![Android](https://img.shields.io/badge/platform-Android-3DDC84?logo=android&logoColor=white&style=flat-square)
![Architecture](https://img.shields.io/badge/APK-arm64--v8a-90dfff?style=flat-square)
![Language](https://img.shields.io/badge/UI-Русский%20%7C%20English-ff7ac8?style=flat-square)
![License](https://img.shields.io/badge/license-GPL--3.0-a987ed?style=flat-square)

[![APK checks](https://img.shields.io/badge/APK%20checks-passed-3DDC84?style=flat-square)](https://github.com/serge9900/LumiDrive-build/actions/runs/48623614665)

[🌐 Official LumiDrive website](https://serge9900.github.io/LumiDrive-build/) · [🇬🇧 English](#-english) · [🇷🇺 Русский](#-русский) · [⬇ Latest APK](https://github.com/serge9900/LumiDrive-build/releases/latest) · [Source / Builds](https://github.com/serge9900/LumiDrive-build/tree/v0.8.2) · [Developer](https://github.com/serge9900)

</div>

---

## 🇬🇧 English

**LumiDrive** is an independent Android multimedia project by **Sergey Vardanyan**, built on the open-source [Fermata Media Player](https://github.com/AndreyPavlenko/Fermata) project. It brings media features together behind a fresh, dark-purple phone interface with rounded cards and cyan, pink and violet accents.

The project is **experimental**. It is not an official Fermata or Binance product.

### ✨ What you can do

- 📺 **IPTV:** World channels by country, personal M3U playlists, source settings and EPG.

**Channel catalog credit:** LumiDrive uses country channel playlists from [IPTV-org](https://github.com/iptv-org/iptv), distributed under the [Unlicense](https://github.com/iptv-org/iptv/blob/master/LICENSE). Thanks to its authors and contributors. Open **IPTV → Add → World channels** to search for a country and save its playlist. Personal playlists can still be added by URL or file. Some streams may be unavailable or region restricted.
- ▶️ **YouTube:** Access the existing YouTube module from the home screen.
- 🌐 **Web browser:** Open web pages without leaving the media experience.
- 📁 **Media library:** Browse local folders, media files and playlists.
- 💜 **Favorites:** Quickly revisit saved items.
- ⏯️ **Continue watching:** Return to the current or previously played media when available.
- 🏠 **LumiDrive Home:** A custom card dashboard, accessible again through **Home** in the bottom navigation's overflow menu.
- 🚘 **Android Auto variant:** Built using the upstream Auto modules; compatibility depends on the phone, Android Auto version and car head unit.

### 🆕 New in 0.8.2

- Distinct list and grid views, including two-column tiles on narrow screens.
- VPortal categories, search, pagination and playback.
- Multiple named portals alongside M3U playlists; edit or delete each through **⋯**.
- Automatic migration of the portal saved in preview2.

**Add a portal:** open **IPTV → Add → VPortal**, enter a name and your provider’s connection string, then save. Access depends on your provider and subscription. Keep personal connection keys private.

### 🎨 Design

Version 0.8.1 introduced **Vice Sunset** alongside **LumiDrive Classic** and **Light**: a dark violet palette, an original sunset and palm banner, and cyan, pink, peach and lilac accents. Shared controls and internal media lists follow the selected theme; Android Auto uses a calmer appearance. IPTV title spacing is improved. Web content in YouTube and the browser retains its own styling. Restart the app in Android Auto after changing the theme.

### 🚀 Get the latest LumiDrive APK

**Latest published release:** [LumiDrive v0.8.2 (306)](https://github.com/serge9900/LumiDrive-build/releases/latest). The app's first-party updater checks published GitHub Releases, not temporary GitHub Actions artifacts.

1. Open **[GitHub Releases → Latest](https://github.com/serge9900/LumiDrive-build/releases/latest)**.
2. Under **Assets**, download the official `LumiDrive-v0.8.2-arm64.apk` (or use the in-app update checker).
3. Install on a compatible ARM64 Android device. To update, install **over** an existing LumiDrive copy with the same signing certificate.
4. Check IPTV, browser and media playback on your phone before trying Android Auto while parked.

The source for the latest APK is in [`v0.8.2`](https://github.com/serge9900/LumiDrive-build/tree/v0.8.2). The `main` branch hosts this website and the repository documentation.

**Website:** [serge9900.github.io/LumiDrive-build/](https://serge9900.github.io/LumiDrive-build/) · [English site](https://serge9900.github.io/LumiDrive-build/en/). The site is published with GitHub Pages from `main /docs`.

**0.8.2 verification:** package `com.lumi.drive.auto`, versionCode `306`; signing certificate matches official v0.8.1 and the user-tested 0.8.2-preview3 APK. Application changes since preview3 are limited to version metadata. The rebuilt release APK passed automated checks; no separate repeat device test was performed. [Release notes and SHA-256](https://github.com/serge9900/LumiDrive-build/releases/tag/v0.8.2).

### 🛠️ Build from source

The build workflow checks out **Fermata 2.0.2**, its submodules and this repository's LumiDrive modifications, then compiles an Android APK using Gradle and Java 17.

- **[`apply_lumidrive.py` — branding and code patches](https://github.com/serge9900/LumiDrive-build/blob/v0.8.2/apply_lumidrive.py)**
- **[`src/LumiDriveDashboard.java` — LumiDrive phone dashboard](https://github.com/serge9900/LumiDrive-build/blob/v0.8.2/src/LumiDriveDashboard.java)**
- **[`release-v082.yml` — verified 0.8.2 build and release](https://github.com/serge9900/LumiDrive-build/blob/v0.8.2/.github/workflows/release-v082.yml)**

This repository contains **LumiDrive's patch/build sources**, not a complete standalone copy of Fermata or a permanently hosted APK. The pinned upstream source is downloaded as part of the build.

### ⚠️ Current limitations

- Android Auto behavior is **not guaranteed** on every phone or vehicle.
- Android Auto safety and driver-distraction restrictions still apply; don't use video while driving.
- This is an evolving project. Individual modules and device combinations may need further testing.
- The upstream base and third-party dependencies must be reviewed for license compliance before distributing binaries more broadly.

---

## 🇷🇺 Русский

**LumiDrive** — независимый мультимедийный проект для Android от **Сергея Варданяна**, основанный на открытом проекте [Fermata Media Player](https://github.com/AndreyPavlenko/Fermata). Яркий современный интерфейс объединяет основные функции плеера в одном красивом главном экране.

Проект пока находится **в стадии разработки и тестирования**.

### ✨ Возможности

- 📺 **IPTV:** «Каналы мира» по странам, свои M3U-плейлисты, настройки источников и EPG.

**Источник каталога каналов:** в LumiDrive используются списки каналов по странам проекта [IPTV-org](https://github.com/iptv-org/iptv), распространяемые по лицензии [Unlicense](https://github.com/iptv-org/iptv/blob/master/LICENSE). Спасибо авторам и участникам проекта! Откройте **IPTV → кнопка добавления → «Каналы мира»**, найдите страну и сохраните её плейлист. Свои источники по ссылке или из файла можно добавлять как раньше. Некоторые трансляции могут быть недоступны или ограничены по региону.
- ▶️ **YouTube:** переход в существующий модуль YouTube.
- 🌐 **Браузер:** просмотр сайтов прямо из приложения.
- 📁 **Медиатека:** локальные файлы, папки и плейлисты.
- 💜 **Избранное:** быстрый доступ к сохранённому.
- ⏯️ **Продолжить просмотр:** возвращение к текущему или последнему медиа, если оно доступно.
- 🏠 **Главная:** фирменные карточки LumiDrive и возврат через пункт **«Главная»** в раскрывающемся меню нижней панели.
- 🚘 **Android Auto:** отдельная сборка с автомобильными модулями исходного проекта; совместимость зависит от устройства и автомобиля.

### 🆕 Новое в 0.8.2

- Исправлено переключение списка и плиток; на узком экране плитки отображаются в две колонки.
- VPortal: категории, поиск, страницы каталога и воспроизведение.
- Несколько именованных порталов рядом с M3U-плейлистами; редактирование и удаление через **⋯**.
- Автоматический перенос портала, сохранённого в preview2.

**Добавить портал:** откройте **IPTV → кнопка добавления → VPortal**, укажите название и строку подключения от провайдера, затем сохраните. Доступ зависит от провайдера и подписки. Не публикуйте личные ключи подключения.

### 🎨 Интерфейс

В версии 0.8.1 появилась третья тема **Vice Sunset**: тёмно-фиолетовый фон, закат с пальмами, бирюзовые, розовые, персиковые и сиреневые акценты. **Classic и Light сохранены.** Тема применяется к элементам управления и внутренним спискам; Android Auto получил спокойный вариант. Добавлены отступы заголовка IPTV. Веб-страницы YouTube и браузера сохраняют собственное оформление. После смены темы в Android Auto перезапустите приложение.

### 📦 Скачать и установить LumiDrive

**Последняя опубликованная версия:** [LumiDrive 0.8.2 (306)](https://github.com/serge9900/LumiDrive-build/releases/latest). Приложение проверяет обновления в **GitHub Releases**, а не в промежуточных файлах GitHub Actions.

1. Открой **[GitHub Releases → Latest](https://github.com/serge9900/LumiDrive-build/releases/latest)**.
2. В разделе **Assets** скачай официальный `LumiDrive-v0.8.2-arm64.apk` или обновись через настройки LumiDrive.
3. Установи APK **поверх** текущей версии с совместимой подписью, не удаляя плейлисты и настройки.
4. Проверь работу плеера и браузера сначала на телефоне. В автомобиле тестируй только на стоянке.

Исходники последней версии — тег [`v0.8.2`](https://github.com/serge9900/LumiDrive-build/tree/v0.8.2). В `main` находятся сайт, README и базовые сборочные инструменты.

**Официальный сайт:** [serge9900.github.io/LumiDrive-build/](https://serge9900.github.io/LumiDrive-build/). Сайт опубликован через GitHub Pages из `main /docs`.

**Проверка 0.8.2:** пакет `com.lumi.drive.auto`, versionCode `306`; подпись совпадает с официальной v0.8.1 и проверенной пользователем 0.8.2-preview3. Относительно preview3 изменён только номер версии приложения. Пересобранный релиз прошёл автоматические проверки; повторный тест этого APK на устройстве не проводился. [Описание релиза и SHA-256](https://github.com/serge9900/LumiDrive-build/releases/tag/v0.8.2).

### 🔧 Исходники и разработка

Для сборки используются исходники **Fermata 2.0.2** и собственные изменения LumiDrive. Всё выполняется через GitHub Actions, поэтому для скачивания APK Android Studio не требуется.

Полезные файлы: [скрипт изменений](https://github.com/serge9900/LumiDrive-build/blob/v0.8.2/apply_lumidrive.py), [главный экран](https://github.com/serge9900/LumiDrive-build/blob/v0.8.2/src/LumiDriveDashboard.java), [сборка GitHub Actions](https://github.com/serge9900/LumiDrive-build/blob/v0.8.2/.github/workflows/release-v082.yml).

### ⚠️ Что важно знать

LumiDrive пока не является стабильным релизом. Не все модели телефонов и автомобильных экранов проверены. Приложение не отменяет ограничения безопасности Android Auto. Пользоваться видео за рулём нельзя.

---

## ⚖️ Open source & credits · Исходный код и авторство

**LumiDrive UI and modifications / Интерфейс и изменения LumiDrive:** [Sergey Vardanyan](https://github.com/serge9900).

**Upstream / Основа:** [Fermata Media Player](https://github.com/AndreyPavlenko/Fermata) — **Andrey Pavlenko and contributors / Андрей Павленко и участники проекта**.

**License / Лицензия:** **GNU GPL-3.0**. Original copyright notices and applicable license obligations must be retained. Distributions of binaries must provide the corresponding complete source and necessary modifications. Third-party binary dependencies may have additional obligations.

LumiDrive is an independent derivative project; it is **not officially affiliated** with Fermata, Google, Android Auto or Binance.

---

<div align="center">

## 💛 Support LumiDrive · Поддержать LumiDrive

**Enjoy LumiDrive? You can support its development with a voluntary donation.**  
**Нравится LumiDrive? Можешь поддержать дальнейшую разработку добровольным донатом.** 💜

<a href="https://app.binance.com/uni-qr/Jv3MYVZ8">
  <img src="docs/binance-pay-qr.svg" width="190" alt="Scan QR to donate to LumiDrive with Binance Pay" />
</a>

### [💛 Donate via Binance Pay · Поддержать через Binance Pay](https://app.binance.com/uni-qr/Jv3MYVZ8)

**Recipient / Получатель:** `User-92ef9`

<sub>Open the link in Binance or scan the QR code using the Binance app.<br/>
Открой ссылку в Binance или отсканируй QR-код через приложение Binance.</sub>

<sub>Donations are optional. Verify the recipient and payment details in Binance before confirming.<br/>
Поддержка добровольная. Перед отправкой проверь получателя и данные перевода в Binance.</sub>

---

**Made with 💜 by [Sergey Vardanyan](https://github.com/serge9900)**  
*LumiDrive · Experimental Android multimedia project · Latest Release v0.8.2*

</div>
