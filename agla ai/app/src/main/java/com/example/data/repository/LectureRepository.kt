package com.example.data.repository

import com.example.data.local.LectureDao
import com.example.data.local.LectureEntity
import com.example.domain.LectureRecord
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.File

class LectureRepository(private val lectureDao: LectureDao) {

    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val stringListAdapter = moshi.adapter<List<String>>(
        Types.newParameterizedType(List::class.java, String::class.java)
    )

    val allLectures: Flow<List<LectureRecord>> = lectureDao.observeAllLectures()
        .map { list -> list.map { it.toRecord() } }

    fun searchLectures(query: String): Flow<List<LectureRecord>> {
        val trimmed = query.trim()
        return if (trimmed.isEmpty()) {
            allLectures
        } else {
            lectureDao.searchLectures(trimmed).map { list -> list.map { it.toRecord() } }
        }
    }

    suspend fun getSnapshot(): List<LectureRecord> = withContext(Dispatchers.IO) {
        lectureDao.getAllSnapshot().map { it.toRecord() }
    }

    suspend fun getById(id: Long): LectureRecord? = withContext(Dispatchers.IO) {
        lectureDao.getById(id)?.toRecord()
    }

    suspend fun insert(record: LectureRecord): Long = withContext(Dispatchers.IO) {
        lectureDao.insert(record.toEntity())
    }

    suspend fun update(record: LectureRecord) = withContext(Dispatchers.IO) {
        lectureDao.update(record.toEntity())
    }

    suspend fun importLectures(records: List<LectureRecord>) = withContext(Dispatchers.IO) {
        val entities = records.map { it.copy(id = 0L).toEntity() }
        lectureDao.insertAll(entities)
    }

    suspend fun deleteLecture(record: LectureRecord) = withContext(Dispatchers.IO) {
        lectureDao.deleteById(record.id)
        record.audioFilePath?.let { path ->
            runCatching {
                val file = File(path)
                if (file.exists()) file.delete()
            }
        }
    }

    suspend fun wipeAllLectures(recordingsDir: File) = withContext(Dispatchers.IO) {
        lectureDao.deleteAll()
        runCatching {
            if (recordingsDir.exists()) {
                recordingsDir.listFiles()?.forEach { it.delete() }
            }
        }
    }

    private fun LectureEntity.toRecord(): LectureRecord {
        val parsedPoints = runCatching { stringListAdapter.fromJson(keyPointsJson) }.getOrNull().orEmpty()
        val parsedKeywords = runCatching { stringListAdapter.fromJson(keywordsJson) }.getOrNull().orEmpty()
        return LectureRecord(
            id = id,
            title = title,
            topic = topic,
            createdAtMillis = createdAtMillis,
            durationSeconds = durationSeconds,
            audioFilePath = audioFilePath,
            transcript = transcript,
            summary = summary,
            keyPoints = parsedPoints,
            keywords = parsedKeywords,
            engineUsed = engineUsed
        )
    }

    private fun LectureRecord.toEntity(): LectureEntity {
        return LectureEntity(
            id = id,
            title = title,
            topic = topic,
            createdAtMillis = createdAtMillis,
            durationSeconds = durationSeconds,
            audioFilePath = audioFilePath,
            transcript = transcript,
            summary = summary,
            keyPointsJson = stringListAdapter.toJson(keyPoints),
            keywordsJson = stringListAdapter.toJson(keywords),
            engineUsed = engineUsed
        )
    }
}
