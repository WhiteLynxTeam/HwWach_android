package ed.maevski.hwwach.common

import android.app.Activity
import android.app.LocaleManager
import android.content.Context
import android.content.res.Configuration
import android.os.Build
import android.os.LocaleList
import java.util.Locale

enum class AppLanguage(val tag: String) {
    SYSTEM(""),
    RUSSIAN("ru"),
    ENGLISH("en");

    companion object {
        private const val PREFERENCES = "app_language"
        private const val KEY = "language_tag"

        fun current(context: Context): AppLanguage {
            val tag = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                context.getSystemService(LocaleManager::class.java)?.applicationLocales?.get(0)?.language
            } else {
                context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE).getString(KEY, null)
            }
            return entries.firstOrNull { it.tag == tag } ?: SYSTEM
        }

        fun apply(activity: Activity, language: AppLanguage) {
            if (current(activity) == language) return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                activity.getSystemService(LocaleManager::class.java)?.let { manager ->
                    manager.applicationLocales = LocaleList.forLanguageTags(language.tag)
                }
            } else {
                activity.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE)
                    .edit().putString(KEY, language.tag).apply()
                activity.recreate()
            }
        }

        fun localize(context: Context): Context {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) return context
            val language = current(context)
            if (language == SYSTEM) return context
            val configuration = Configuration(context.resources.configuration)
            configuration.setLocales(LocaleList(Locale.forLanguageTag(language.tag)))
            return context.createConfigurationContext(configuration)
        }
    }
}
