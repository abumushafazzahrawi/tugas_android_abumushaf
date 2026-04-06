package com.example.eatik.di

import android.content.Context
import com.example.eatik.data.local.room.EatikDatabase
import com.example.eatik.data.remote.EatikRepository
import com.example.eatik.retrofit.ApiConfig

object Injection {
    fun provideRepository(context: Context): EatikRepository {
        val apiService = ApiConfig.getApiService()
        val database = EatikDatabase.getInstance(context)
        val dao = database.eatikDao()

        return EatikRepository.getInstance(apiService, dao)

    }
}