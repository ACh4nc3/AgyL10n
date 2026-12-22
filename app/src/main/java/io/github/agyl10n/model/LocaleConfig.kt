package io.github.agyl10n.model

import java.util.Locale

data class LocaleEntry(
    val code: String,
    val nativeName: String,
    val englishName: String,
    val bcp47: String
)

enum class ThemePreference(val value: Int) {
    SYSTEM(0),
    LIGHT(1),
    DARK(2);

    companion object {
        fun fromInt(v: Int): ThemePreference = entries.firstOrNull { it.value == v } ?: SYSTEM
    }
}

data class ModuleUiState(
    val isLoaded: Boolean = false,
    val isModuleActive: Boolean = false,
    val enabled: Boolean = true,
    val selectedLanguage: String = LocaleConfig.LANG_AUTO,
    val syncSystemLocale: Boolean = true,
    val logMissingKeys: Boolean = false,
    val themePreference: ThemePreference = ThemePreference.SYSTEM,
    val locales: List<LocaleEntry> = LocaleConfig.DEFAULT_LOCALES,
    val entryCount: Int = 1527,
    val targetVersion: String? = null,
    val resolvedAutoLocale: LocaleEntry? = null
)

object LocaleConfig {
    const val MODULE_PACKAGE = "io.github.agyl10n"
    const val TARGET_PACKAGE = "com.google.android.apps.antigravity"
    const val PREFS_NAME = "agyl10n_prefs"
    const val ACTION_RESTART_TARGET = "io.github.agyl10n.ACTION_RESTART_TARGET"
    const val EXTRA_RESTART_TOKEN = "token"
    const val RESTART_TOKEN = "agyl10n_restart"
    const val GITHUB_REPO_URL = "https://github.com/ACh4nc3/AgyL10n"

    const val KEY_ENABLED = "enabled"
    const val KEY_LANGUAGE = "language"
    const val KEY_SYNC_SYSTEM_LOCALE = "sync_system_locale"
    const val KEY_LOG_MISSING = "log_missing_keys"
    const val KEY_THEME = "theme_mode"

    const val LANG_AUTO = "auto"
    const val LANG_ENGLISH = "en"

    val DOMAIN_FILES = listOf(
        "conversation.json",
        "projects_home.json",
        "artifacts_markdown.json",
        "composer_newrun_models.json",
        "plugins_credentials_sandbox.json",
        "settings_signin_remote.json"
    )

    val DEFAULT_LOCALES = listOf(
        LocaleEntry("zh-CN", "简体中文", "Simplified Chinese", "zh-CN"),
        LocaleEntry("zh-TW", "繁體中文", "Traditional Chinese", "zh-TW"),
        LocaleEntry("ja", "日本語", "Japanese", "ja-JP"),
        LocaleEntry("ko", "한국어", "Korean", "ko-KR"),
        LocaleEntry("es", "Español", "Spanish", "es-ES"),
        LocaleEntry("de", "Deutsch", "German", "de-DE"),
        LocaleEntry("fr", "Français", "French", "fr-FR"),
        LocaleEntry("ru", "Русский", "Russian", "ru-RU")
    )

    val SUPPORTED_CODES: Set<String> = DEFAULT_LOCALES.mapTo(HashSet()) { it.code }

    fun resolveSystemLocaleCode(locale: Locale = Locale.getDefault()): String {
        val lang = locale.language.lowercase(Locale.ROOT)
        return when (lang) {
            "zh" -> {
                val script = locale.script.lowercase(Locale.ROOT)
                val country = locale.country.uppercase(Locale.ROOT)
                if (script == "hant" || country == "TW" || country == "HK" || country == "MO") {
                    "zh-TW"
                } else {
                    "zh-CN"
                }
            }
            "ja" -> "ja"
            "ko" -> "ko"
            "es" -> "es"
            "de" -> "de"
            "fr" -> "fr"
            "ru" -> "ru"
            else -> LANG_ENGLISH
        }
    }

    fun toJavaLocale(code: String): Locale = when (code) {
        "zh-CN" -> Locale.SIMPLIFIED_CHINESE
        "zh-TW" -> Locale.TRADITIONAL_CHINESE
        "ja" -> Locale.JAPANESE
        "ko" -> Locale.KOREAN
        "es" -> Locale("es", "ES")
        "de" -> Locale.GERMAN
        "fr" -> Locale.FRENCH
        "ru" -> Locale("ru", "RU")
        "en" -> Locale.ENGLISH
        else -> Locale.getDefault()
    }

    fun findEntry(code: String, list: List<LocaleEntry> = DEFAULT_LOCALES): LocaleEntry? =
        list.firstOrNull { it.code == code }
}
