package com.example.lab10


import android.app.Application
import com.yandex.mapkit.MapKitFactory

class App : Application() {
    override fun onCreate() {
        super.onCreate()
        // Инициализация Яндекс Карт
        MapKitFactory.setApiKey("0a441941-4ad0-4119-bd34-5c98d520576c")
    }
}