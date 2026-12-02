package com.jb.voyageur

import android.app.Application
import com.jb.voyageur.core.di.initKoin
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger

class VoyageurApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        
        initKoin {
            androidLogger()
            androidContext(this@VoyageurApplication)
        }
    }
}
