package com.example.mdfb

import androidx.room.Entity
import androidx.room.PrimaryKey


@Entity
data class Leagues(

    @PrimaryKey val idLeague: String,
    val strLeague: String?,
    val strSport: String?,
    val strLeagueAlternate: String
)

