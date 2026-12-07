package com.example.qamqorapp.presentation

import android.annotation.SuppressLint
import android.content.Context
import android.content.res.Configuration
import java.util.Locale

@SuppressLint("AppBundleLocaleChanges")
fun Context.localizedFor(tag: String): Context {
    val locale = if (tag.equals("ru", ignoreCase = true)) {
        Locale.forLanguageTag("ru")
    } else {
        Locale.forLanguageTag("en")
    }
    Locale.setDefault(locale)
    val config = Configuration(resources.configuration)
    config.setLocale(locale)
    return createConfigurationContext(config)
}
