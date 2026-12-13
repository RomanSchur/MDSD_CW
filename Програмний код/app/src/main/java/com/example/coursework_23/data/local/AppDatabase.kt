package com.example.coursework_23.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.coursework_23.data.local.dao.AddressDao
import com.example.coursework_23.data.local.dao.CartDao
import com.example.coursework_23.data.local.dao.DishDao
import com.example.coursework_23.data.local.dao.OrderDao
import com.example.coursework_23.data.local.entity.AddressEntity
import com.example.coursework_23.data.local.entity.CartItemEntity
import com.example.coursework_23.data.local.entity.DishEntity
import com.example.coursework_23.data.local.entity.OrderEntity
import com.example.coursework_23.data.local.entity.OrderItemEntity

@Database(
    entities = [
        DishEntity::class,
        AddressEntity::class,
        CartItemEntity::class,
        OrderEntity::class,
        OrderItemEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun dishDao(): DishDao
    abstract fun addressDao(): AddressDao
    abstract fun cartDao(): CartDao
    abstract fun orderDao(): OrderDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "smakodostavka.db"
                ).fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
