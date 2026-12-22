# AgyL10n

[English](../README.md) | [简体中文](README.zh-CN.md) | [繁體中文](README.zh-TW.md) | [日本語](README.ja.md) | [한국어](README.ko.md) | [Español](README.es.md) | Deutsch | [Français](README.fr.md) | [Русский](README.ru.md)

Mehrsprachiges LSPosed-Lokalisierungsmodul für Google Antigravity Mobile (`com.google.android.apps.antigravity`).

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

1. Lade `AgyL10n` aus den Releases herunter und installiere die APK.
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
