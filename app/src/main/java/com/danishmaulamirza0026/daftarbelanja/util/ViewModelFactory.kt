package com.danishmaulamirza0026.daftarbelanja.util

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.danishmaulamirza0026.daftarbelanja.database.ItemBelanjaDb
import com.danishmaulamirza0026.daftarbelanja.screen.DetailViewModel
import com.danishmaulamirza0026.daftarbelanja.screen.MainViewModel

class ViewModelFactory(private val context: Context) : ViewModelProvider.Factory  {
    @Suppress("unchecked_cast")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        val dao = ItemBelanjaDb.getInstance(context).dao
        return when {
            modelClass.isAssignableFrom(MainViewModel::class.java) ->
                MainViewModel(dao) as T
            modelClass.isAssignableFrom(DetailViewModel::class.java) ->
                DetailViewModel(dao, context.applicationContext as android.app.Application) as T
            else -> throw IllegalArgumentException("Unknown ViewModel class")

        }
    }
}