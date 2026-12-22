简体中文 | [English](docs/README.en.md) | [繁體中文](docs/README.zh-TW.md) | [日本語](docs/README.ja.md) | [한국어](docs/README.ko.md) | [Español](docs/README.es.md) | [Deutsch](docs/README.de.md) | [Français](docs/README.fr.md) | [Русский](docs/README.ru.md)

# AgyL10n

<img src="docs/icon.svg" width="76" height="76" alt="AgyL10n icon" />

面向 Google Antigravity Mobile（`com.google.android.apps.antigravity`）的多语言本地化 LSPosed 模块。

[![Release](https://img.shields.io/github/v/release/ACh4nc3/AgyL10n?logo=github&label=Release&color=007AFF)](https://github.com/ACh4nc3/AgyL10n/releases/latest)
[![Telegram](https://img.shields.io/badge/Telegram-@MidzysNest-26A5E4?logo=telegram&logoColor=white)](https://t.me/MidzysNest)
[![Downloads](https://img.shields.io/github/downloads/ACh4nc3/AgyL10n/total?logo=github&label=Downloads&color=34C759)](https://github.com/ACh4nc3/AgyL10n/releases)
[![Languages](https://img.shields.io/badge/Languages-8-0A84FF?logo=googletranslate&logoColor=white)](#支持语言)
[![LSPosed](https://img.shields.io/badge/LSPosed-API%2093+-2C2C2E?logo=android&logoColor=3DDC84)](#环境要求)
[![License](https://img.shields.io/github/license/ACh4nc3/AgyL10n?logo=opensourceinitiative&logoColor=white&label=License&color=FF9500)](LICENSE)

## 简介

AgyL10n 通过 LSPosed 在运行时按资源名拦截 Android `Resources`，在不修改原安装包、不破坏官方签名的前提下实现原生界面本地化，并支持独立切换应用显示语言。

## 支持语言

| 语言代码 | 语言 | 词条数 |
| :--- | :--- | :---: |
| `zh-CN` | 简体中文 | 1,527 |
| `zh-TW` | 繁體中文 | 1,527 |
| `ja` | 日本語 | 1,527 |
| `ko` | 한국어 | 1,527 |
| `es` | Español | 1,527 |
| `de` | Deutsch | 1,527 |
| `fr` | Français | 1,527 |
| `ru` | Русский | 1,527 |

## 环境要求

- Android 14 及以上（Antigravity Mobile 最低要求）
- Root（KernelSU / Magisk / APatch）与 Zygisk
- LSPosed（`xposedminversion >= 93`）

## 安装与使用

1. 前往 [Releases](https://github.com/ACh4nc3/AgyL10n/releases) 下载并安装 `AgyL10n`。
2. 打开 **LSPosed 管理器 → 模块 → 启用 AgyL10n**，确认作用域已勾选 `com.google.android.apps.antigravity`。
3. 打开 **AgyL10n**，选择「跟随系统」或指定语言，重启 Antigravity 即可生效。

## 从源码构建

```bash
./gradlew :app:assembleRelease
```

## 词库更新与贡献

各语言词库按模块存放于 `app/src/main/assets/locales/<lang>/`。

1. 从新版 `base.apk` 提取词条：
   ```bash
   python tools/extract_strings.py --base base.apk --split split_config.zh.apk
   ```
2. 编辑或新增 `app/src/main/assets/locales/<lang>/` 下的 JSON 文件，并在 `locales.json` 中注册新语言。
3. 运行校验脚本检查键名完整性、复数规则与占位符匹配：
   ```bash
   python tools/validate_locales.py
   ```

## 开源协议

本项目基于 [MIT License](LICENSE) 开源，允许个人与商业用途的自由使用、修改与分发。

AgyL10n 为独立开源项目，与 Google 无任何关联。
