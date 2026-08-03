package com.example.mdfb

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class TeamJersey(
    @PrimaryKey val teamName: String,
    val league: String,
    val jerseyUrl: String
)
