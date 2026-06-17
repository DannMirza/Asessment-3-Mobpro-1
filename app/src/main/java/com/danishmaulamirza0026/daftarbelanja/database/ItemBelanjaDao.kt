package com.danishmaulamirza0026.daftarbelanja.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.danishmaulamirza0026.daftarbelanja.model.ItemBelanja
import kotlinx.coroutines.flow.Flow

@Dao
interface ItemBelanjaDao {

    @Insert(onConflict = androidx.room.OnConflictStrategy.REPLACE)
    suspend fun insert(item: ItemBelanja): Long

    @Update
    suspend fun update(item: ItemBelanja)

    @Query("SELECT * FROM item_belanja ORDER BY id DESC")
    fun getAllItem(): Flow<List<ItemBelanja>>

    @Query("SELECT * FROM item_belanja WHERE id = :id")
    suspend fun getItemById(id: Int): ItemBelanja?

    @Query("DELETE FROM item_belanja WHERE id = :id")
    suspend fun deleteById(id: Int)

    @Insert(onConflict = androidx.room.OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<ItemBelanja>)

    @Query("DELETE FROM item_belanja WHERE user_id = :userId AND is_synced = 1")
    suspend fun deleteSyncedByUserId(userId: String)

    @Query("DELETE FROM item_belanja")
    suspend fun deleteAll()

    @Query("SELECT * FROM item_belanja WHERE is_synced = 0")
    suspend fun getUnsyncedItems(): List<ItemBelanja>
}
