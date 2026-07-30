package com.mova.wallet

import android.app.Application
import com.mova.wallet.di.AppContainer

class MovaWalletApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
