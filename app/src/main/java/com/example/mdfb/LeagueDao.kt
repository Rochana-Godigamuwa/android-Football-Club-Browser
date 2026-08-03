package com.example.mdfb

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy


@Dao
interface LeagueDao {

//    @Query("SELECT * FROM leagues")
//    suspend fun getAllLeagues(): List<Leagues>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(leagues: List<Leagues>)


}