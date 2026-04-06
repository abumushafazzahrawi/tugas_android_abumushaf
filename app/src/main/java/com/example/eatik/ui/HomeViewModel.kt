package com.example.eatik.ui

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.map
import androidx.lifecycle.switchMap
import androidx.lifecycle.viewModelScope
import com.example.eatik.data.local.entity.EatikEntity
import com.example.eatik.data.remote.EatikRepository
import com.example.eatik.event.Event
import com.example.eatik.menu.Menu
import com.example.eatik.retrofit.ApiConfig
import kotlinx.coroutines.launch

class HomeViewModel(private val eatikRepository: EatikRepository) : ViewModel() {
    private val apiService = ApiConfig.getApiService()

    private val _filterCategory = MutableLiveData("MAKANAN")

    private val _message = MutableLiveData<Event<String>>()
    val message: LiveData<Event<String>> = _message

    private var allMenu: List<EatikEntity> = listOf()

    fun getHeadLineMenu() = eatikRepository.getHeadlineMenu()
    val menuList: LiveData<List<EatikEntity>> = _filterCategory.switchMap { category ->
        eatikRepository.getMenus().map { menuList ->
            menuList.filter { it.kategori == category }
        }
    }

//    fun getMenu() {
//        viewModelScope.launch {
//            try {
//                val response = apiService.getMenu()
//                allMenu = response
//                _menuList.value = allMenu.filter { it.kategori == "MAKANAN" }
//            } catch (e: Exception) {
//                _message.value = Event("Gagal ambil data")
//            }
//        }
//    }

    fun deleteMenu(id: Int) {
        viewModelScope.launch {
            try {
                val response = apiService.deleteMenu(id)

                if (response.isSuccessful) {
                    eatikRepository.deleteMenuLocal(id)
                    _message.value = Event("Data berhasil dihapus")
                } else {
                    _message.value = Event("Gagal menghapus menu")
                }
            } catch (e: Exception) {
                _message.value = Event(e.message ?: "Terjadi kesalahan")

            }
        }
    }

    fun filterMakanan() {
        _filterCategory.value = "MAKANAN"
    }

    fun filterMinuman() {
        _filterCategory.value = "MINUMAN"
    }
}