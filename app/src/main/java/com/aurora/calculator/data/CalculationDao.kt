package com.aurora.calculator.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface CalculationDao {
    @Query("SELECT * FROM calculations ORDER BY timestamp DESC")
    fun observeAll(): Flow<List<CalculationEntity>>

    @Query("SELECT * FROM calculations WHERE favorite = 1 ORDER BY timestamp DESC")
    fun observeFavorites(): Flow<List<CalculationEntity>>

    @Query("SELECT * FROM calculations WHERE expression LIKE '%' || :query || '%' OR result LIKE '%' || :query || '%' ORDER BY timestamp DESC")
    fun search(query: String): Flow<List<CalculationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: CalculationEntity): Long

    @Update
    suspend fun update(item: CalculationEntity)

    @Delete
    suspend fun delete(item: CalculationEntity)

    @Query("DELETE FROM calculations")
    suspend fun clear()
}
