package com.danishmaulamirza0026.daftarbelanja.screen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.danishmaulamirza0026.daftarbelanja.database.ItemBelanjaDao
import com.danishmaulamirza0026.daftarbelanja.model.ItemBelanja
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import com.danishmaulamirza0026.daftarbelanja.network.Api
import com.danishmaulamirza0026.daftarbelanja.network.ApiStatus

class MainViewModel(private val dao: ItemBelanjaDao) : ViewModel() {
    val data: StateFlow<List<ItemBelanja>> = dao.getAllItem().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    var status = MutableStateFlow(ApiStatus.SUCCESS)
        private set

    var errorMessage = MutableStateFlow<String?>(null)
        private set

    fun retrieveData(userId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            status.value = ApiStatus.LOADING
            try {
                val result = Api.service.getItems(userId = "eq.$userId")
                // PENTING: Bersihkan data lokal dan ganti dengan data segar dari server
                // Ini memastikan ID barang di HP sama dengan ID di Server (mencegah data hilang saat diklik)
                dao.deleteByUserId(userId)
                dao.insertAll(result)
                status.value = ApiStatus.SUCCESS
            } catch (_: Exception) {
                errorMessage.value = "Anda sedang offline. Menampilkan data tersimpan."
                status.value = ApiStatus.FAILED
            }
        }
    }

    fun clearMessage() {
        errorMessage.value = null
    }

    fun toggleBeli(item: ItemBelanja) {
        viewModelScope.launch(Dispatchers.IO) {
            val updated = item.copy(sudahDibeli = !item.sudahDibeli)
            try {
                val updateMap = mapOf<String, Any>(
                    "sudah_dibeli" to updated.sudahDibeli
                )
                Api.service.updateItem(id = "eq.${item.id}", item = updateMap)
            } catch (e: Exception) {
                errorMessage.value = "Failed to update server: ${e.message}"
            }
            dao.update(updated)
        }
    }
    
    fun hapusSemua() {
        viewModelScope.launch(Dispatchers.IO) {
            dao.deleteAll()
        }
    }
}
