package com.example.mdfb

import androidx.room.Database
import androidx.room.RoomDatabase


@Database(entities = [Leagues::class, Club::class], version = 2)
abstract class AppDatabase : RoomDatabase() {
    abstract fun leagueDao(): LeagueDao
    abstract fun clubDao(): ClubDao
}
