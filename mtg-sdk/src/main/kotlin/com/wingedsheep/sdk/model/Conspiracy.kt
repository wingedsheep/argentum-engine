package com.wingedsheep.sdk.model

import kotlinx.serialization.Serializable

/**
 * How a conspiracy affects setup (CR 315.5a) and what its owner chooses for it. What it does during
 * the game is ordinary abilities on the card script, functioning in the command zone.
 *
 * @property hiddenNames Card names chosen secretly: 1 for hidden agenda, 2 for double agenda (CR 702.106).
 * @property deckReduction How many cards smaller its owner's minimum deck size is.
 * @property additionalHands Extra opening hands drawn, of which the owner keeps one.
 * @property startsGame Its owner is the starting player.
 * @property needsEntirePool The abilities it grants exist only while the owner's whole card pool
 *   started the game in their library or command zone.
 * @property numberChoices The numbers to choose from before the game. The chosen one is read with
 *   `DynamicAmounts.castChoice(ChoiceSlot.CHOSEN_NUMBER)`.
 * @property startingHand The owner's starting hand size, if not the usual one.
 * @property excludesBasics The owner's starting deck can't have basic land cards.
 */
@Serializable
data class Conspiracy(
    val hiddenNames: Int = 0,
    val deckReduction: Int = 0,
    val additionalHands: Int = 0,
    val startsGame: Boolean = false,
    val needsEntirePool: Boolean = false,
    val numberChoices: List<Int> = emptyList(),
    val startingHand: Int? = null,
    val excludesBasics: Boolean = false,
)

/** Choices made separately for each copy, kept private until an agenda is turned face up. */
@Serializable
data class ConspiracyChoice(
    val card: String,
    val names: List<String> = emptyList(),
    val number: Int? = null,
)

@Serializable
data class DraftSetup(
    val conspiracies: List<ConspiracyChoice> = emptyList(),
    val exiled: Map<DraftAbility, List<String>> = emptyMap(),
    val notes: DraftNotes = DraftNotes(),
    val entirePool: Boolean = false,
)
