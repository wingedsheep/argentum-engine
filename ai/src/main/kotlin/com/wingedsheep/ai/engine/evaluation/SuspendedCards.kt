package com.wingedsheep.ai.engine.evaluation

import com.wingedsheep.ai.engine.OpponentAggregate
import com.wingedsheep.ai.engine.knowledge.EffectWalker
import com.wingedsheep.ai.engine.knowledge.IntentCatalog
import com.wingedsheep.ai.engine.sidesFor
import com.wingedsheep.engine.mechanics.layers.ProjectedState
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.battlefield.SuspendedComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.TriggerBinding
import kotlin.math.pow

/**
 * Cards **suspended** in exile — [com.wingedsheep.ai.engine.AiProfile.suspendedCardsAreComing].
 *
 * A suspended card is a spell already paid for: one time counter comes off in each of its owner's
 * upkeeps, and the last one casts it for free. The cast lies turns past the search horizon, so
 * without this term suspending read as a card and its mana thrown away, and the AI never did it.
 *
 * What is coming, in board-value units, each part discounted by [WAIT] per counter still to come off:
 *  - a permanent: what it is worth on arrival ([ArrivalValue]);
 *  - an instant or sorcery: what its effect does, read by the rater's effect scores;
 *  - the abilities it has while exiled: "whenever a time counter is removed" once per counter
 *    (Aeon Chronicler), "when the last time counter is removed" once, at the end (Veiling Oddity).
 *
 * Suspended cards are face up, so both sides' are priced. That also gives every play that moves a
 * time counter its direction: one fewer on ours is good, and so is one more on theirs.
 */
class SuspendedCards(private val intents: IntentCatalog) : BoardFeature {

    private val arrivals = ArrivalValue(intents)

    /** What a definition's text does, apart from entering; read once per definition. */
    private data class Reading(val onResolution: Double, val perCounter: Double, val onLastCounter: Double)

    /** Per definition, by identity. */
    private val readings: MutableMap<CardDefinition, Reading> =
        java.util.Collections.synchronizedMap(java.util.IdentityHashMap())

    override fun score(state: GameState, projected: ProjectedState, playerId: EntityId): Double {
        if (!intents.isEnabled) return 0.0
        val sides = state.sidesFor(playerId) ?: return 0.0
        val mine = sideValue(state, projected, sides.mine)
        return sides.against(OpponentAggregate.THREAT) { mine - sideValue(state, projected, it) }
    }

    private fun sideValue(state: GameState, projected: ProjectedState, side: List<EntityId>): Double =
        side.sumOf { owner ->
            state.getZone(owner, Zone.EXILE).sumOf { id ->
                val container = state.getEntity(id) ?: return@sumOf 0.0
                if (!container.has<SuspendedComponent>()) return@sumOf 0.0
                val counters = container.get<CountersComponent>()?.getCount(CounterType.TIME) ?: 0
                val card = container.get<CardComponent>() ?: return@sumOf 0.0
                suspendedValue(state, projected, card, owner, counters)
            }
        }

    /** [card] suspended with [counters] time counters; 0 with none, which is no longer suspended. */
    private fun suspendedValue(
        state: GameState,
        projected: ProjectedState,
        card: CardComponent,
        owner: EntityId,
        counters: Int,
    ): Double {
        if (counters <= 0) return 0.0
        return comingValue(state, projected, card, owner, counters)
    }

    /**
     * What [owner] gains when one time counter comes off their suspended [cardId] now. Losing the
     * last one is the free cast arriving, where [suspendedValue] would read it as nothing left.
     * Zero for a card that isn't suspended.
     */
    fun counterRemovalGain(state: GameState, projected: ProjectedState, cardId: EntityId, owner: EntityId): Double {
        val container = state.getEntity(cardId) ?: return 0.0
        if (!container.has<SuspendedComponent>()) return 0.0
        val counters = container.get<CountersComponent>()?.getCount(CounterType.TIME) ?: 0
        val card = container.get<CardComponent>() ?: return 0.0
        if (counters <= 0) return 0.0
        val perCounter = intents.definition(card.name)?.let(::readingOf)?.perCounter ?: 0.0
        return perCounter + comingValue(state, projected, card, owner, counters - 1) -
            comingValue(state, projected, card, owner, counters)
    }

    /** What is coming from [card] with [counters] time counters still to come off; at 0 it is being cast. */
    private fun comingValue(
        state: GameState,
        projected: ProjectedState,
        card: CardComponent,
        owner: EntityId,
        counters: Int,
    ): Double {
        val reading = intents.definition(card.name)?.let(::readingOf)
        val atTheEnd = castValue(state, projected, card, owner) + (reading?.onLastCounter ?: 0.0)
        val alongTheWay = (reading?.perCounter ?: 0.0).takeIf { it != 0.0 }
            ?.let { each -> (1..counters).sumOf { each * WAIT.pow(it) } } ?: 0.0
        return atTheEnd * WAIT.pow(counters) + alongTheWay
    }

    /** What [card] is worth to [owner] on the turn it is cast. */
    private fun castValue(state: GameState, projected: ProjectedState, card: CardComponent, owner: EntityId): Double {
        if (card.isPermanent) return arrivals.permanent(state, projected, card, owner)
        return intents.definition(card.name)?.let(::readingOf)?.onResolution ?: 0.0
    }

    /**
     * What keeping [cardId] in hand to cast it the ordinary way is worth, in the same units: the
     * play suspending it gives up. Zero when nothing in sight casts it — it has no mana cost
     * (Ancestral Vision), or the lands in play and in hand fall short.
     *
     * The wait is the land drops still missing, at least one turn since casting it now is a candidate
     * of its own, plus one turn for the mana: casting it later spends that turn, which suspending saves.
     */
    fun heldValue(state: GameState, projected: ProjectedState, playerId: EntityId, cardId: EntityId): Double {
        val card = state.getEntity(cardId)?.get<CardComponent>() ?: return 0.0
        if (card.manaCost.isEmpty()) return 0.0
        val landsInPlay = projected.getBattlefieldControlledBy(playerId).count { projected.hasType(it, "LAND") }
        val landsInHand = state.getZone(playerId, Zone.HAND)
            .count { state.getEntity(it)?.get<CardComponent>()?.isLand == true }
        val missing = (card.manaValue - landsInPlay).coerceAtLeast(0)
        if (missing > landsInHand) return 0.0
        return castValue(state, projected, card, playerId) * WAIT.pow(missing.coerceAtLeast(1) + 1)
    }

    private fun readingOf(definition: CardDefinition): Reading = readings.getOrPut(definition) {
        val script = definition.script
        val own = script.triggeredAbilities.filter { it.binding == TriggerBinding.SELF }
        val countdown = own.filter { Zone.EXILE in it.activeZones }.mapNotNull { trigger ->
            (trigger.trigger as? EventPattern.CountersRemovedEvent)
                ?.takeIf { it.counterType == null || it.counterType == CounterType.TIME }
                ?.let { it.lastRemoved to ArrivalValue.trigger(trigger, definition) }
        }
        val spell = script.spellEffect?.let {
            ArrivalValue.effect(EffectWalker.Slot(it, EffectWalker.Origin.SPELL, script.targetRequirements), definition)
        } ?: 0.0
        Reading(
            onResolution = spell,
            perCounter = countdown.filterNot { it.first }.sumOf { it.second },
            onLastCounter = countdown.filter { it.first }.sumOf { it.second },
        )
    }

    companion object {
        /**
         * What a turn's wait keeps of a play's worth. A 4/4 flier four turns out is worth about half
         * of one on the board: less than casting it now, more than leaving it uncastable in hand.
         */
        const val WAIT = 0.85
    }
}
