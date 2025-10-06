package com.cookiesforthought.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "buildings")
data class BuildingEntity(
    @PrimaryKey val id: Int,
    val name: String,
    val baseCost: Long,
    val cpm: Double,
    val owned: Int
)
