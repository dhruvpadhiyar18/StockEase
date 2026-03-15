package com.stockease.inventory.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.stockease.inventory.data.dao.ProductDao
import com.stockease.inventory.data.dao.SaleDao
import com.stockease.inventory.data.dao.UserDao
import com.stockease.inventory.data.model.Product
import com.stockease.inventory.data.model.Sale
import com.stockease.inventory.data.model.User

@Database(entities = [User::class, Product::class, Sale::class], version = 4, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {

    abstract fun userDao(): UserDao
    abstract fun productDao(): ProductDao
    abstract fun saleDao(): SaleDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "stockease_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}