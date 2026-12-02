package com.arshiaexplains.planti.util

import android.content.Context
import android.content.res.Configuration
import com.arshiaexplains.planti.data.local.entity.AppLanguage
import java.util.Locale

object LocaleContextHelper {

    fun wrapContext(base: Context, language: AppLanguage): Context {
        val locale = Locale.forLanguageTag(language.code)
        val config = Configuration(base.resources.configuration)
        config.setLocale(locale)
        config.setLayoutDirection(locale)
        return base.createConfigurationContext(config)
    }
}
