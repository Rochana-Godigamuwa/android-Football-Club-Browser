package com.example.mdfb

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query


@Dao
interface ClubDao {


    @Query("DELETE FROM Club")
    suspend fun deleteAllClubs()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(clubs: List<Club>)

    @Query("SELECT * FROM Club WHERE LOWER(Name) LIKE LOWER(:searchQuery) OR LOWER(League) LIKE LOWER(:searchQuery)")
    suspend fun searchClubs(searchQuery: String): List<Club>

}

