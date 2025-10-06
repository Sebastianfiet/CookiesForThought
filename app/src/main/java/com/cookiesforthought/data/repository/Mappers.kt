package com.cookiesforthought.data.repository

import com.cookiesforthought.data.entities.*
import com.cookiesforthought.domain.model.*
import com.cookiesforthought.data.entities.TipEntity
import com.cookiesforthought.domain.model.Tip
import com.cookiesforthought.domain.model.TipCategory

fun BuildingEntity.toDomain() = Building(id, name, baseCost, cpm, owned)

fun TipEntity.toDomain(): Tip =
    Tip(
        id = id,
        category = runCatching { TipCategory.valueOf(category) }
            .getOrElse { TipCategory.CONCENTRATION }, // fallback seguro
        text = text,
        thresholdCookies = thresholdCookies
    )

fun Tip.toEntity(): TipEntity =
    TipEntity(
        id = id,
        category = category.name,    // enum -> String para Room
        text = text,
        thresholdCookies = thresholdCookies
    )
fun SessionEntity.toDomain() = Session(
    id, start, end, FocusMode.valueOf(mode), targetMinutes, completed, cookiesEarned
)
