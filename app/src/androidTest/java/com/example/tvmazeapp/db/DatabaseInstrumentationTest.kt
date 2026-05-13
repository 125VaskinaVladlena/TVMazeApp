package com.example.tvmazeapp.db

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.tvmazeapp.data.local.AppDatabase
import com.example.tvmazeapp.data.local.entity.SearchHistoryEntity
import com.example.tvmazeapp.data.local.entity.ShowEntity
import com.example.tvmazeapp.domain.model.HistoryStatus
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DatabaseInstrumentationTest {

    private lateinit var db: AppDatabase

    @Before
    fun create() {
        db = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            AppDatabase::class.java
        ).allowMainThreadQueries().build()
    }

    @After
    fun close() {
        db.close()
    }

    @Test
    fun showDao_inserts_and_reads() = runTest {
        val show = ShowEntity(
            id = 1, name = "Sherlock", language = "en",
            genresCsv = "Drama", status = "Ended", premiered = "2010-07-25",
            rating = 8.9, summary = null, imageMedium = null, imageOriginal = null,
            officialSite = null, queryKey = "sherlock", cachedAt = 1L
        )
        db.showDao().insertAll(listOf(show))
        val items = db.showDao().getByQuery("sherlock")
        assertThat(items).hasSize(1)
        assertThat(items.first().id).isEqualTo(1)
    }

    @Test
    fun historyDao_status_update_changes_row() = runTest {
        val id = db.searchHistoryDao().insert(
            SearchHistoryEntity(
                queryParams = "{\"query\":\"foo\"}",
                timestamp = 1L,
                status = HistoryStatus.PENDING
            )
        )
        db.searchHistoryDao().updateStatus(id, HistoryStatus.SUCCESS, 42, null)
        val updated = db.searchHistoryDao().observeAll().first().single()
        assertThat(updated.status).isEqualTo(HistoryStatus.SUCCESS)
        assertThat(updated.resultId).isEqualTo(42)
    }
}
