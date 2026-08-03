package com.example.mdfb

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class Club(
    @PrimaryKey val idTeam: String,
    val name: String,
    val shortName: String?,
    val alternateNames: String?,
    val formedYear: String?,
    val league: String?,
    val stadium: String?,
    val stadiumLocation: String?,
    val stadiumCapacity: String?,
    val website: String?,
    val teamJersey: String?,
    val teamLogo: String?
)
