[简体中文](../README.md) | [English](README.en.md) | [繁體中文](README.zh-TW.md) | [日本語](README.ja.md) | [한국어](README.ko.md) | [Español](README.es.md) | Deutsch | [Français](README.fr.md) | [Русский](README.ru.md)

# AgyL10n

<img src="icon.svg" width="76" height="76" alt="AgyL10n icon" />

Mehrsprachiges LSPosed-Lokalisierungsmodul für Google Antigravity Mobile (`com.google.android.apps.antigravity`).

[![Release](https://img.shields.io/github/v/release/ACh4nc3/AgyL10n?logo=github&label=Release&color=007AFF)](https://github.com/ACh4nc3/AgyL10n/releases/latest)
[![Telegram](https://img.shields.io/badge/Telegram-@MidzysNest-26A5E4?logo=telegram&logoColor=white)](https://t.me/MidzysNest)
[![Downloads](https://img.shields.io/github/downloads/ACh4nc3/AgyL10n/total?logo=github&label=Downloads&color=34C759)](https://github.com/ACh4nc3/AgyL10n/releases)
[![Languages](https://img.shields.io/badge/Languages-8-0A84FF?logo=googletranslate&logoColor=white)](../README.md#支持语言)
[![LSPosed](https://img.shields.io/badge/LSPosed-API%2093+-2C2C2E?logo=android&logoColor=3DDC84)](../README.md#环境要求)
[![License](https://img.shields.io/github/license/ACh4nc3/AgyL10n?logo=opensourceinitiative&logoColor=white&label=License&color=FF9500)](../LICENSE)

## Überblick

AgyL10n lokalisiert Google Antigravity Mobile zur Laufzeit, ohne die Original-APK zu verändern oder neu zu signieren. Ressourcen werden anhand ihres Namens über Android `Resources` aufgelöst, inklusive unabhängiger Sprachwahl für die App.

## Unterstützte Sprachen

| Code | Sprache | Einträge |
| :--- | :--- | :---: |
| `zh-CN` | 简体中文 | 1.527 |
| `zh-TW` | 繁體中文 | 1.527 |
| `ja` | 日本語 | 1.527 |
| `ko` | 한국어 | 1.527 |
| `es` | Español | 1.527 |
| `de` | Deutsch | 1.527 |
| `fr` | Français | 1.527 |
| `ru` | Русский | 1.527 |

## Voraussetzungen

- Android 14 oder neuer (erforderlich für Antigravity Mobile)
- Root (KernelSU, Magisk oder APatch) mit Zygisk
- LSPosed (`xposedminversion >= 93`)

## Installation

1. Lade `AgyL10n` aus den [Releases](https://github.com/ACh4nc3/AgyL10n/releases) herunter und installiere die APK.
2. Öffne **LSPosed Manager → Module → AgyL10n**, aktiviere das Modul und prüfe, ob `com.google.android.apps.antigravity` im Geltungsbereich aktiviert ist.
3. Öffne **AgyL10n**, wähle eine Sprache aus und starte Antigravity neu.

## Aus Quellcode erstellen

```bash
./gradlew :app:assembleRelease
```

## Übersetzungen pflegen

Die Wörterbücher liegen unter `app/src/main/assets/locales/<lang>/`.

```bash
python tools/extract_strings.py --base base.apk --split split_config.zh.apk
python tools/validate_locales.py
```

## Lizenz

Veröffentlicht unter der [MIT-Lizenz](../LICENSE). Freie Nutzung, Änderung und Weitergabe für private und kommerzielle Zwecke.

AgyL10n ist ein unabhängiges Open-Source-Projekt und steht in keiner Verbindung zu Google.
