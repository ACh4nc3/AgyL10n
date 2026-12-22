[简体中文](../README.md) | [English](README.en.md) | 繁體中文 | [日本語](README.ja.md) | [한국어](README.ko.md) | [Español](README.es.md) | [Deutsch](README.de.md) | [Français](README.fr.md) | [Русский](README.ru.md)

# AgyL10n

<img src="icon.svg" width="76" height="76" alt="AgyL10n icon" />

專為 Google Antigravity Mobile（`com.google.android.apps.antigravity`）打造的多語言在地化 LSPosed 模組。

[![Release](https://img.shields.io/github/v/release/ACh4nc3/AgyL10n?logo=github&label=Release&color=007AFF)](https://github.com/ACh4nc3/AgyL10n/releases/latest)
[![Telegram](https://img.shields.io/badge/Telegram-@MidzysNest-26A5E4?logo=telegram&logoColor=white)](https://t.me/MidzysNest)
[![Downloads](https://img.shields.io/github/downloads/ACh4nc3/AgyL10n/total?logo=github&label=Downloads&color=34C759)](https://github.com/ACh4nc3/AgyL10n/releases)
[![Languages](https://img.shields.io/badge/Languages-8-0A84FF?logo=googletranslate&logoColor=white)](../README.md#支持语言)
[![LSPosed](https://img.shields.io/badge/LSPosed-API%2093+-2C2C2E?logo=android&logoColor=3DDC84)](../README.md#环境要求)
[![License](https://img.shields.io/github/license/ACh4nc3/AgyL10n?logo=opensourceinitiative&logoColor=white&label=License&color=FF9500)](../LICENSE)

## 簡介

AgyL10n 透過 LSPosed 於執行期間依資源名稱攔截 Android `Resources`，無須修改原安裝檔或破壞官方簽章，即可實現原生介面在地化，並支援獨立切換應用程式顯示語言。

## 支援語言

| 語言代碼 | 語言 | 詞條數 |
| :--- | :--- | :---: |
| `zh-CN` | 简体中文 | 1,527 |
| `zh-TW` | 繁體中文 | 1,527 |
| `ja` | 日本語 | 1,527 |
| `ko` | 한국어 | 1,527 |
| `es` | Español | 1,527 |
| `de` | Deutsch | 1,527 |
| `fr` | Français | 1,527 |
| `ru` | Русский | 1,527 |

## 環境需求

- Android 14 以上（Antigravity Mobile 最低需求）
- Root（KernelSU / Magisk / APatch）與 Zygisk
- LSPosed（`xposedminversion >= 93`）

## 安裝與使用

1. 前往 [Releases](https://github.com/ACh4nc3/AgyL10n/releases) 下載並安裝 `AgyL10n`。
2. 開啟 **LSPosed 管理器 → 模組 → 啟用 AgyL10n**，確認作用域已勾選 `com.google.android.apps.antigravity`。
3. 開啟 **AgyL10n**，選擇「跟隨系統」或指定語言，重新啟動 Antigravity 即可生效。

## 從原始碼建置

```bash
./gradlew :app:assembleRelease
```

## 詞庫更新與貢獻

各語言詞庫依模組分類存放於 `app/src/main/assets/locales/<lang>/`。

```bash
python tools/extract_strings.py --base base.apk --split split_config.zh.apk
python tools/validate_locales.py
```

## 授權條款

本專案採用 [MIT License](../LICENSE) 開源授權，允許個人與商業用途自由使用、修改與散佈。

AgyL10n 為獨立開源專案，與 Google 無任何關聯。
