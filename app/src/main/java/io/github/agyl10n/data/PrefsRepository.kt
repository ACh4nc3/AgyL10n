package io.github.agyl10n.data

import android.annotation.SuppressLint
import android.app.Activity
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import io.github.agyl10n.model.LocaleConfig
import io.github.agyl10n.model.LocaleEntry
import io.github.agyl10n.model.ModuleUiState
import io.github.agyl10n.model.ThemePreference
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import org.json.JSONObject
import java.util.Locale
import kotlin.coroutines.resume

class PrefsRepository(private val context: Context) {

    data class PrefsHandle(
        val prefs: SharedPreferences,
        val worldReadableActive: Boolean
    )

    @SuppressLint("WorldReadableFiles")
    @Suppress("DEPRECATION")
    private fun openPrefs(): PrefsHandle {
        return try {
            val prefs = context.getSharedPreferences(
                LocaleConfig.PREFS_NAME,
                Context.MODE_WORLD_READABLE
            )
            PrefsHandle(prefs, true)
        } catch (_: SecurityException) {
            val prefs = context.getSharedPreferences(
                LocaleConfig.PREFS_NAME,
                Context.MODE_PRIVATE
            )
            PrefsHandle(prefs, false)
        }
    }

    private val handle: PrefsHandle by lazy { openPrefs() }

    suspend fun loadState(): ModuleUiState = withContext(Dispatchers.IO) {
        val prefs = handle.prefs
        val (locales, count) = readLocaleMetadata()
        val targetVersion = queryTargetVersion()
        val autoCode = LocaleConfig.resolveSystemLocaleCode(Locale.getDefault())
        val autoEntry = LocaleConfig.findEntry(autoCode, locales)

        ModuleUiState(
            isLoaded = true,
            isModuleActive = handle.worldReadableActive,
            enabled = prefs.getBoolean(LocaleConfig.KEY_ENABLED, true),
            selectedLanguage = prefs.getString(LocaleConfig.KEY_LANGUAGE, LocaleConfig.LANG_AUTO)
                ?: LocaleConfig.LANG_AUTO,
            syncSystemLocale = prefs.getBoolean(LocaleConfig.KEY_SYNC_SYSTEM_LOCALE, true),
            logMissingKeys = prefs.getBoolean(LocaleConfig.KEY_LOG_MISSING, false),
            themePreference = ThemePreference.fromInt(prefs.getInt(LocaleConfig.KEY_THEME, 0)),
            locales = locales,
            entryCount = count,
            targetVersion = targetVersion,
            resolvedAutoLocale = autoEntry
        )
    }

    fun setEnabled(enabled: Boolean) {
        handle.prefs.edit().putBoolean(LocaleConfig.KEY_ENABLED, enabled).apply()
    }

    fun setLanguage(code: String) {
        handle.prefs.edit().putString(LocaleConfig.KEY_LANGUAGE, code).apply()
    }

    fun setSyncSystemLocale(sync: Boolean) {
        handle.prefs.edit().putBoolean(LocaleConfig.KEY_SYNC_SYSTEM_LOCALE, sync).apply()
    }

    fun setLogMissingKeys(log: Boolean) {
        handle.prefs.edit().putBoolean(LocaleConfig.KEY_LOG_MISSING, log).apply()
    }

    fun setThemePreference(theme: ThemePreference) {
        handle.prefs.edit().putInt(LocaleConfig.KEY_THEME, theme.value).apply()
    }

    suspend fun restartAntigravity(): Boolean = withContext(Dispatchers.IO) {
        val pkg = LocaleConfig.TARGET_PACKAGE

        // 1. Try root force-stop first (works immediately if KernelSU/Magisk root is granted to AgyL10n)
        val rootStopped = try {
            val proc = ProcessBuilder("su", "-c", "am force-stop $pkg")
                .redirectErrorStream(true)
                .start()
            proc.waitFor() == 0
        } catch (_: Throwable) {
            false
        }

        if (rootStopped) {
            delay(350L)
            return@withContext launchAntigravity(pkg)
        }

        // 2. Ask the hooked Antigravity process itself to terminate cleanly via ordered broadcast
        // (works on KernelSU without requiring superuser grant for AgyL10n).
        val killedViaHook = sendSelfKillBroadcast(pkg)
        if (killedViaHook) {
            delay(480L)
            return@withContext launchAntigravity(pkg)
        }

        // 3. Neither root nor hooked process responded: open Antigravity App Info so user can force-stop
        // instead of silently resuming an already-running un-restarted process.
        withContext(Dispatchers.Main) {
            try {
                val infoIntent = Intent(
                    Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                    Uri.parse("package:$pkg")
                ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(infoIntent)
            } catch (_: Throwable) {
                // ignore
            }
        }
        false
    }

    private suspend fun sendSelfKillBroadcast(pkg: String): Boolean {
        return withTimeoutOrNull(1200L) {
            suspendCancellableCoroutine { cont ->
                val intent = Intent(LocaleConfig.ACTION_RESTART_TARGET).apply {
                    setPackage(pkg)
                    putExtra(LocaleConfig.EXTRA_RESTART_TOKEN, LocaleConfig.RESTART_TOKEN)
                }
                val resultReceiver = object : BroadcastReceiver() {
                    override fun onReceive(ctx: Context?, i: Intent?) {
                        if (cont.isActive) {
                            cont.resume(resultCode == Activity.RESULT_OK)
                        }
                    }
                }
                try {
                    context.sendOrderedBroadcast(
                        intent,
                        null,
                        resultReceiver,
                        Handler(Looper.getMainLooper()),
                        Activity.RESULT_CANCELED,
                        null,
                        null
                    )
                } catch (_: Throwable) {
                    if (cont.isActive) cont.resume(false)
                }
            }
        } ?: false
    }

    private suspend fun launchAntigravity(pkg: String): Boolean = withContext(Dispatchers.Main) {
        try {
            val intent = context.packageManager.getLaunchIntentForPackage(pkg) ?: return@withContext false
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
            context.startActivity(intent)
            true
        } catch (_: Throwable) {
            false
        }
    }

    private fun queryTargetVersion(): String? {
        return try {
            val info = context.packageManager.getPackageInfo(LocaleConfig.TARGET_PACKAGE, 0)
            val raw = info.versionName ?: return null
            // Compact Google build version e.g. "2026.12.18.1048586977" -> "2026.12.18"
            val parts = raw.split(".")
            if (parts.size >= 3) "${parts[0]}.${parts[1]}.${parts[2]}" else raw
        } catch (_: PackageManager.NameNotFoundException) {
            null
        } catch (_: Throwable) {
            null
        }
    }

    private fun readLocaleMetadata(): Pair<List<LocaleEntry>, Int> {
        val locales = mutableListOf<LocaleEntry>()
        var count = 0
        try {
            val manifestText = context.assets.open("locales/locales.json")
                .bufferedReader().use { it.readText() }
            val root = JSONObject(manifestText)
            val arr = root.getJSONArray("locales")
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                locales.add(
                    LocaleEntry(
                        code = obj.getString("code"),
                        nativeName = obj.getString("nativeName"),
                        englishName = obj.getString("englishName"),
                        bcp47 = obj.getString("bcp47")
                    )
                )
            }
            val domains = root.getJSONArray("domainFiles")
            for (i in 0 until domains.length()) {
                val file = domains.getString(i)
                val text = context.assets.open("locales/en/$file")
                    .bufferedReader().use { it.readText() }
                val json = JSONObject(text)
                count += json.optJSONObject("strings")?.length() ?: 0
                count += json.optJSONObject("plurals")?.length() ?: 0
            }
        } catch (_: Throwable) {
            if (locales.isEmpty()) locales.addAll(LocaleConfig.DEFAULT_LOCALES)
            if (count == 0) count = 1527
        }
        return locales to count
    }
}
