[简体中文](../README.md) | [English](README.en.md) | [繁體中文](README.zh-TW.md) | [日本語](README.ja.md) | [한국어](README.ko.md) | [Español](README.es.md) | [Deutsch](README.de.md) | [Français](README.fr.md) | Русский

# AgyL10n

<img src="icon.svg" width="76" height="76" alt="AgyL10n icon" />

Многоязычный LSPosed-модуль локализации для Google Antigravity Mobile (`com.google.android.apps.antigravity`).

[![Release](https://img.shields.io/github/v/release/ACh4nc3/AgyL10n?logo=github&label=Release&color=007AFF)](https://github.com/ACh4nc3/AgyL10n/releases/latest)
[![Telegram](https://img.shields.io/badge/Telegram-@MidzysNest-26A5E4?logo=telegram&logoColor=white)](https://t.me/MidzysNest)
[![Downloads](https://img.shields.io/github/downloads/ACh4nc3/AgyL10n/total?logo=github&label=Downloads&color=34C759)](https://github.com/ACh4nc3/AgyL10n/releases)
[![Languages](https://img.shields.io/badge/Languages-8-0A84FF?logo=googletranslate&logoColor=white)](../README.md#支持语言)
[![LSPosed](https://img.shields.io/badge/LSPosed-API%2093+-2C2C2E?logo=android&logoColor=3DDC84)](../README.md#环境要求)
[![License](https://img.shields.io/github/license/ACh4nc3/AgyL10n?logo=opensourceinitiative&logoColor=white&label=License&color=FF9500)](../LICENSE)

## Описание

AgyL10n переводит интерфейс Google Antigravity Mobile во время выполнения без модификации и переподписи исходного APK. Перехват `Resources` выполняется по имени ресурса с поддержкой независимого выбора языка приложения.

## Поддерживаемые языки

| Код | Язык | Строк |
| :--- | :--- | :---: |
| `zh-CN` | 简体中文 | 1 527 |
| `zh-TW` | 繁體中文 | 1 527 |
| `ja` | 日本語 | 1 527 |
| `ko` | 한국어 | 1 527 |
| `es` | Español | 1 527 |
| `de` | Deutsch | 1 527 |
| `fr` | Français | 1 527 |
| `ru` | Русский | 1 527 |

## Требования

- Android 14 или выше (требование Antigravity Mobile)
- Root (KernelSU, Magisk или APatch) с Zygisk
- LSPosed (`xposedminversion >= 93`)

## Установка

1. Скачайте и установите `AgyL10n` из раздела [Releases](https://github.com/ACh4nc3/AgyL10n/releases).
2. Откройте **LSPosed Manager → Модули → AgyL10n**, включите модуль и убедитесь, что `com.google.android.apps.antigravity` отмечен в области действия.
3. Откройте **AgyL10n**, выберите язык и перезапустите Antigravity.

## Сборка из исходников

```bash
./gradlew :app:assembleRelease
```

## Обновление и дополнение переводов

Словари расположены в `app/src/main/assets/locales/<lang>/`.

```bash
python tools/extract_strings.py --base base.apk --split split_config.zh.apk
python tools/validate_locales.py
```

## Лицензия

Проект распространяется под лицензией [MIT](../LICENSE). Разрешено свободное личное и коммерческое использование, изменение и распространение.

AgyL10n является независимым проектом с открытым исходным кодом и не связан с Google.
