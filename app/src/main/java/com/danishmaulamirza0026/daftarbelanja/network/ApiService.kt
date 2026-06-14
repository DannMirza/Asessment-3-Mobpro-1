package com.danishmaulamirza0026.daftarbelanja.network

import com.danishmaulamirza0026.daftarbelanja.model.ItemBelanja
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.RequestBody
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.PATCH
import retrofit2.http.Path
import retrofit2.http.Query

private const val BASE_URL = "https://wzwsaqiugsqbywyrblod.supabase.co/"
private const val ANON_KEY = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6Ind6d3NhcWl1Z3NxYnl3eXJibG9kIiwicm9sZSI6ImFub24iLCJpYXQiOjE3ODEzMTQyNzEsImV4cCI6MjA5Njg5MDI3MX0.2hXZI_xmQfxK-6e3DsKbm8XdWVOE8mocgme2WujWU_o"

interface ApiService {
    @GET("rest/v1/belanja")
    suspend fun getItems(
        @Header("apikey") apiKey: String = ANON_KEY,
        @Header("Authorization") auth: String = "Bearer $ANON_KEY",
        @Query("user_id") userId: String? = null,
        @Query("select") select: String = "*"
    ): List<ItemBelanja>

    @POST("rest/v1/belanja")
    suspend fun postItem(
        @Header("apikey") apiKey: String = ANON_KEY,
        @Header("Authorization") auth: String = "Bearer $ANON_KEY",
        @Header("Prefer") prefer: String = "return=representation",
        @Body item: Map<String, @JvmSuppressWildcards Any?>
    ): List<ItemBelanja>

    @PATCH("rest/v1/belanja")
    suspend fun updateItem(
        @Header("apikey") apiKey: String = ANON_KEY,
        @Header("Authorization") auth: String = "Bearer $ANON_KEY",
        @Query("id") id: String,
        @Body item: Map<String, @JvmSuppressWildcards Any?>
    )

    @DELETE("rest/v1/belanja")
    suspend fun deleteItem(
        @Header("apikey") apiKey: String = ANON_KEY,
        @Header("Authorization") auth: String = "Bearer $ANON_KEY",
        @Query("id") id: String
    )

    @POST("storage/v1/object/image/{imageName}")
    suspend fun uploadImage(
        @Header("apikey") apiKey: String = ANON_KEY,
        @Header("Authorization") auth: String = "Bearer $ANON_KEY",
        @Header("Content-Type") contentType: String = "image/jpeg",
        @Path("imageName") imageName: String,
        @Body file: RequestBody
    )
}

object Api {
    private val moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()
    
    val service: ApiService by lazy {
        val retrofit = Retrofit.Builder()
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .baseUrl(BASE_URL)
            .build()
        retrofit.create(ApiService::class.java)
    }

    fun getImageUrl(imageName: String): String {
        return "${BASE_URL}storage/v1/object/public/image/$imageName"
    }
}
