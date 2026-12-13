package com.wingedsheep.ai.engine.evaluation

import com.wingedsheep.ai.engine.LimitedCardRater
import com.wingedsheep.ai.engine.knowledge.EffectWalker
import com.wingedsheep.ai.engine.knowledge.IntentCatalog
import com.wingedsheep.engine.mechanics.layers.ProjectedState
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.TriggerBinding
import com.wingedsheep.sdk.scripting.TriggeredAbility

/**
 * What a card that is not on the battlefield yet will be worth when it gets there, in board-value
 * units — shared by the terms that price a card on its way: [SuspendedCards] and [DueBack].
 *
 *  - a creature: the body [BoardPresence.spellValue] gives the same card on the stack, plus what its
 *    own entry triggers do;
 *  - any other nonland permanent: the larger of that method's prior, which reads entry triggers
 *    itself (an O-Ring's removal), and what they do;
 *  - a land: an untapped land.
 */
internal class ArrivalValue(private val intents: IntentCatalog) {

    /** Per definition, by identity: what its own entry triggers do. */
    private val entries: MutableMap<CardDefinition, Double> =
        java.util.Collections.synchronizedMap(java.util.IdentityHashMap())

    /** [card] entering under [controller]'s control. */
    fun permanent(state: GameState, projected: ProjectedState, card: CardComponent, controller: EntityId): Double {
        if (card.isLand && !card.isCreature) return BoardPresence.LAND_UNTAPPED
        val entry = intents.definition(card.name)?.let(::entryValue) ?: 0.0
        val body = BoardPresence.spellValue(state, projected, card, controller, intents)
            // A */* has no printed size to read (Aeon Chronicler): the size its mana value buys.
            ?: ((card.manaValue + 1) / 2).let { size ->
                BoardPresence.creatureBodyValue(size, size, card.baseKeywords.mapTo(mutableSetOf()) { it.name })
            }
        return if (card.isCreature) body + entry else maxOf(body, entry)
    }

    private fun entryValue(definition: CardDefinition): Double = entries.getOrPut(definition) {
        definition.script.triggeredAbilities
            .filter { it.binding == TriggerBinding.SELF && (it.trigger as? EventPattern.ZoneChangeEvent)?.to == Zone.BATTLEFIELD }
            .sumOf { trigger(it, definition) }
    }

    companion object {
        /**
         * Board value of one point of the rater's effect score: a removal spell (1.5) comes out at
         * 3.0, beside the 3.5 of an O-Ring's prior, and a drawn card (0.6) at 1.2.
         */
        const val EFFECT_SCALE = 2.0

        /** What one firing of [trigger], printed on [definition], is worth. */
        fun trigger(trigger: TriggeredAbility, definition: CardDefinition): Double = effect(
            EffectWalker.Slot(
                EffectWalker.readableEffect(trigger),
                EffectWalker.Origin.TRIGGERED,
                listOfNotNull(trigger.targetRequirement) + trigger.additionalTargetRequirements,
            ),
            definition,
        )

        fun effect(slot: EffectWalker.Slot, definition: CardDefinition): Double =
            EFFECT_SCALE * LimitedCardRater.slotValue(slot, definition)
    }
}
