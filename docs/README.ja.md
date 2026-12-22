# AgyL10n

[English](../README.md) | [简体中文](README.zh-CN.md) | [繁體中文](README.zh-TW.md) | 日本語 | [한국어](README.ko.md) | [Español](README.es.md) | [Deutsch](README.de.md) | [Français](README.fr.md) | [Русский](README.ru.md)

Google Antigravity Mobile（`com.google.android.apps.antigravity`）向けの多言語ローカライズ LSPosed モジュールです。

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

1. Releases から `AgyL10n` をダウンロードしてインストールします。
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
