package com.wingedsheep.ai.engine

import com.wingedsheep.engine.mechanics.AftermathCasts
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.model.CardDefinition

/**
 * The costs this card is cast from hand for. A split card or Room has both halves' costs combined
 * in every zone but the stack (CR 709.4b), yet is cast one half at a time (CR 709.3), so it has one
 * per half; an aftermath half is out, since it is only cast from the graveyard (CR 702.127a). Every
 * other card has just its mana cost: an Adventure's is the creature's, and its face is an
 * alternative, not the price of the card.
 */
internal val CardDefinition.castingCosts: List<ManaCost>
    get() = if (!isSplit) listOf(manaCost)
    else cardFaces.filterNot(AftermathCasts::isAftermath).map { it.manaCost }.ifEmpty { listOf(manaCost) }

/** The cheapest of [castingCosts] — the earliest the card can be cast. */
internal val CardDefinition.castingCost: ManaCost get() = castingCosts.minBy { it.cmc }

/** The mana value this card is played at on a curve — see [castingCost]. */
internal val CardDefinition.castingManaValue: Int get() = castingCost.cmc

/**
 * Every cost a deck holding this card should be able to pay, aftermath half included: each half of
 * a split card or Room on its own, the mana cost otherwise.
 */
internal val CardDefinition.costsToPay: List<ManaCost>
    get() = if (isSplit) cardFaces.map { it.manaCost } else listOf(manaCost)

/** The most [color] pips one cast of this card asks for: no cast pays both halves' at once. */
internal fun CardDefinition.pipsPerCast(color: Color): Int = costsToPay.maxOf { it.colorCount[color] ?: 0 }

/** [pipsPerCast] for every color this card has a pip of. */
internal val CardDefinition.pipsPerCast: Map<Color, Int>
    get() = costsToPay.flatMap { it.colorCount.keys }.distinct().associateWith(::pipsPerCast)
