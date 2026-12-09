package me.bilolib.bobcase

import kotlin.random.Random

/** One reward is selected relative to the sum of positive weights. */
object ChanceMath {
    fun normalize(value: Double): Double = when {
        !value.isFinite() || value <= 0.0 -> 0.0
        else -> value.coerceAtMost(1.0)
    }
    fun parsePercent(text: String): Double? = text.trim().replace(',', '.').toDoubleOrNull()
        ?.takeIf { it.isFinite() && it in 0.0..100.0 }?.div(100.0)

    fun select(weights: List<Double>, random: Random = Random.Default): Int? {
        val normalized = weights.map(::normalize)
        val total = normalized.sum()
        if (total <= 0.0) return null
        var remaining = random.nextDouble(total)
        for ((index, weight) in normalized.withIndex()) {
            if (weight <= 0.0) continue
            if (remaining < weight) return index
            remaining -= weight
        }
        return normalized.indexOfLast { it > 0.0 }.takeIf { it >= 0 }
    }
    fun roll(probability: Double, random: Random = Random.Default): Boolean =
        random.nextDouble() < normalize(probability)
}
