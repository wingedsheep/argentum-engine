package com.wingedsheep.sdk.core

import com.wingedsheep.sdk.serialization.TypeLineStringSerializer
import kotlinx.serialization.Serializable

@Serializable(with = TypeLineStringSerializer::class)
data class TypeLine(
    val supertypes: Set<Supertype> = emptySet(),
    val cardTypes: Set<CardType>,
    val subtypes: Set<Subtype> = emptySet()
) {
    val isCreature: Boolean get() = CardType.CREATURE in cardTypes
    val isLand: Boolean get() = CardType.LAND in cardTypes
    val isSorcery: Boolean get() = CardType.SORCERY in cardTypes
    val isInstant: Boolean get() = CardType.INSTANT in cardTypes
    val isEnchantment: Boolean get() = CardType.ENCHANTMENT in cardTypes
    val isArtifact: Boolean get() = CardType.ARTIFACT in cardTypes
    val isBattle: Boolean get() = CardType.BATTLE in cardTypes
    val isKindred: Boolean get() = CardType.KINDRED in cardTypes
    val isPermanent: Boolean get() = cardTypes.any { it.isPermanent }

    val isAura: Boolean get() = isEnchantment && hasSubtype(Subtype.AURA)
    val isCase: Boolean get() = isEnchantment && hasSubtype(Subtype.CASE)
    val isClass: Boolean get() = isEnchantment && hasSubtype(Subtype.CLASS)
    val isRole: Boolean get() = isEnchantment && hasSubtype(Subtype.ROLE)
    val isSaga: Boolean get() = isEnchantment && hasSubtype(Subtype.SAGA)
    val isEquipment: Boolean get() = isArtifact && hasSubtype(Subtype.EQUIPMENT)
    /** An artifact Fortification — attaches to a land the way an Equipment attaches to a creature (CR 301.6). */
    val isFortification: Boolean get() = isArtifact && hasSubtype(Subtype.FORTIFICATION)
    val isVehicle: Boolean get() = isArtifact && hasSubtype(Subtype.VEHICLE)
    val isArtifactCreature: Boolean get() = isArtifact && isCreature
    val isRoom: Boolean get() = isEnchantment && hasSubtype(Subtype.ROOM)
    val isSiege: Boolean get() = isBattle && hasSubtype(Subtype.SIEGE)

    val isBasicLand: Boolean get() = isLand && Supertype.BASIC in supertypes
    val isLegendary: Boolean get() = Supertype.LEGENDARY in supertypes
    val isSnow: Boolean get() = Supertype.SNOW in supertypes

    /**
     * A basic land a Limited player may add to their deck in any number: a nonsnow basic with one
     * of the five basic land types. Basic snow lands (Kaldheim's ruling) and Wastes (Oath of the
     * Gatewatch's: "you can play Wastes only if it's in your card pool") are played only as opened
     * or drafted, so in Limited they are pool cards like any other — and a set's own printing of
     * one is a booster card rather than a land-station basic.
     */
    val isFreelyAddedBasicLand: Boolean
        get() = isBasicLand && !isSnow && subtypes.any { it.value in Subtype.ALL_BASIC_LAND_TYPES }
    val isHistoric: Boolean get() = isLegendary || isArtifact || isSaga

    fun hasSubtype(subtype: Subtype): Boolean = subtype in subtypes

    fun withoutLegendary(): TypeLine = copy(supertypes = supertypes - Supertype.LEGENDARY)

    override fun toString(): String = buildString {
        if (supertypes.isNotEmpty()) {
            append(supertypes.joinToString(" ") { it.displayName })
            append(" ")
        }
        append(cardTypes.joinToString(" ") { it.displayName })
        if (subtypes.isNotEmpty()) {
            append(" — ")
            append(subtypes.joinToString(" ") { it.value })
        }
    }

    companion object {
        /**
         * Splits the types from the subtypes. An em/en dash always separates; an ASCII "-"
         * only when it stands alone between spaces, so hyphenated subtypes ("Assembly-Worker",
         * "Power-Plant") keep their hyphen instead of being cut in half.
         */
        private val TYPE_SUBTYPE_SEPARATOR = Regex("[—–]|\\s+-\\s+")

        /** One subtype: a word, except that Time Lord is a single creature type (CR 205.3m). */
        private val SUBTYPE_WORDS = Regex("""Time Lord(?!\S)|\S+""")

        fun parse(typeLineString: String): TypeLine {
            val parts = typeLineString.split(TYPE_SUBTYPE_SEPARATOR).map { it.trim() }
            val typesPart = parts[0]
            val subtypesPart = parts.getOrNull(1)

            val typeWords = typesPart.split(" ").filter { it.isNotBlank() }

            val supertypes = mutableSetOf<Supertype>()
            val cardTypes = mutableSetOf<CardType>()

            typeWords.forEach { word ->
                Supertype.fromString(word)?.let { supertypes.add(it) }
                    ?: CardType.fromString(word)?.let { cardTypes.add(it) }
            }

            // A planar subtype may contain spaces (for example, Outside Mutter's Spiral).
            val subtypes = if (CardType.PLANE in cardTypes && !subtypesPart.isNullOrBlank()) {
                setOf(Subtype(subtypesPart))
            } else subtypesPart
                ?.let { SUBTYPE_WORDS.findAll(it) }
                ?.map { Subtype(it.value) }
                ?.toSet()
                ?: emptySet()

            return TypeLine(supertypes, cardTypes, subtypes)
        }

        fun creature(subtypes: Set<Subtype> = emptySet()): TypeLine =
            TypeLine(cardTypes = setOf(CardType.CREATURE), subtypes = subtypes)

        fun sorcery(): TypeLine =
            TypeLine(cardTypes = setOf(CardType.SORCERY))

        fun instant(): TypeLine =
            TypeLine(cardTypes = setOf(CardType.INSTANT))

        fun basicLand(subtype: Subtype): TypeLine =
            TypeLine(
                supertypes = setOf(Supertype.BASIC),
                cardTypes = setOf(CardType.LAND),
                subtypes = setOf(subtype)
            )

        fun enchantment(subtypes: Set<Subtype> = emptySet()): TypeLine =
            TypeLine(cardTypes = setOf(CardType.ENCHANTMENT), subtypes = subtypes)

        fun aura(): TypeLine =
            TypeLine(cardTypes = setOf(CardType.ENCHANTMENT), subtypes = setOf(Subtype.AURA))

        fun artifact(subtypes: Set<Subtype> = emptySet()): TypeLine =
            TypeLine(cardTypes = setOf(CardType.ARTIFACT), subtypes = subtypes)

        fun equipment(): TypeLine =
            TypeLine(cardTypes = setOf(CardType.ARTIFACT), subtypes = setOf(Subtype.EQUIPMENT))

        fun vehicle(): TypeLine =
            TypeLine(cardTypes = setOf(CardType.ARTIFACT), subtypes = setOf(Subtype.VEHICLE))

        fun artifactCreature(subtypes: Set<Subtype> = emptySet()): TypeLine =
            TypeLine(cardTypes = setOf(CardType.ARTIFACT, CardType.CREATURE), subtypes = subtypes)
    }
}
