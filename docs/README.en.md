[简体中文](../README.md) | English | [繁體中文](README.zh-TW.md) | [日本語](README.ja.md) | [한국어](README.ko.md) | [Español](README.es.md) | [Deutsch](README.de.md) | [Français](README.fr.md) | [Русский](README.ru.md)

# AgyL10n

<img src="icon.svg" width="76" height="76" alt="AgyL10n icon" />

Multi-language localization LSPosed module for Google Antigravity Mobile (`com.google.android.apps.antigravity`).

[![Release](https://img.shields.io/github/v/release/ACh4nc3/AgyL10n?logo=github&label=Release&color=007AFF)](https://github.com/ACh4nc3/AgyL10n/releases/latest)
[![Telegram](https://img.shields.io/badge/Telegram-@MidzysNest-26A5E4?logo=telegram&logoColor=white)](https://t.me/MidzysNest)
[![Downloads](https://img.shields.io/github/downloads/ACh4nc3/AgyL10n/total?logo=github&label=Downloads&color=34C759)](https://github.com/ACh4nc3/AgyL10n/releases)
[![Languages](https://img.shields.io/badge/Languages-8-0A84FF?logo=googletranslate&logoColor=white)](#supported-languages)
[![LSPosed](https://img.shields.io/badge/LSPosed-API%2093+-2C2C2E?logo=android&logoColor=3DDC84)](#requirements)
[![License](https://img.shields.io/github/license/ACh4nc3/AgyL10n?logo=opensourceinitiative&logoColor=white&label=License&color=FF9500)](../LICENSE)

## Overview

AgyL10n localizes Google Antigravity Mobile at runtime without modifying or re-signing the original APK. It hooks Android `Resources` by resource entry name, preserves the original Google signature, and supports per-app language selection independently of the system locale.

## Supported Languages

| Code | Language | Entries |
| :--- | :--- | :---: |
| `zh-CN` | 简体中文 (Simplified Chinese) | 1,527 |
| `zh-TW` | 繁體中文 (Traditional Chinese) | 1,527 |
| `ja` | 日本語 (Japanese) | 1,527 |
| `ko` | 한국어 (Korean) | 1,527 |
| `es` | Español (Spanish) | 1,527 |
| `de` | Deutsch (German) | 1,527 |
| `fr` | Français (French) | 1,527 |
| `ru` | Русский (Russian) | 1,527 |

## Requirements

- Android 14+ (required by Antigravity Mobile)
- Root (KernelSU, Magisk, or APatch) with Zygisk
- LSPosed (`xposedminversion >= 93`)

## Installation

1. Download and install `AgyL10n` from [Releases](https://github.com/ACh4nc3/AgyL10n/releases).
2. Open **LSPosed Manager** → **Modules** → enable **AgyL10n** and verify `com.google.android.apps.antigravity` is selected in Scope.
3. Open **AgyL10n**, choose **Follow System** or a specific language, then restart Antigravity.

## Building from Source

```bash
./gradlew :app:assembleRelease
```

## Updating & Contributing Translations

Dictionaries are split by feature domain under `app/src/main/assets/locales/<lang>/`.

1. Extract strings from a newer `base.apk`:
   ```bash
   python tools/extract_strings.py --base base.apk --split split_config.zh.apk
   ```
2. Edit or add locale files under `app/src/main/assets/locales/<lang>/` and register new locales in `locales.json`.
3. Validate key coverage, JSON syntax, plural forms, and format placeholders:
   ```bash
   python tools/validate_locales.py
   ```

## License

Licensed under the [MIT License](../LICENSE). Free for personal, open-source, and commercial use, modification, and distribution.

AgyL10n is an independent open-source project and is not affiliated with Google.
