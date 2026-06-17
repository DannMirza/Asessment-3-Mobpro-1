package com.danishmaulamirza0026.daftarbelanja.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.squareup.moshi.Json

@Entity(tableName = "item_belanja")
data class ItemBelanja(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    @param:Json(name = "user_id")
    @ColumnInfo(name = "user_id")
    val userId: String = "",
    val nama: String = "",
    val deskripsi: String = "",
    val harga: Int = 0,
    @param:Json(name = "sudah_dibeli")
    @ColumnInfo(name = "sudah_dibeli")
    val sudahDibeli: Boolean = false,
    @param:Json(name = "gambar_url")
    @ColumnInfo(name = "gambar_url")
    val gambarUrl: String? = null,
    @param:Json(name = "created_at")
    @ColumnInfo(name = "created_at")
    val createdAt: String? = null,
    @param:Json(name = "is_synced")
    @ColumnInfo(name = "is_synced")
    val isSynced: Boolean = true
)
