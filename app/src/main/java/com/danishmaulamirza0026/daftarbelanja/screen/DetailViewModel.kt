package com.danishmaulamirza0026.daftarbelanja.screen

import android.app.Application
import android.graphics.Bitmap
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.danishmaulamirza0026.daftarbelanja.database.ItemBelanjaDao
import com.danishmaulamirza0026.daftarbelanja.model.ItemBelanja
import com.danishmaulamirza0026.daftarbelanja.network.Api
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream

import android.annotation.SuppressLint

@SuppressLint("StaticFieldLeak")
class DetailViewModel (private val dao: ItemBelanjaDao, application: Application) : AndroidViewModel(application) {

    var errorMessage = MutableStateFlow<String?>(null)
        private set

    var isSuccess = MutableStateFlow(false)
        private set

    fun clearMessage() {
        errorMessage.value = null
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
                    val file = File(getApplication<Application>().cacheDir, "img_${System.currentTimeMillis()}.jpg")
                    val out = FileOutputStream(file)
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 80, out)
                    out.flush()
                    out.close()
                    imageUrl = file.absolutePath
                } catch (io: Exception) {
                    Log.e("DetailViewModel", "Local save error", io)
                }
            }

            val item = ItemBelanja(
                userId = userId,
                nama = nama,
                deskripsi = deskripsi,
                harga = harga,
                gambarUrl = imageUrl,
                isSynced = false
            )
            val localId = dao.insert(item).toInt()
            
            isSuccess.value = true 

            if (bitmap != null) {
                try {
                    val requestBody = bitmap.toRequestBody()
                    val imageName = "img_${System.currentTimeMillis()}.jpg"
                    Api.service.uploadImage(imageName = imageName, file = requestBody)
                    imageUrl = Api.getImageUrl(imageName)
                } catch (e: Exception) {
                    Log.e("DetailViewModel", "Upload error", e)
                    errorMessage.value = "Anda sedang offline. Data dan gambar disimpan di HP sementara."
                }
            }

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
                    dao.deleteById(localId)
                    dao.insertAll(response)
                }
            } catch (e: Exception) {
                Log.e("DetailViewModel", "Sync servr error", e)
            }
        }
    }

    fun update(id: Int, userId: String, nama: String, deskripsi: String, harga: Int, sudahDibeli: Boolean, gambarUrl: String?, createdAt: String?, bitmap: Bitmap?) {
        viewModelScope.launch(Dispatchers.IO) {
            var finalImageUrl = gambarUrl
            
            if (bitmap != null) {
                try {
                    val file = File(getApplication<Application>().cacheDir, "img_${System.currentTimeMillis()}.jpg")
                    val out = FileOutputStream(file)
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 80, out)
                    out.flush()
                    out.close()
                    finalImageUrl = file.absolutePath
                } catch (io: Exception) {
                    Log.e("DetailViewModel", "Local save error", io)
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
                createdAt = createdAt,
                isSynced = false
            )
            dao.update(item)
            
            isSuccess.value = true

            if (bitmap != null) {
                try {
                    val requestBody = bitmap.toRequestBody()
                    val imageName = "image_${System.currentTimeMillis()}.jpg"
                    Api.service.uploadImage(imageName = imageName, file = requestBody)
                    finalImageUrl = Api.getImageUrl(imageName)
                } catch (e: Exception) {
                    Log.e("DetailViewModel", "Upload error", e)
                    errorMessage.value = "Anda sedang offline. Gambar disimpan di HP sementara."
                }
            }

            try {
                val body = mutableMapOf<String, Any>(
                    "user_id" to item.userId,
                    "nama" to item.nama,
                    "deskripsi" to item.deskripsi,
                    "harga" to item.harga,
                    "sudah_dibeli" to item.sudahDibeli
                )
                if (finalImageUrl != null) body["gambar_url"] = finalImageUrl
                if (createdAt != null) body["created_at"] = createdAt

                Api.service.updateItem(id = "eq.$id", item = body)
                dao.update(item.copy(isSynced = true))
            } catch (e: Exception) {
                Log.e("DetailViewModel", "Sync servr error", e)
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