package com.wingedsheep.ai.engine

import com.wingedsheep.engine.mechanics.AftermathCasts
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.model.CardDefinition

/**
 * The cheapest cost this card is cast from hand for. A split card or Room has both halves' costs
 * combined in every zone but the stack (CR 709.4b), yet is cast one half at a time (CR 709.3), so a
 * reader asking *when can this be cast* wants the cheaper half; an aftermath half is out, since it
 * is only cast from the graveyard (CR 702.127a). Every other card costs its mana cost.
 */
internal val CardDefinition.castingCost: ManaCost
    get() = if (!isSplit) manaCost
    else cardFaces.filterNot(AftermathCasts::isAftermath).map { it.manaCost }.minByOrNull { it.cmc } ?: manaCost

/** The mana value this card is played at on a curve — see [castingCost]. */
internal val CardDefinition.castingManaValue: Int get() = castingCost.cmc
