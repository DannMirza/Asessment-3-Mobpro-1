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
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File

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
                syncUnsavedItems()

                val result = Api.service.getItems(userId = "eq.$userId")
                dao.deleteSyncedByUserId(userId)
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

    private suspend fun syncUnsavedItems() {
        try {
            val unsynced = dao.getUnsyncedItems()
            for (item in unsynced) {
                var finalImageUrl = item.gambarUrl
                
                if (finalImageUrl != null && !finalImageUrl.startsWith("http")) {
                    try {
                        val file = File(finalImageUrl)
                        if (file.exists()) {
                            val requestBody = file.asRequestBody("image/jpeg".toMediaTypeOrNull())
                            val imageName = "img_${System.currentTimeMillis()}.jpg"
                            Api.service.uploadImage(imageName = imageName, file = requestBody)
                            finalImageUrl = Api.getImageUrl(imageName)
                        }
                    } catch (_: Exception) {
                        continue
                    }
                }

                val body = mutableMapOf<String, Any>(
                    "user_id" to item.userId,
                    "nama" to item.nama,
                    "deskripsi" to item.deskripsi,
                    "harga" to item.harga,
                    "sudah_dibeli" to item.sudahDibeli
                )
                if (finalImageUrl != null) body["gambar_url"] = finalImageUrl
                if (item.createdAt != null) body["created_at"] = item.createdAt

                if (item.createdAt == null) {
                    Api.service.postItem(item = body)
                } else {
                    Api.service.updateItem(id = "eq.${item.id}", item = body)
                }
                
                dao.update(item.copy(isSynced = true, gambarUrl = finalImageUrl))
            }
        } catch (_: Exception) {
        }
    }
}
