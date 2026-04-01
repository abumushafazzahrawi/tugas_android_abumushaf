package com.example.eatik

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.eatik.event.Event
import com.example.eatik.menu.Menu
import com.example.eatik.retrofit.ApiConfig
import kotlinx.coroutines.launch

class HomeViewModel : ViewModel() {

    private val apiService = ApiConfig.getApiService()

    private val _menuList = MutableLiveData<List<Menu>>()
    val menuList: LiveData<List<Menu>> = _menuList

    private val _message = MutableLiveData<Event<String>>()
    val message: LiveData<Event<String>> = _message

    private var allMenu: List<Menu> = listOf()

    fun getMenu() {
        viewModelScope.launch {
            try {
                val response = apiService.getMenu()
                allMenu = response
                _menuList.value = allMenu.filter { it.kategori == "MAKANAN" }
            } catch (e: Exception) {
                _message.value = Event("Gagal ambil data")
            }
        }
    }

    fun deleteMenu(id: Int) {
        viewModelScope.launch {
            try {
                val response = apiService.deleteMenu(id)

                if (response.isSuccessful) {
                    allMenu = allMenu.filter { it.id != id }
                    _menuList.value = allMenu
                    _message.value = Event("Menu berhasil dihapus")
                } else {
                    _message.value = Event("Gagal menghapus menu")
                }
            } catch (e: Exception) {
                _message.value = Event(e.message ?: "Terjadi kesalahan")

            }
        }
    }

    fun filterMakanan() {
        _menuList.value = allMenu.filter { it.kategori == "MAKANAN" }
    }

    fun filterMinuman() {
        _menuList.value = allMenu.filter { it.kategori == "MINUMAN" }
    }
}