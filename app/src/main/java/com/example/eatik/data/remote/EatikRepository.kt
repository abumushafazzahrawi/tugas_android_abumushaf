package com.example.eatik.data.remote

import androidx.lifecycle.LiveData
import androidx.lifecycle.liveData
import androidx.lifecycle.map
import com.example.eatik.data.local.entity.EatikEntity
import com.example.eatik.data.local.room.EatikDao
import com.example.eatik.retrofit.ApiService

class EatikRepository(
    private val apiService: ApiService,
    private val eatikDao: EatikDao
) {


    fun getHeadlineMenu(): LiveData<Result<List<EatikEntity>>> = liveData {
        emit(Result.Loading)
        try {
            val response = apiService.getMenu()

            val eatikList = response.map {
                EatikEntity(
                    id = it.id,
                    nama = it.nama,
                    harga = it.harga.toInt(), // Sesuaikan tipe data
                    deskripsi = it.deskripsi,
                    kategori = it.kategori,
                    status = it.status,
                    foto = it.foto
                )
            }

            eatikDao.deleteAllMenu()
            eatikDao.insertMenu(eatikList)
        } catch (e: Exception) {

            emit(Result.Error(e.message.toString()))
        }

        val localData: LiveData<Result<List<EatikEntity>>> =
            eatikDao.getAllMenu().map { Result.Success(it) }
        emitSource(localData)
    }

    fun getMenus(): LiveData<List<EatikEntity>> {
        return eatikDao.getAllMenu()
    }

    suspend fun deleteMenuLocal(id: Int) {
        eatikDao.deleteMenuById(id)
    }

    companion object {
        @Volatile
        private var instance: EatikRepository? = null

        fun getInstance(
            apiService: ApiService,
            eatikDao: EatikDao,
        ): EatikRepository =
            instance ?: synchronized(this) {
                instance ?: EatikRepository(apiService, eatikDao)
                    .also { instance = it }
            }
    }
}