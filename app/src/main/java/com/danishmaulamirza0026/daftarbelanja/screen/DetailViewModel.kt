package com.danishmaulamirza0026.daftarbelanja.screen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.danishmaulamirza0026.daftarbelanja.database.ItemBelanjaDao
import com.danishmaulamirza0026.daftarbelanja.model.ItemBelanja
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.Dispatchers
import com.danishmaulamirza0026.daftarbelanja.network.Api
import kotlinx.coroutines.launch
import android.graphics.Bitmap
import android.util.Log
import java.io.ByteArrayOutputStream
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody

import android.content.Context
import java.io.File
import java.io.FileOutputStream

class DetailViewModel (private val dao: ItemBelanjaDao, private val context: Context) : ViewModel() {

    var errorMessage = MutableStateFlow<String?>(null)
        private set

    var isSuccess = MutableStateFlow(false)
        private set

    fun clearMessage() {
        errorMessage.value = null
    }

    fun resetSuccess() {
        isSuccess.value = false
    }

    suspend fun getItem(id: Int): ItemBelanja? {
        return dao.getItemById(id)
    }

    fun insert(userId: String, nama: String, deskripsi: String, harga: Int, bitmap: Bitmap?) {
        viewModelScope.launch(Dispatchers.IO) {
            isSuccess.value = false
            var imageUrl: String? = null
            
            if (bitmap != null) {
                try {
                    val requestBody = bitmap.toRequestBody()
                    val imageName = "img_${System.currentTimeMillis()}.jpg"
                    Api.service.uploadImage(imageName = imageName, file = requestBody)
                    imageUrl = Api.getImageUrl(imageName)
                } catch (e: Exception) {
                    Log.e("DetailViewModel", "Upload error", e)
                    // Save offline
                    try {
                        val file = File(context.cacheDir, "img_${System.currentTimeMillis()}.jpg")
                        val out = FileOutputStream(file)
                        bitmap.compress(Bitmap.CompressFormat.JPEG, 80, out)
                        out.flush()
                        out.close()
                        imageUrl = file.absolutePath
                        errorMessage.value = "Anda sedang offline. Gambar disimpan di HP sementara."
                    } catch (io: Exception) {
                        Log.e("DetailViewModel", "Local save error", io)
                    }
                }
            }
            
            val item = ItemBelanja(
                userId = userId,
                nama = nama,
                deskripsi = deskripsi,
                harga = harga,
                gambarUrl = imageUrl
            )
            dao.insert(item)
            isSuccess.value = true 

            try {
                val body = mutableMapOf<String, Any>(
                    "user_id" to item.userId,
                    "nama" to item.nama,
                    "deskripsi" to item.deskripsi,
                    "harga" to item.harga,
                    "sudah_dibeli" to item.sudahDibeli
                )
                if (imageUrl != null) body["gambar_url"] = imageUrl
                
                val response = Api.service.postItem(item = body)
                if (response.isNotEmpty()) {
                    // Update data lokal dengan ID resmi dari server jika diperlukan
                    dao.insertAll(response)
                }
            } catch (e: Exception) {
                Log.e("DetailViewModel", "Sync server error", e)
            }
        }
    }

    fun update(id: Int, userId: String, nama: String, deskripsi: String, harga: Int, sudahDibeli: Boolean, gambarUrl: String?, createdAt: String?, bitmap: Bitmap?) {
        viewModelScope.launch(Dispatchers.IO) {
            isSuccess.value = false
            var finalImageUrl = gambarUrl
            
            if (bitmap != null) {
                try {
                    val requestBody = bitmap.toRequestBody()
                    val imageName = "img_${System.currentTimeMillis()}.jpg"
                    Api.service.uploadImage(imageName = imageName, file = requestBody)
                    finalImageUrl = Api.getImageUrl(imageName)
                } catch (e: Exception) {
                    Log.e("DetailViewModel", "Update photo error", e)
                }
            }
        
            val item = ItemBelanja(
                id = id,
                userId = userId,
                nama = nama,
                deskripsi = deskripsi,
                harga = harga,
                sudahDibeli = sudahDibeli,
                gambarUrl = finalImageUrl,
                createdAt = createdAt
            )
            dao.update(item)
            isSuccess.value = true

            try {
                val body = mapOf(
                    "nama" to item.nama,
                    "deskripsi" to item.deskripsi,
                    "harga" to item.harga,
                    "sudah_dibeli" to item.sudahDibeli,
                    "gambar_url" to finalImageUrl
                )
                Api.service.updateItem(id = "eq.${item.id}", item = body)
            } catch (e: Exception) {
                Log.e("DetailViewModel", "Update server error", e)
            }
        }
    }

    fun delete(id: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.deleteById(id)
            isSuccess.value = true
            try {
                Api.service.deleteItem(id = "eq.$id")
            } catch (e: Exception) {
                Log.e("DetailViewModel", "Delete server error", e)
            }
        }
    }

    private fun Bitmap.toRequestBody(): RequestBody {
        val stream = ByteArrayOutputStream()
        compress(Bitmap.CompressFormat.JPEG, 60, stream)
        val byteArray = stream.toByteArray()
        return byteArray.toRequestBody("image/jpeg".toMediaTypeOrNull(), 0, byteArray.size)
    }
}