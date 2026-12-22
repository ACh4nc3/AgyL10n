package io.github.agyl10n.xposed

import android.app.Activity
import android.app.Application
import android.content.BroadcastReceiver
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.IntentFilter
import android.content.res.Configuration
import android.content.res.Resources
import android.os.Build
import android.os.Handler
import android.os.LocaleList
import android.os.Looper
import android.os.Process
import android.util.Log
import de.robv.android.xposed.IXposedHookLoadPackage
import de.robv.android.xposed.IXposedHookZygoteInit
import de.robv.android.xposed.XC_MethodHook
import de.robv.android.xposed.XSharedPreferences
import de.robv.android.xposed.XposedBridge
import de.robv.android.xposed.XposedHelpers
import de.robv.android.xposed.callbacks.XC_LoadPackage
import io.github.agyl10n.model.LocaleConfig
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.system.exitProcess

class AgyL10nHook : IXposedHookZygoteInit, IXposedHookLoadPackage {

    companion object {
        private const val TAG = "AgyL10n"
        private const val TAG_MISSING = "AgyL10nMissing"
        private const val SENTINEL_NONE = "\u0000"

        @Volatile
        private var moduleApkPath: String? = null
    }

    private val idToNameCache = ConcurrentHashMap<Int, String>(2048)
    private val loggedMissing = ConcurrentHashMap.newKeySet<String>()
    private val inHook = ThreadLocal.withInitial { false }
    private val restartReceiverRegistered = AtomicBoolean(false)

    override fun initZygote(startupParam: IXposedHookZygoteInit.StartupParam) {
        moduleApkPath = startupParam.modulePath
    }

    override fun handleLoadPackage(lpparam: XC_LoadPackage.LoadPackageParam) {
        if (lpparam.packageName != LocaleConfig.TARGET_PACKAGE) return

        // Always register the self-restart receiver so AgyL10n can cold-restart Antigravity
        // even when KernelSU/Magisk root has not been granted to the AgyL10n app itself.
        hookRestartReceiver()

        val prefs = XSharedPreferences(LocaleConfig.MODULE_PACKAGE, LocaleConfig.PREFS_NAME)
        prefs.reload()

        val enabled = prefs.getBoolean(LocaleConfig.KEY_ENABLED, true)
        if (!enabled) {
            XposedBridge.log("$TAG: Disabled by user preference.")
            return
        }

        val configuredLang = prefs.getString(LocaleConfig.KEY_LANGUAGE, LocaleConfig.LANG_AUTO)
            ?: LocaleConfig.LANG_AUTO
        val syncSystemLocale = prefs.getBoolean(LocaleConfig.KEY_SYNC_SYSTEM_LOCALE, true)
        val logMissing = prefs.getBoolean(LocaleConfig.KEY_LOG_MISSING, false)

        val resolvedLang = if (configuredLang == LocaleConfig.LANG_AUTO) {
            LocaleConfig.resolveSystemLocaleCode(Locale.getDefault())
        } else {
            configuredLang
        }

        if (syncSystemLocale && configuredLang != LocaleConfig.LANG_AUTO) {
            hookLocaleSync(LocaleConfig.toJavaLocale(resolvedLang))
        }

        if (resolvedLang == LocaleConfig.LANG_ENGLISH) {
            XposedBridge.log("$TAG: Active locale resolved to English; skipping resource override.")
            return
        }

        val apkPath = moduleApkPath
        if (apkPath.isNullOrEmpty()) {
            XposedBridge.log("$TAG: moduleApkPath unavailable.")
            return
        }

        val store = try {
            TranslationStore.loadFromApk(apkPath, resolvedLang)
        } catch (t: Throwable) {
            XposedBridge.log("$TAG: Failed to load locale '$resolvedLang': ${t.message}")
            null
        } ?: return

        XposedBridge.log("$TAG: Loaded '$resolvedLang' (${store.size} entries) for ${lpparam.packageName}")
        hookResources(store, logMissing)
    }

    private fun hookRestartReceiver() {
        try {
            XposedHelpers.findAndHookMethod(
                Application::class.java,
                "onCreate",
                object : XC_MethodHook() {
                    override fun afterHookedMethod(param: MethodHookParam) {
                        val app = param.thisObject as? Application ?: return
                        if (app.packageName != LocaleConfig.TARGET_PACKAGE) return
                        if (!restartReceiverRegistered.compareAndSet(false, true)) return

                        val receiver = object : BroadcastReceiver() {
                            override fun onReceive(context: Context?, intent: Intent?) {
                                if (intent?.action != LocaleConfig.ACTION_RESTART_TARGET) return
                                if (intent.getStringExtra(LocaleConfig.EXTRA_RESTART_TOKEN) != LocaleConfig.RESTART_TOKEN) {
                                    return
                                }
                                resultCode = Activity.RESULT_OK
                                Handler(Looper.getMainLooper()).postDelayed({
                                    Process.killProcess(Process.myPid())
                                    exitProcess(0)
                                }, 80L)
                            }
                        }

                        val filter = IntentFilter(LocaleConfig.ACTION_RESTART_TARGET)
                        try {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                app.registerReceiver(receiver, filter, Context.RECEIVER_EXPORTED)
                            } else {
                                @Suppress("DEPRECATION")
                                app.registerReceiver(receiver, filter)
                            }
                        } catch (t: Throwable) {
                            XposedBridge.log("$TAG: Failed to register restart receiver: ${t.message}")
                        }
                    }
                }
            )
        } catch (t: Throwable) {
            XposedBridge.log("$TAG: Hook Application.onCreate failed: ${t.message}")
        }
    }

    private fun hookLocaleSync(targetLocale: Locale) {
        try {
            Locale.setDefault(targetLocale)
            XposedHelpers.findAndHookMethod(
                ContextWrapper::class.java,
                "attachBaseContext",
                Context::class.java,
                object : XC_MethodHook() {
                    override fun beforeHookedMethod(param: MethodHookParam) {
                        val base = param.args[0] as? Context ?: return
                        if (base.packageName != LocaleConfig.TARGET_PACKAGE) return
                        try {
                            Locale.setDefault(targetLocale)
                            val config = Configuration(base.resources.configuration)
                            val locales = LocaleList(targetLocale)
                            LocaleList.setDefault(locales)
                            config.setLocales(locales)
                            param.args[0] = base.createConfigurationContext(config)
                        } catch (_: Throwable) {
                            // Never disrupt context attachment
                        }
                    }
                }
            )
        } catch (t: Throwable) {
            XposedBridge.log("$TAG: Locale sync hook failed: ${t.message}")
        }
    }

    private fun hookResources(store: TranslationStore, logMissing: Boolean) {
        val textHook = object : XC_MethodHook() {
            override fun beforeHookedMethod(param: MethodHookParam) {
                if (inHook.get() == true) return
                val id = param.args[0] as? Int ?: return
                if ((id ushr 24) != 0x7f) return

                val res = param.thisObject as? Resources ?: return
                val entryName = resolveEntryName(res, id) ?: return
                val translated = store.getString(entryName)
                if (translated != null) {
                    param.result = translated
                } else if (logMissing && loggedMissing.add(entryName)) {
                    logOriginalAfter(res, id, entryName)
                }
            }
        }

        try {
            XposedHelpers.findAndHookMethod(
                Resources::class.java,
                "getText",
                Int::class.javaPrimitiveType,
                textHook
            )
        } catch (t: Throwable) {
            XposedBridge.log("$TAG: Hook Resources.getText(int) failed: ${t.message}")
        }

        try {
            XposedHelpers.findAndHookMethod(
                Resources::class.java,
                "getText",
                Int::class.javaPrimitiveType,
                CharSequence::class.java,
                textHook
            )
        } catch (t: Throwable) {
            XposedBridge.log("$TAG: Hook Resources.getText(int, CharSequence) failed: ${t.message}")
        }

        try {
            XposedHelpers.findAndHookMethod(
                Resources::class.java,
                "getQuantityText",
                Int::class.javaPrimitiveType,
                Int::class.javaPrimitiveType,
                object : XC_MethodHook() {
                    override fun beforeHookedMethod(param: MethodHookParam) {
                        if (inHook.get() == true) return
                        val id = param.args[0] as? Int ?: return
                        if ((id ushr 24) != 0x7f) return
                        val quantity = param.args[1] as? Int ?: return

                        val res = param.thisObject as? Resources ?: return
                        val entryName = resolveEntryName(res, id) ?: return
                        val translated = store.getPlural(entryName, quantity)
                        if (translated != null) {
                            param.result = translated
                        } else if (logMissing && loggedMissing.add("plural:$entryName")) {
                            Log.d(TAG_MISSING, "[missing plural] $entryName (qty=$quantity)")
                        }
                    }
                }
            )
        } catch (t: Throwable) {
            XposedBridge.log("$TAG: Hook Resources.getQuantityText(int, int) failed: ${t.message}")
        }
    }

    private fun resolveEntryName(res: Resources, id: Int): String? {
        idToNameCache[id]?.let { cached ->
            return if (cached == SENTINEL_NONE) null else cached
        }
        inHook.set(true)
        return try {
            val type = res.getResourceTypeName(id)
            if (type != "string" && type != "plurals") {
                idToNameCache[id] = SENTINEL_NONE
                null
            } else {
                val name = res.getResourceEntryName(id)
                idToNameCache[id] = name
                name
            }
        } catch (_: Throwable) {
            idToNameCache[id] = SENTINEL_NONE
            null
        } finally {
            inHook.set(false)
        }
    }

    private fun logOriginalAfter(res: Resources, id: Int, entryName: String) {
        inHook.set(true)
        try {
            val orig = res.getText(id)?.toString() ?: ""
            if (orig.any { it in 'A'..'Z' || it in 'a'..'z' }) {
                Log.d(TAG_MISSING, "[missing string] $entryName = $orig")
            }
        } catch (_: Throwable) {
            // ignore
        } finally {
            inHook.set(false)
        }
    }
}
