package com.danishmaulamirza0026.daftarbelanja.screen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.danishmaulamirza0026.daftarbelanja.database.ItemBelanjaDao
import com.danishmaulamirza0026.daftarbelanja.model.ItemBelanja
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class DetailViewModel (private val dao: ItemBelanjaDao) : ViewModel() {

    suspend fun getItem(id: Long): ItemBelanja? {
        return dao.getItemById(id)
    }

    fun insert(nama: String, jumlah: String, satuan: String, kategori: String) {
        val item = ItemBelanja(nama = nama, jumlah = jumlah, satuan = satuan, kategori = kategori)
        viewModelScope.launch(Dispatchers.IO) {
            dao.insert(item)
        }
    }

    fun update(id: Long, nama: String, jumlah: String, satuan: String, kategori: String, sudahDibeli: Boolean) {
        val item = ItemBelanja(
            id = id,
            nama = nama,
            jumlah = jumlah,
            satuan = satuan,
            kategori = kategori,
            sudahDibeli = sudahDibeli
        )
        viewModelScope.launch(Dispatchers.IO) {
            dao.update(item)
        }
    }
    fun delete(id: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.deleteById(id)
        }
    }
}