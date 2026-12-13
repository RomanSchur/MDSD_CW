package com.example.coursework_23.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.coursework_23.data.local.entity.DishEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface DishDao {
    @Query("SELECT * FROM dishes ORDER BY isFavorite DESC, id ASC")
    fun observeAllDishes(): Flow<List<DishEntity>>

    @Query("SELECT * FROM dishes ORDER BY id ASC")
    suspend fun getAllDishesOnce(): List<DishEntity>

    @Query("SELECT COUNT(*) FROM dishes")
    suspend fun countDishes(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDish(dish: DishEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(dishes: List<DishEntity>)

    @Update
    suspend fun updateDish(dish: DishEntity)

    @Delete
    suspend fun deleteDish(dish: DishEntity)

    @Query("UPDATE dishes SET isFavorite = :favorite, updatedAt = :updatedAt WHERE id = :dishId")
    suspend fun setFavorite(dishId: Long, favorite: Boolean, updatedAt: Long = System.currentTimeMillis())
}
