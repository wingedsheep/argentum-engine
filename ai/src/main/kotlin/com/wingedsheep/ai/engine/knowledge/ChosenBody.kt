package com.wingedsheep.ai.engine.knowledge

import com.wingedsheep.ai.engine.evaluation.BoardPresence
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.scripting.EntersWithChoice
import com.wingedsheep.sdk.scripting.EntryCharacteristics

/**
 * Reads a creature whose printed star/star is a size its controller picks — "as this creature enters,
 * it becomes your choice of 5/1 or 1/5" (Aquamorph Entity, Primal Clay, Corrupted Shapeshifter:
 * [com.wingedsheep.sdk.scripting.ModeOption.becomes]). The choice is written into the permanent, so
 * the board evaluator prices the real body in play; off the battlefield the card is a 0/0, and a
 * reader of printed stats has to look here for the body it will be.
 */
internal object ChosenBody {

    /** The option worth most as a body on an empty board, or null for a card that makes no such choice. */
    fun of(card: CardDefinition): EntryCharacteristics? =
        card.script.replacementEffects.filterIsInstance<EntersWithChoice>()
            .flatMap { it.modeOptions }
            .mapNotNull { it.becomes }
            .maxByOrNull { body ->
                BoardPresence.creatureBodyValue(
                    body.power, body.toughness, body.keywords.mapTo(mutableSetOf()) { it.name }, diminishingReturns = true,
                )
            }
}
