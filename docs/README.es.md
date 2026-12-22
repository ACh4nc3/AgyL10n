[简体中文](../README.md) | [English](README.en.md) | [繁體中文](README.zh-TW.md) | [日本語](README.ja.md) | [한국어](README.ko.md) | Español | [Deutsch](README.de.md) | [Français](README.fr.md) | [Русский](README.ru.md)

# AgyL10n

<img src="icon.svg" width="76" height="76" alt="AgyL10n icon" />

Módulo LSPosed de localización multilingüe para Google Antigravity Mobile (`com.google.android.apps.antigravity`).

[![Release](https://img.shields.io/github/v/release/ACh4nc3/AgyL10n?logo=github&label=Release&color=007AFF)](https://github.com/ACh4nc3/AgyL10n/releases/latest)
[![Telegram](https://img.shields.io/badge/Telegram-@MidzysNest-26A5E4?logo=telegram&logoColor=white)](https://t.me/MidzysNest)
[![Downloads](https://img.shields.io/github/downloads/ACh4nc3/AgyL10n/total?logo=github&label=Downloads&color=34C759)](https://github.com/ACh4nc3/AgyL10n/releases)
[![Languages](https://img.shields.io/badge/Languages-8-0A84FF?logo=googletranslate&logoColor=white)](../README.md#支持语言)
[![LSPosed](https://img.shields.io/badge/LSPosed-API%2093+-2C2C2E?logo=android&logoColor=3DDC84)](../README.md#环境要求)
[![License](https://img.shields.io/github/license/ACh4nc3/AgyL10n?logo=opensourceinitiative&logoColor=white&label=License&color=FF9500)](../LICENSE)

## Descripción

AgyL10n traduce la interfaz de Google Antigravity Mobile en tiempo de ejecución sin modificar ni volver a firmar el APK original. Intercepta `Resources` de Android por nombre de recurso y permite elegir el idioma de la aplicación de forma independiente al idioma del sistema.

## Idiomas compatibles

| Código | Idioma | Entradas |
| :--- | :--- | :---: |
| `zh-CN` | 简体中文 | 1,527 |
| `zh-TW` | 繁體中文 | 1,527 |
| `ja` | 日本語 | 1,527 |
| `ko` | 한국어 | 1,527 |
| `es` | Español | 1,527 |
| `de` | Deutsch | 1,527 |
| `fr` | Français | 1,527 |
| `ru` | Русский | 1,527 |

## Requisitos

- Android 14 o superior (requerido por Antigravity Mobile)
- Root (KernelSU, Magisk o APatch) con Zygisk
- LSPosed (`xposedminversion >= 93`)

## Instalación

1. Descarga e instala `AgyL10n` desde [Releases](https://github.com/ACh4nc3/AgyL10n/releases).
2. Abre **LSPosed Manager → Módulos → AgyL10n**, actívalo y verifica que `com.google.android.apps.antigravity` esté marcado en el alcance.
3. Abre **AgyL10n**, selecciona el idioma deseado y reinicia Antigravity.

## Compilación

```bash
./gradlew :app:assembleRelease
```

## Traducciones

Los diccionarios están organizados en `app/src/main/assets/locales/<lang>/`.

```bash
python tools/extract_strings.py --base base.apk --split split_config.zh.apk
python tools/validate_locales.py
```

## Licencia

Distribuido bajo la [Licencia MIT](../LICENSE). Se permite el uso, modificación y distribución personal y comercial.

AgyL10n es un proyecto de código abierto independiente y no está afiliado a Google.
