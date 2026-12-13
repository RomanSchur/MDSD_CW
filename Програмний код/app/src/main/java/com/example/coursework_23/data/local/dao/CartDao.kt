package com.example.coursework_23.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.example.coursework_23.data.local.entity.CartItemEntity
import com.example.coursework_23.data.local.entity.CartItemWithDish
import kotlinx.coroutines.flow.Flow

@Dao
interface CartDao {
    @Transaction
    @Query("SELECT * FROM cart_items ORDER BY addedAt ASC")
    fun observeCartItemsWithDish(): Flow<List<CartItemWithDish>>

    @Transaction
    @Query("SELECT * FROM cart_items ORDER BY addedAt ASC")
    suspend fun getCartItemsWithDishOnce(): List<CartItemWithDish>

    @Query("SELECT * FROM cart_items WHERE dishId = :dishId LIMIT 1")
    suspend fun getCartItem(dishId: Long): CartItemEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCartItem(item: CartItemEntity)

    @Query("DELETE FROM cart_items WHERE dishId = :dishId")
    suspend fun removeCartItem(dishId: Long)

    @Query("DELETE FROM cart_items")
    suspend fun clearCart()
}
