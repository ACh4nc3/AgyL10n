# AgyL10n

[English](../README.md) | [简体中文](README.zh-CN.md) | [繁體中文](README.zh-TW.md) | [日本語](README.ja.md) | [한국어](README.ko.md) | [Español](README.es.md) | [Deutsch](README.de.md) | [Français](README.fr.md) | Русский

Многоязычный LSPosed-модуль локализации для Google Antigravity Mobile (`com.google.android.apps.antigravity`).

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

1. Скачайте и установите `AgyL10n` из раздела Releases.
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
