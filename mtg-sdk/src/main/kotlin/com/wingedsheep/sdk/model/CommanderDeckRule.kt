package com.wingedsheep.sdk.model

import com.wingedsheep.sdk.scripting.GameObjectFilter
import kotlinx.serialization.Serializable

/**
 * What a commander changes about building its deck ("Rulebreaker — A deck with this commander can
 * have Angel cards of any color identity and any basic land cards"). Its own color identity stays
 * the same.
 *
 * @property noMaximumSize The deck may have more than the format's number of cards.
 * @property offIdentity Cards the deck may have whatever their color identity, judged by their
 *   printed characteristics ([CompanionEligibility.matchesPrinted]): `BasicLand or Any.withSubtype("Angel")`.
 * @property additionalInstantSorceryColors How many colors outside the commander's identity the
 *   instant and sorcery cards may use between them. This is a budget for the whole deck, which no
 *   filter over one card can say.
 */
@Serializable
data class CommanderDeckRule(
    val noMaximumSize: Boolean = false,
    val offIdentity: GameObjectFilter? = null,
    val additionalInstantSorceryColors: Int = 0,
) {
    /** Whether some cards outside the commander's colors are allowed, beyond a change to the deck's size. */
    val loosensIdentity: Boolean get() = copy(noMaximumSize = false) != CommanderDeckRule()

    fun ignoresIdentity(card: CardDefinition): Boolean =
        offIdentity != null && CompanionEligibility.matchesPrinted(card, offIdentity)
}
