package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [LectureEntity::class], version = 1, exportSchema = false)
abstract class LectureDatabase : RoomDatabase() {

    abstract fun lectureDao(): LectureDao

    companion object {
        @Volatile
        private var INSTANCE: LectureDatabase? = null

        fun getInstance(context: Context): LectureDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    LectureDatabase::class.java,
                    "uyghurai_deris_local.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
