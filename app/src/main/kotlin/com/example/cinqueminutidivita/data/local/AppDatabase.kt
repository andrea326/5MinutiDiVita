package com.example.cinqueminutidivita.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [ReadingEntity::class, EntryEntity::class], version = 1, exportSchema = true)
abstract class AppDatabase : RoomDatabase() {
  abstract fun readingDao(): ReadingDao
}
