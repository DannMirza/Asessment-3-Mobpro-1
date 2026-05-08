package com.danishmaulamirza0026.daftarbelanja.screen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.danishmaulamirza0026.daftarbelanja.database.ItemBelanjaDao
import com.danishmaulamirza0026.daftarbelanja.model.ItemBelanja
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel(private val dao: ItemBelanjaDao) : ViewModel() {

    val data: StateFlow<List<ItemBelanja>> = dao.getAllItem().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(),
        initialValue = emptyList()
    )

    fun toggleBeli(item: ItemBelanja) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.update(item.copy(sudahDibeli = !item.sudahDibeli))
        }
    }
}