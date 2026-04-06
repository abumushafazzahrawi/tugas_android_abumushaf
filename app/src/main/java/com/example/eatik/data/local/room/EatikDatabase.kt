package com.example.eatik.data.local.room

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.eatik.data.local.entity.EatikEntity


@Database (entities = [EatikEntity::class], version = 2, exportSchema = false)
abstract class EatikDatabase : RoomDatabase() {
    abstract fun eatikDao(): EatikDao

    companion object {
        @Volatile
        private var instance: EatikDatabase? = null

        fun getInstance(context: Context): EatikDatabase =
            instance?: synchronized(this) {
                instance?: Room.databaseBuilder(
                context.applicationContext,
                EatikDatabase::class.java, "Eatik.db"
                )
                    .fallbackToDestructiveMigration()
                    .build()
            }
    }
}