package io.github.agyl10n.xposed

import android.icu.text.PluralRules
import io.github.agyl10n.model.LocaleConfig
import org.json.JSONObject
import java.util.Locale
import java.util.zip.ZipFile

internal class TranslationStore(
    val localeCode: String,
    val javaLocale: Locale,
    private val strings: Map<String, String>,
    private val plurals: Map<String, Map<String, String>>
) {
    private val pluralRules: PluralRules = PluralRules.forLocale(javaLocale)

    val size: Int get() = strings.size + plurals.size

    fun getString(entryName: String): String? = strings[entryName]

    fun getPlural(entryName: String, quantity: Int): String? {
        val forms = plurals[entryName] ?: return null
        val category = pluralRules.select(quantity.toDouble())
        return forms[category] ?: forms["other"] ?: forms.values.firstOrNull()
    }

    companion object {
        fun loadFromApk(apkPath: String, localeCode: String): TranslationStore? {
            if (localeCode !in LocaleConfig.SUPPORTED_CODES) return null
            val strings = HashMap<String, String>(2048)
            val plurals = HashMap<String, Map<String, String>>(32)

            ZipFile(apkPath).use { zip ->
                for (domainFile in LocaleConfig.DOMAIN_FILES) {
                    val entry = zip.getEntry("assets/locales/$localeCode/$domainFile") ?: continue
                    val raw = zip.getInputStream(entry).bufferedReader(Charsets.UTF_8).use { it.readText() }
                    val root = JSONObject(raw)

                    root.optJSONObject("strings")?.let { sObj ->
                        val keys = sObj.keys()
                        while (keys.hasNext()) {
                            val k = keys.next()
                            val v = sObj.optString(k, "")
                            if (v.isNotEmpty()) strings[k] = v
                        }
                    }

                    root.optJSONObject("plurals")?.let { pObj ->
                        val keys = pObj.keys()
                        while (keys.hasNext()) {
                            val k = keys.next()
                            val formsObj = pObj.optJSONObject(k) ?: continue
                            val formMap = HashMap<String, String>(6)
                            val fKeys = formsObj.keys()
                            while (fKeys.hasNext()) {
                                val fk = fKeys.next()
                                val fv = formsObj.optString(fk, "")
                                if (fv.isNotEmpty()) formMap[fk] = fv
                            }
                            if (formMap.isNotEmpty()) plurals[k] = formMap
                        }
                    }
                }
            }

            if (strings.isEmpty() && plurals.isEmpty()) return null
            return TranslationStore(
                localeCode = localeCode,
                javaLocale = LocaleConfig.toJavaLocale(localeCode),
                strings = strings,
                plurals = plurals
            )
        }
    }
}
