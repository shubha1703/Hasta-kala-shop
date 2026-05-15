package com.shubha.hastakalashop.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(entities = [Sale::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun saleDao(): SaleDao

    companion object {
        @Volatile
        private var Instance: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return Instance ?: synchronized(this) {
                Room.databaseBuilder(context, AppDatabase::class.java, "hastakala_db")
                    .fallbackToDestructiveMigration()
                    .addCallback(object : RoomDatabase.Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            // Pre-populate dummy data on first launch
                            Instance?.let { database ->
                                CoroutineScope(Dispatchers.IO).launch {
                                    val dao = database.saleDao()
                                    dao.insertSale(Sale(productName = "Banana Fiber Bag", color = "Natural", quantity = 1, price = 450.0, date = System.currentTimeMillis(), stockLeft = 1))
                                    dao.insertSale(Sale(productName = "Keychains", color = "Multi", quantity = 5, price = 50.0, date = System.currentTimeMillis(), stockLeft = 2))
                                    dao.insertSale(Sale(productName = "Decorative Mat", color = "Jute", quantity = 2, price = 300.0, date = System.currentTimeMillis(), stockLeft = 15))
                                }
                            }
                        }
                    })
                    .build()
                    .also { Instance = it }
            }
        }
    }
}
