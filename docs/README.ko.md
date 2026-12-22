[简体中文](../README.md) | [English](README.en.md) | [繁體中文](README.zh-TW.md) | [日本語](README.ja.md) | 한국어 | [Español](README.es.md) | [Deutsch](README.de.md) | [Français](README.fr.md) | [Русский](README.ru.md)

# AgyL10n

<img src="icon.svg" width="76" height="76" alt="AgyL10n icon" />

Google Antigravity Mobile(`com.google.android.apps.antigravity`)용 다국어 현지화 LSPosed 모듈입니다.

[![Release](https://img.shields.io/github/v/release/ACh4nc3/AgyL10n?logo=github&label=Release&color=007AFF)](https://github.com/ACh4nc3/AgyL10n/releases/latest)
[![Telegram](https://img.shields.io/badge/Telegram-@MidzysNest-26A5E4?logo=telegram&logoColor=white)](https://t.me/MidzysNest)
[![Downloads](https://img.shields.io/github/downloads/ACh4nc3/AgyL10n/total?logo=github&label=Downloads&color=34C759)](https://github.com/ACh4nc3/AgyL10n/releases)
[![Languages](https://img.shields.io/badge/Languages-8-0A84FF?logo=googletranslate&logoColor=white)](../README.md#支持语言)
[![LSPosed](https://img.shields.io/badge/LSPosed-API%2093+-2C2C2E?logo=android&logoColor=3DDC84)](../README.md#环境要求)
[![License](https://img.shields.io/github/license/ACh4nc3/AgyL10n?logo=opensourceinitiative&logoColor=white&label=License&color=FF9500)](../LICENSE)

## 개요

AgyL10n은 원본 APK를 수정하거나 재서명하지 않고 런타임에 리소스 이름 기준으로 Android `Resources`를 후킹하여 UI를 번역합니다. 시스템 언어와 별개로 앱 표시 언어를 직접 선택할 수 있습니다.

## 지원 언어

| 코드 | 언어 | 항목 수 |
| :--- | :--- | :---: |
| `zh-CN` | 简体中文 | 1,527 |
| `zh-TW` | 繁體中文 | 1,527 |
| `ja` | 日本語 | 1,527 |
| `ko` | 한국어 | 1,527 |
| `es` | Español | 1,527 |
| `de` | Deutsch | 1,527 |
| `fr` | Français | 1,527 |
| `ru` | Русский | 1,527 |

## 요구 사항

- Android 14 이상 (Antigravity Mobile 요구 사양)
- Root(KernelSU / Magisk / APatch) 및 Zygisk
- LSPosed (`xposedminversion >= 93`)

## 설치 방법

1. [Releases](https://github.com/ACh4nc3/AgyL10n/releases)에서 `AgyL10n` APK를 다운로드하여 설치합니다.
2. **LSPosed Manager → 모듈 → AgyL10n**을 활성화하고 적용 범위에 `com.google.android.apps.antigravity`가 선택되어 있는지 확인합니다.
3. **AgyL10n**에서 언어를 선택한 뒤 Antigravity를 다시 시작합니다.

## 빌드

```bash
./gradlew :app:assembleRelease
```

## 번역 업데이트 및 기여

번역 파일은 `app/src/main/assets/locales/<lang>/`에 도메인별로 구성되어 있습니다.

```bash
python tools/extract_strings.py --base base.apk --split split_config.zh.apk
python tools/validate_locales.py
```

## 라이선스

[MIT License](../LICENSE)에 따라 배포되며 개인 및 상업적 목적의 사용, 수정, 배포를 자유롭게 허용합니다.

AgyL10n은 독립적인 오픈소스 프로젝트이며 Google과 제휴 관계가 아닙니다.
