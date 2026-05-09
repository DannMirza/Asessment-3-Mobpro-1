package com.danishmaulamirza0026.daftarbelanja.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.danishmaulamirza0026.daftarbelanja.model.ItemBelanja
import kotlinx.coroutines.flow.Flow

@Dao
interface ItemBelanjaDao {

    @Insert
    suspend fun insert(item: ItemBelanja)

    @Update
    suspend fun update(item: ItemBelanja)

    @Query("SELECT * FROM item_belanja ORDER BY id DESC")
    fun getAllItem(): Flow<List<ItemBelanja>>

    @Query("SELECT * FROM item_belanja WHERE id = :id")
    suspend fun getItemById(id: Long): ItemBelanja?

    @Query("DELETE FROM item_belanja WHERE id = :id")
    suspend fun deleteById(id: Long)
}
