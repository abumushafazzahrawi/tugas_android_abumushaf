package com.example.eatik.data.local.room

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.eatik.data.local.entity.EatikEntity

@Dao
interface EatikDao {
    @Query("SELECT * FROM eatik")
    fun getAllMenu(): LiveData<List<EatikEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertMenu(menu: List<EatikEntity>)

    @Query("DELETE FROM eatik WHERE id = :id")
    suspend fun deleteMenuById(id: Int)

    @Query("DELETE FROM eatik")
    suspend fun deleteAllMenu()

}