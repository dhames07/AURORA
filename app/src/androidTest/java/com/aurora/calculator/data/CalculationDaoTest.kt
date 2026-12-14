package com.aurora.calculator.data

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CalculationDaoTest {
    private lateinit var database: AuroraDatabase
    private lateinit var dao: CalculationDao

    @Before fun createDb() {
        database = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext<Context>(), AuroraDatabase::class.java).allowMainThreadQueries().build()
        dao = database.calculationDao()
    }

    @After fun closeDb() = database.close()

    @Test fun insertAndFavoriteCalculation() = runBlocking {
        val id = dao.insert(CalculationEntity(expression = "2+2", result = "4"))
        dao.update(CalculationEntity(id = id, expression = "2+2", result = "4", favorite = true))
        val favorites = dao.observeFavorites().first()
        assertEquals(1, favorites.size)
        assertEquals("4", favorites.first().result)
    }
}
