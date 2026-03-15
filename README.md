# StockEase - Inventory Management System

**StockEase** is a robust, offline-first Android application designed specifically for local grocery stores and small businesses to manage their inventory, track sales, and generate daily reports with ease.

## 🚀 Features

*   **Inventory Management**: Easily add new products, view existing stock, and update quantities.
*   **Sales Tracking**: Record daily sales transactions and automatically update stock levels.
*   **Smart Reporting**: 
    *   **Daily Reports**: View a summary of sales and stock movement for the day.
    *   **Low Stock Alerts**: Get notified when products are running low to prevent stockouts.
*   **Secure Authentication**: Simple login system to protect business data.
*   **Multi-language Support**: Supports English and Gujarati to cater to local store owners.
*   **Data Security**: 
    *   **Local Database**: Uses Room persistence for fast, offline access.
    *   **Backup & Restore**: Secure JSON-based backup system with "Trial Stamping" to prevent unauthorized data migration.
*   **Business Licensing Model**:
    *   **30-Day Free Trial**: Automatically starts on first login.
    *   **Soft Lock**: Core features are disabled after the trial expires, while data remains visible.
    *   **Secret Premium Unlock**: A hidden mechanism for developers to permanently unlock the full app for clients.

## 🛠 Tech Stack

*   **Language**: Kotlin
*   **Architecture**: MVVM (Model-View-ViewModel)
*   **Database**: Room Persistence Library
*   **UI**: ViewBinding, Material Design
*   **Components**: LiveData, ViewModel, Coroutines, SharedPreferences

## 📱 How to Test

1.  **Default Login**:
    *   **Phone**: `1234567890`
    *   **Password**: `password`
2.  **Premium Unlock**:
    *   Navigate to **Settings**.
    *   Tap the **Toolbar Title** 7 times.
    *   Enter Code: `UNLOCK_PREMIUM_2024`

## 📸 Screenshots

*(Add your screenshots to a folder named `screenshots` in the root and link them here)*

---
Developed for local businesses to simplify digital inventory management.
