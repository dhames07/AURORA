package com.aurora.calculator.data

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [CalculationEntity::class], version = 1, exportSchema = true)
abstract class AuroraDatabase : RoomDatabase() {
    abstract fun calculationDao(): CalculationDao
}
