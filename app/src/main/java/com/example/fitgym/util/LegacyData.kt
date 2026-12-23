package com.example.fitgym.util

import com.example.fitgym.data.WorkoutSession

/**
 * Parsers for the pre-v3 SharedPreferences format, kept pure so the
 * migration is unit-testable:
 * - sessions: one per line, `id|finishedAtMillis|planName|doneSets|totalSets|volume`
 * - favorites: comma-separated exercise ids
 * Malformed entries are skipped, never fatal.
 */
fun parseLegacySessions(raw: String?): List<WorkoutSession> =
    raw?.split("\n")
        ?.mapNotNull { line ->
            val parts = line.split("|")
            if (parts.size < 6) return@mapNotNull null
            val id = parts[0].trim().toLongOrNull() ?: return@mapNotNull null
            val finishedAt = parts[1].trim().toLongOrNull() ?: return@mapNotNull null
            if (id <= 0L || finishedAt <= 0L) return@mapNotNull null
            // The plan name is everything between the timestamp and the last
            // three fields, so a name containing '|' survives instead of
            // dropping the whole session.
            val done = parts[parts.size - 3].trim().toIntOrNull() ?: return@mapNotNull null
            val total = parts[parts.size - 2].trim().toIntOrNull() ?: return@mapNotNull null
            val volume = parts[parts.size - 1].trim().toFloatOrNull() ?: return@mapNotNull null
            val safeDone = done.coerceAtLeast(0)
            WorkoutSession(
                id = id,
                finishedAtMillis = finishedAt,
                planName = parts.subList(2, parts.size - 3).joinToString("|"),
                doneSets = safeDone,
                totalSets = total.coerceAtLeast(safeDone),
                // "NaN"/"Infinity" parse as floats; storing them would poison
                // statistics and make the v3 JSON encoder throw on save.
                totalVolume = volume.takeIf { it.isFinite() && it > 0f } ?: 0f
                // exercisesCount / exerciseBests unknown for legacy sessions.
            )
        }
        ?: emptyList()

fun parseLegacyFavorites(raw: String?): Set<Int> =
    raw?.split(",")
        ?.mapNotNull { it.trim().toIntOrNull() }
        ?.filter { it > 0 }
        ?.toSet()
        ?: emptySet()

/** Encodes sessions back to the legacy pipe format (downgrade mirror). */
fun encodeLegacySessions(sessions: List<WorkoutSession>): String =
    sessions.joinToString("\n") { session ->
        listOf(
            session.id.toString(),
            session.finishedAtMillis.toString(),
            session.planName.replace("|", " ").replace("\n", " "),
            session.doneSets.coerceAtLeast(0).toString(),
            session.totalSets.coerceAtLeast(session.doneSets.coerceAtLeast(0)).toString(),
            (session.totalVolume.takeIf { it.isFinite() && it > 0f } ?: 0f).toString()
        ).joinToString("|")
    }
