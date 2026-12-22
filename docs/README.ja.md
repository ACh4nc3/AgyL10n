[简体中文](../README.md) | [English](README.en.md) | [繁體中文](README.zh-TW.md) | 日本語 | [한국어](README.ko.md) | [Español](README.es.md) | [Deutsch](README.de.md) | [Français](README.fr.md) | [Русский](README.ru.md)

# AgyL10n

<img src="icon.svg" width="76" height="76" alt="AgyL10n icon" />

Google Antigravity Mobile（`com.google.android.apps.antigravity`）向けの多言語ローカライズ LSPosed モジュールです。

[![Release](https://img.shields.io/github/v/release/ACh4nc3/AgyL10n?logo=github&label=Release&color=007AFF)](https://github.com/ACh4nc3/AgyL10n/releases/latest)
[![Telegram](https://img.shields.io/badge/Telegram-@MidzysNest-26A5E4?logo=telegram&logoColor=white)](https://t.me/MidzysNest)
[![Downloads](https://img.shields.io/github/downloads/ACh4nc3/AgyL10n/total?logo=github&label=Downloads&color=34C759)](https://github.com/ACh4nc3/AgyL10n/releases)
[![Languages](https://img.shields.io/badge/Languages-8-0A84FF?logo=googletranslate&logoColor=white)](../README.md#支持语言)
[![LSPosed](https://img.shields.io/badge/LSPosed-API%2093+-2C2C2E?logo=android&logoColor=3DDC84)](../README.md#环境要求)
[![License](https://img.shields.io/github/license/ACh4nc3/AgyL10n?logo=opensourceinitiative&logoColor=white&label=License&color=FF9500)](../LICENSE)

## 概要

AgyL10n は元の APK を改変・再署名することなく、実行時にリソース名ベースで Android の `Resources` をフックして UI をローカライズします。システム言語に依存せず、アプリ単体で表示言語を切り替えられます。

## 対応言語

| コード | 言語 | 項目数 |
| :--- | :--- | :---: |
| `zh-CN` | 简体中文 | 1,527 |
| `zh-TW` | 繁體中文 | 1,527 |
| `ja` | 日本語 | 1,527 |
| `ko` | 한국어 | 1,527 |
| `es` | Español | 1,527 |
| `de` | Deutsch | 1,527 |
| `fr` | Français | 1,527 |
| `ru` | Русский | 1,527 |

## 動作要件

- Android 14 以上（Antigravity Mobile の要件）
- Root（KernelSU / Magisk / APatch）および Zygisk
- LSPosed（`xposedminversion >= 93`）

## インストール

1. [Releases](https://github.com/ACh4nc3/AgyL10n/releases) から `AgyL10n` をダウンロードしてインストールします。
2. **LSPosed Manager → モジュール → AgyL10n** を有効にし、スコープで `com.google.android.apps.antigravity` が選択されていることを確認します。
3. **AgyL10n** を開いて言語を選択し、Antigravity を再起動します。

## ビルド

```bash
./gradlew :app:assembleRelease
```

## 翻訳の更新・コントリビュート

翻訳辞書は `app/src/main/assets/locales/<lang>/` に機能単位で分割されています。

```bash
python tools/extract_strings.py --base base.apk --split split_config.zh.apk
python tools/validate_locales.py
```

## ライセンス

[MIT License](../LICENSE) の下で公開されています。個人・商用を問わず利用、改変、再配布が可能です。

AgyL10n は独立したオープンソースプロジェクトであり、Google とは無関係です。
