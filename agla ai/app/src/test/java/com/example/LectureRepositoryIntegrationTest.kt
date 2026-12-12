package com.example

import com.example.data.local.LectureDao
import com.example.data.local.LectureEntity
import com.example.data.repository.LectureRepository
import com.example.domain.LectureRecord
import com.example.domain.MarkdownExporter
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.nio.file.Files

/**
 * Integration tests exercising LectureRepository + Moshi JSON serialization +
 * local audio file cleanup + JSON backup export/import roundtrip (100% offline).
 */
class LectureRepositoryIntegrationTest {

    private class InMemoryLectureDao : LectureDao {
        private val items = MutableStateFlow<List<LectureEntity>>(emptyList())
        private var nextId = 1L

        override fun observeAllLectures(): Flow<List<LectureEntity>> =
            items.map { list -> list.sortedByDescending { it.createdAtMillis } }

        override fun searchLectures(query: String): Flow<List<LectureEntity>> =
            items.map { list ->
                val q = query.lowercase()
                list.filter {
                    it.title.lowercase().contains(q) ||
                        it.topic.lowercase().contains(q) ||
                        it.summary.lowercase().contains(q) ||
                        it.transcript.lowercase().contains(q) ||
                        it.keywordsJson.lowercase().contains(q)
                }.sortedByDescending { it.createdAtMillis }
            }

        override suspend fun getById(id: Long): LectureEntity? = items.value.firstOrNull { it.id == id }

        override suspend fun getAllSnapshot(): List<LectureEntity> =
            items.value.sortedByDescending { it.createdAtMillis }

        override suspend fun insert(lecture: LectureEntity): Long {
            val assignedId = if (lecture.id == 0L) nextId++ else lecture.id
            val entity = lecture.copy(id = assignedId)
            items.value = items.value.filterNot { it.id == assignedId } + entity
            return assignedId
        }

        override suspend fun insertAll(lectures: List<LectureEntity>) {
            lectures.forEach { insert(it) }
        }

        override suspend fun update(lecture: LectureEntity) {
            items.value = items.value.map { if (it.id == lecture.id) lecture else it }
        }

        override suspend fun deleteById(id: Long) {
            items.value = items.value.filterNot { it.id == id }
        }

        override suspend fun deleteAll() {
            items.value = emptyList()
        }
    }

    @Test
    fun `TC-INT-01 full CRUD search audio cleanup JSON backup import and clean wipe`() = runTest {
        val repo = LectureRepository(InMemoryLectureDao())
        val tempDir = Files.createTempDirectory("uyghurai_repo_test").toFile()
        try {
            val fakeAudio = File(tempDir, "deris_01.m4a").apply { writeBytes(byteArrayOf(1, 2, 3, 4)) }
            assertTrue(fakeAudio.exists())

            val id1 = repo.insert(
                LectureRecord(
                    title = "تارىخ دەرىسى",
                    topic = "تارىخ",
                    createdAtMillis = 1764840000000L,
                    durationSeconds = 180L,
                    audioFilePath = fakeAudio.absolutePath,
                    transcript = "قەشقەر تارىخىي شەھەر.",
                    summary = "قەشقەرنىڭ تارىخىي ئورنى.",
                    keyPoints = listOf("قەشقەر قەدىمىي مەدەنىيەت مەركىزى."),
                    keywords = listOf("قەشقەر", "تارىخ")
                )
            )
            assertTrue(id1 > 0L)

            val all = repo.allLectures.first()
            assertEquals(1, all.size)
            assertEquals(listOf("قەشقەر", "تارىخ"), all.first().keywords)

            // Search query verification
            val found = repo.searchLectures("قەشقەر").first()
            assertEquals(1, found.size)
            assertEquals("تارىخ دەرىسى", found.first().title)

            val miss = repo.searchLectures("تېپىلمايدىغان_سۆز").first()
            assertTrue(miss.isEmpty())

            // Update verification
            val updated = all.first().copy(summary = "يېڭىلانغان خۇلاسە.")
            repo.update(updated)
            assertEquals("يېڭىلانغان خۇلاسە.", repo.getById(id1)?.summary)

            // Export JSON -> Wipe (including local audio file) -> Import JSON -> Verify restored
            val backupJson = MarkdownExporter.exportBackupJson(repo.getSnapshot())
            repo.wipeAllLectures(tempDir)
            assertTrue(repo.allLectures.first().isEmpty())
            assertFalse("Audio file must be cleaned on wipe", fakeAudio.exists())

            val parsed = MarkdownExporter.importBackupJson(backupJson).getOrThrow()
            repo.importLectures(parsed)
            val restored = repo.allLectures.first()
            assertEquals(1, restored.size)
            assertEquals("يېڭىلانغان خۇلاسە.", restored.first().summary)
        } finally {
            tempDir.deleteRecursively()
        }
    }
}
