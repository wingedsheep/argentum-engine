package com.wingedsheep.engine.mechanics.mana

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.ManaCost
import kotlinx.serialization.Serializable

/**
 * The mana actually spent on a payment, by type: the five colors and colorless. Recorded for an
 * activated ability's cost together with the exact producing-source snapshots, so the resolving
 * ability can ask what was spent on it — Illusionary
 * Mask's "a creature card whose mana cost could be paid by some amount of, or all of, the mana you
 * spent on {X}" ([com.wingedsheep.sdk.scripting.predicates.CardPredicate.ManaCostPayableWithManaSpent]).
 */
@Serializable
data class SpentMana(
    val white: Int = 0,
    val blue: Int = 0,
    val black: Int = 0,
    val red: Int = 0,
    val green: Int = 0,
    val colorless: Int = 0,
    val provenance: SpentManaProvenance = SpentManaProvenance(),
) {
    val total: Int get() = white + blue + black + red + green + colorless

    /** How many of the five colors were spent (0–5); colorless is not a color. */
    val distinctColors: Int get() = listOf(white, blue, black, red, green).count { it > 0 }

    fun of(color: Color): Int = when (color) {
        Color.WHITE -> white
        Color.BLUE -> blue
        Color.BLACK -> black
        Color.RED -> red
        Color.GREEN -> green
    }

    /** The types spent; null is colorless. */
    fun types(): List<Color?> = listOf(
        Color.WHITE to white, Color.BLUE to blue, Color.BLACK to black, Color.RED to red, Color.GREEN to green, null to colorless,
    ).filter { it.second > 0 }.map { it.first }

    operator fun plus(other: SpentMana) = SpentMana(
        white + other.white, blue + other.blue, black + other.black,
        red + other.red, green + other.green, colorless + other.colorless, provenance + other.provenance,
    )

    fun plus(color: Color?, amount: Int): SpentMana = when (color) {
        Color.WHITE -> copy(white = white + amount)
        Color.BLUE -> copy(blue = blue + amount)
        Color.BLACK -> copy(black = black + amount)
        Color.RED -> copy(red = red + amount)
        Color.GREEN -> copy(green = green + amount)
        null -> copy(colorless = colorless + amount)
    }

    fun nonNegative() = SpentMana(
        white.coerceAtLeast(0), blue.coerceAtLeast(0), black.coerceAtLeast(0),
        red.coerceAtLeast(0), green.coerceAtLeast(0), colorless.coerceAtLeast(0), provenance,
    )

    /**
     * Whether some amount of, or all of, this mana could pay [cost]: an exact allocation over these
     * units, so hybrid pips take whichever half is left, generic takes anything, {C} only colorless
     * and {X} counts as 0. A {S} pip finds no snow mana here and can't be paid.
     */
    fun couldPay(cost: ManaCost): Boolean =
        ManaPool(white, blue, black, red, green, colorless).allocateFloating(cost, null) != null

    companion object {
        /** What was spent between two pool states, counting restricted entries by their color. */
        fun between(before: ManaPool, after: ManaPool): SpentMana {
            var spent = SpentMana(
                white = (before.white - after.white).coerceAtLeast(0),
                blue = (before.blue - after.blue).coerceAtLeast(0),
                black = (before.black - after.black).coerceAtLeast(0),
                red = (before.red - after.red).coerceAtLeast(0),
                green = (before.green - after.green).coerceAtLeast(0),
                colorless = (before.colorless - after.colorless).coerceAtLeast(0),
            )
            val remaining = after.restrictedMana.toMutableList()
            for (entry in before.restrictedMana) {
                if (!remaining.remove(entry)) spent = spent.plus(entry.color, 1)
            }
            val remainingUnits = after.manaUnits.toMutableList()
            val consumed = before.manaUnits.filter { !remainingUnits.remove(it) }
            return spent.copy(provenance = SpentManaProvenance.ofUnits(consumed.map { it.source }) +
                SpentManaProvenance.ofConsumedRestricted(before.restrictedMana, after.restrictedMana))
        }
    }
}
