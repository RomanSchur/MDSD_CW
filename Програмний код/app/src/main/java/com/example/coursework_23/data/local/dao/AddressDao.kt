package com.example.coursework_23.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.example.coursework_23.data.local.entity.AddressEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AddressDao {
    @Query("SELECT * FROM delivery_addresses ORDER BY isDefault DESC, id ASC")
    fun observeAllAddresses(): Flow<List<AddressEntity>>

    @Query("SELECT * FROM delivery_addresses ORDER BY isDefault DESC, id ASC")
    suspend fun getAllAddressesOnce(): List<AddressEntity>

    @Query("SELECT COUNT(*) FROM delivery_addresses")
    suspend fun countAddresses(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAddress(address: AddressEntity): Long

    @Update
    suspend fun updateAddress(address: AddressEntity)

    @Delete
    suspend fun deleteAddress(address: AddressEntity)

    @Query("UPDATE delivery_addresses SET isDefault = 0")
    suspend fun clearDefaultFlags()

    @Query("UPDATE delivery_addresses SET isDefault = 1, updatedAt = :updatedAt WHERE id = :addressId")
    suspend fun markDefault(addressId: Long, updatedAt: Long = System.currentTimeMillis())

    @Transaction
    suspend fun setDefaultAddress(addressId: Long) {
        clearDefaultFlags()
        markDefault(addressId)
    }
}
