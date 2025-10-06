package com.cookiesforthought.data.local

import com.cookiesforthought.data.entities.BuildingEntity
import com.cookiesforthought.data.entities.TipEntity
import com.cookiesforthought.data.entities.WalletEntity
import com.cookiesforthought.data.entities.AchievementEntity
import com.cookiesforthought.domain.model.TipCategory

object SeedData {

    // --- Catálogo base de edificios ---
    val buildings = listOf(
        BuildingEntity(1, "Cursor",   baseCost = 50,    cpm = 0.2,   owned = 0),
        BuildingEntity(2, "Mina",     baseCost = 750,   cpm = 3.0,   owned = 0),
        BuildingEntity(3, "Fábrica",  baseCost = 1250,  cpm = 6.0,   owned = 0),
        BuildingEntity(4, "Templo",   baseCost = 8760,  cpm = 25.0,  owned = 0),
        BuildingEntity(5, "Granja",   baseCost = 21650, cpm = 60.0,  owned = 0),
        BuildingEntity(6, "Banco",    baseCost = 67890, cpm = 180.0, owned = 0),
    )

    // --- Wallet inicial ---
    val wallet = WalletEntity(currentCookies = 0, totalCookies = 0)

    // --- Tips (10 por categoría). Umbrales alineados a los textos ---
    private val thresholds = longArrayOf(
        0, 0, 1_000, 5_000, 10_000, 50_000, 100_000, 250_000, 500_000, 1_000_000
    )

    private val concTexts = listOf(
        "Respira 4-7-8 por 1 min antes de empezar.",
        "Silencia notificaciones del móvil en el bloque.",
        "Técnica Pomodoro: 25/5 durante 4 ciclos.",
        "Escribe una meta clara para el bloque.",
        "Agrupa tareas similares para menos cambio de contexto.",
        "Modo avión si no necesitas Internet.",
        "Oculta apps o marcadores distractores.",
        "Una sola pestaña del navegador.",
        "Checklist de micro-tareas (máx. 5 al inicio).",
        "Revisión al final, no durante."
    )

    private val timeTexts = listOf(
        "Planifica 3 tareas clave para hoy.",
        "Bloques de calendario para tareas profundas.",
        "Regla de los 2 minutos: hazlo al instante.",
        "Batching de correos 2-3 veces al día.",
        "Matriz de Eisenhower para priorizar.",
        "Programa descansos activos breves.",
        "Revisa mañana hoy: 3′ al cierre del día.",
        "Pon límite de tiempo a cada tarea.",
        "Aplica 80/20: identifica el 20% crítico.",
        "Cierre de día: reflexión de 5 minutos."
    )

    // Lista final para insertar en Room (tips)
    val tips: List<TipEntity> by lazy {
        buildList {
            var id = 1
            thresholds.indices.forEach { i ->
                add(
                    TipEntity(
                        id = id++,
                        category = TipCategory.CONCENTRATION.name,
                        text = concTexts[i],
                        thresholdCookies = thresholds[i]
                    )
                )
            }
            thresholds.indices.forEach { i ->
                add(
                    TipEntity(
                        id = id++,
                        category = TipCategory.TIME.name,
                        text = timeTexts[i],
                        thresholdCookies = thresholds[i]
                    )
                )
            }
        }
    }

    // --- Achievements seed (auto-contenido, sin helpers externos) ---
    val achievements: List<AchievementEntity> by lazy {
        buildList {
            var id = 1

            // Cookies totales (labels fijos para no depender de toAbbrev)
            listOf(
                1_000L to "1K",
                10_000L to "10K",
                100_000L to "100K",
                1_000_000L to "1M"
            ).forEach { (thr, label) ->
                add(
                    AchievementEntity(
                        id = id++,
                        type = "COOKIES",
                        title = "¡$label cookies!",
                        description = "Alcanza $label cookies totales.",
                        threshold = thr,
                        unlocked = false,
                        unlockedAt = null
                    )
                )
            }

            // Sesiones completadas (totales)
            listOf(5L, 10L, 35L).forEach { thr ->
                add(
                    AchievementEntity(
                        id = id++,
                        type = "SESSIONS",
                        title = "Constancia x$thr",
                        description = "Completa $thr sesiones.",
                        threshold = thr,
                        unlocked = false,
                        unlockedAt = null
                    )
                )
            }

            // Duración máxima (minutos)
            listOf(15L, 30L, 120L).forEach { thr ->
                add(
                    AchievementEntity(
                        id = id++,
                        type = "DURATION",
                        title = "Maratón ${thr}m",
                        description = "Completa una sesión de $thr minutos.",
                        threshold = thr,
                        unlocked = false,
                        unlockedAt = null
                    )
                )
            }
        }
    }
}
