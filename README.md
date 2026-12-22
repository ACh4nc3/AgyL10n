English | [简体中文](docs/README.zh-CN.md) | [繁體中文](docs/README.zh-TW.md) | [日本語](docs/README.ja.md) | [한국어](docs/README.ko.md) | [Español](docs/README.es.md) | [Deutsch](docs/README.de.md) | [Français](docs/README.fr.md) | [Русский](docs/README.ru.md)

# AgyL10n

<img src="docs/icon.svg" width="76" height="76" alt="AgyL10n icon" />

Multi-language localization LSPosed module for Google Antigravity Mobile (`com.google.android.apps.antigravity`).

[![Release](https://img.shields.io/github/v/release/ACh4nc3/AgyL10n?style=flat-square&color=007AFF&label=Release)](https://github.com/ACh4nc3/AgyL10n/releases/latest)
[![Downloads](https://img.shields.io/github/downloads/ACh4nc3/AgyL10n/total?style=flat-square&color=34C759&label=Downloads)](https://github.com/ACh4nc3/AgyL10n/releases)
[![Languages](https://img.shields.io/badge/Languages-8-0A84FF?style=flat-square)](#supported-languages)
[![LSPosed](https://img.shields.io/badge/LSPosed-API%2093+-2C2C2E?style=flat-square)](#requirements)
[![License](https://img.shields.io/github/license/ACh4nc3/AgyL10n?style=flat-square&color=FF9500&label=License)](LICENSE)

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

Licensed under the [MIT License](LICENSE). Free for personal, open-source, and commercial use, modification, and distribution.

AgyL10n is an independent open-source project and is not affiliated with Google.
