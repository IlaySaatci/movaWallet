package com.mova.wallet

import android.app.Application
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import com.mova.wallet.di.AppContainer
import com.mova.wallet.util.LocaleHelper

class MovaWalletApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        if (AppCompatDelegate.getApplicationLocales().isEmpty) {
            AppCompatDelegate.setApplicationLocales(
                LocaleListCompat.forLanguageTags(LocaleHelper.TR)
            )
        }
        container = AppContainer(this)
    }
}
