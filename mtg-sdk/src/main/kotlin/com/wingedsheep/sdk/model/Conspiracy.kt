package com.wingedsheep.sdk.model

import kotlinx.serialization.Serializable

/** Setup and command-zone permissions for a conspiracy. Ordinary abilities use the card script. */
@Serializable
data class Conspiracy(
    val hiddenNames: Int = 0,
    val deckReduction: Int = 0,
    val additionalHands: Int = 0,
    val startsGame: Boolean = false,
    val needsEntirePool: Boolean = false,
    val chooseManaValue: Boolean = false,
    val spendAnyColorForName: Boolean = false,
    val startingHand: Int? = null,
    val excludesBasics: Boolean = false,
    val firstCreatureDiscount: Int = 0,
    val prohibitInstantsAndSorceries: Boolean = false,
)

/** Choices made separately for each copy, kept private until an agenda is turned face up. */
@Serializable
data class ConspiracyChoice(
    val card: String,
    val names: List<String> = emptyList(),
    val manaValue: Int? = null,
)

@Serializable
data class DraftSetup(
    val conspiracies: List<ConspiracyChoice> = emptyList(),
    val exiled: Map<DraftAbility, List<String>> = emptyMap(),
    val notes: DraftNotes = DraftNotes(),
    val entirePool: Boolean = false,
)
