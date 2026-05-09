package com.danishmaulamirza0026.daftarbelanja.model

import androidx.room.Entity
import androidx.room.PrimaryKey


@Entity(tableName = "item_belanja")
data class ItemBelanja(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val nama: String,
    val jumlah: String,
    val satuan: String,
    val kategori: String,
    val sudahDibeli: Boolean = false
)
