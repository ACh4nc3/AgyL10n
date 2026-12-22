[简体中文](../README.md) | [English](README.en.md) | [繁體中文](README.zh-TW.md) | [日本語](README.ja.md) | [한국어](README.ko.md) | [Español](README.es.md) | [Deutsch](README.de.md) | Français | [Русский](README.ru.md)

# AgyL10n

<img src="icon.svg" width="76" height="76" alt="AgyL10n icon" />

Module LSPosed de localisation multilingue pour Google Antigravity Mobile (`com.google.android.apps.antigravity`).

[![Release](https://img.shields.io/github/v/release/ACh4nc3/AgyL10n?logo=github&label=Release&color=007AFF)](https://github.com/ACh4nc3/AgyL10n/releases/latest)
[![Telegram](https://img.shields.io/badge/Telegram-@MidzysNest-26A5E4?logo=telegram&logoColor=white)](https://t.me/MidzysNest)
[![Downloads](https://img.shields.io/github/downloads/ACh4nc3/AgyL10n/total?logo=github&label=Downloads&color=34C759)](https://github.com/ACh4nc3/AgyL10n/releases)
[![Languages](https://img.shields.io/badge/Languages-8-0A84FF?logo=googletranslate&logoColor=white)](../README.md#支持语言)
[![LSPosed](https://img.shields.io/badge/LSPosed-API%2093+-2C2C2E?logo=android&logoColor=3DDC84)](../README.md#环境要求)
[![License](https://img.shields.io/github/license/ACh4nc3/AgyL10n?logo=opensourceinitiative&logoColor=white&label=License&color=FF9500)](../LICENSE)

## Présentation

AgyL10n traduit Google Antigravity Mobile à l'exécution sans modifier ni resigner l'APK d'origine. Il intercepte Android `Resources` par nom de ressource et permet de choisir la langue de l'application indépendamment du système.

## Langues prises en charge

| Code | Langue | Entrées |
| :--- | :--- | :---: |
| `zh-CN` | 简体中文 | 1 527 |
| `zh-TW` | 繁體中文 | 1 527 |
| `ja` | 日本語 | 1 527 |
| `ko` | 한국어 | 1 527 |
| `es` | Español | 1 527 |
| `de` | Deutsch | 1 527 |
| `fr` | Français | 1 527 |
| `ru` | Русский | 1 527 |

## Prérequis

- Android 14 ou supérieur (requis par Antigravity Mobile)
- Root (KernelSU, Magisk ou APatch) avec Zygisk
- LSPosed (`xposedminversion >= 93`)

## Installation

1. Téléchargez et installez `AgyL10n` depuis [Releases](https://github.com/ACh4nc3/AgyL10n/releases).
2. Ouvrez **LSPosed Manager → Modules → AgyL10n**, activez le module et vérifiez que `com.google.android.apps.antigravity` est sélectionné dans le périmètre.
3. Ouvrez **AgyL10n**, choisissez la langue souhaitée, puis redémarrez Antigravity.

## Compilation

```bash
./gradlew :app:assembleRelease
```

## Contribuer aux traductions

Les dictionnaires se trouvent dans `app/src/main/assets/locales/<lang>/`.

```bash
python tools/extract_strings.py --base base.apk --split split_config.zh.apk
python tools/validate_locales.py
```

## Licence

Distribué sous [licence MIT](../LICENSE). Utilisation, modification et redistribution autorisées à des fins personnelles et commerciales.

AgyL10n est un projet open source indépendant et n'est pas affilié à Google.
