package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface LectureDao {

    @Query("SELECT * FROM lectures ORDER BY createdAtMillis DESC")
    fun observeAllLectures(): Flow<List<LectureEntity>>

    @Query(
        """
        SELECT * FROM lectures
        WHERE title LIKE '%' || :query || '%'
           OR topic LIKE '%' || :query || '%'
           OR summary LIKE '%' || :query || '%'
           OR transcript LIKE '%' || :query || '%'
           OR keywordsJson LIKE '%' || :query || '%'
        ORDER BY createdAtMillis DESC
        """
    )
    fun searchLectures(query: String): Flow<List<LectureEntity>>

    @Query("SELECT * FROM lectures WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): LectureEntity?

    @Query("SELECT * FROM lectures ORDER BY createdAtMillis DESC")
    suspend fun getAllSnapshot(): List<LectureEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(lecture: LectureEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(lectures: List<LectureEntity>)

    @Update
    suspend fun update(lecture: LectureEntity)

    @Query("DELETE FROM lectures WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM lectures")
    suspend fun deleteAll()
}
