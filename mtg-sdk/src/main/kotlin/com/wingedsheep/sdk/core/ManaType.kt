package com.wingedsheep.sdk.core

import kotlinx.serialization.Serializable

/**
 * A type of mana (CR 106.1b): one of the five colours, or colorless. Distinct from [Color], which
 * has no colorless member, for the reads that count colorless mana as a type of its own — Doubling
 * Cube's "double the amount of each type of unspent mana you have".
 */
@Serializable
enum class ManaType(val color: Color?) {
    WHITE(Color.WHITE),
    BLUE(Color.BLUE),
    BLACK(Color.BLACK),
    RED(Color.RED),
    GREEN(Color.GREEN),
    COLORLESS(null);

    val displayName: String get() = color?.displayName ?: "Colorless"

    companion object {
        /** The mana type of [color]. */
        fun of(color: Color): ManaType = entries.first { it.color == color }
    }
}
