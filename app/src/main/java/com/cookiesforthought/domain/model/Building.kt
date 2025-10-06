package com.cookiesforthought.domain.model
data class Building(
    val id: Int,
    val name: String,
    val baseCost: Long,
    val cpm: Double,
    val owned: Int
)
