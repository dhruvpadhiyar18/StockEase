package com.stockease.inventory

import android.app.Application
import com.stockease.inventory.utils.LocaleHelper
import com.stockease.inventory.utils.NotificationHelper

class StockEaseApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        // Apply the saved language every time the app starts.
        LocaleHelper.applySavedLanguage(this)
        // Create the notification channel for low stock alerts.
        NotificationHelper.createNotificationChannel(this)
    }
}
