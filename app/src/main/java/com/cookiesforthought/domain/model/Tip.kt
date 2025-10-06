package com.cookiesforthought.domain.model
data class Tip(
    val id: Int,
    val category: TipCategory,
    val text: String,
    val thresholdCookies: Long
)
