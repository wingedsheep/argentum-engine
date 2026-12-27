package com.wingedsheep.engine.handlers.effects.token

import com.wingedsheep.engine.state.components.identity.entryReplacements
import com.wingedsheep.engine.core.EffectResult
import com.wingedsheep.engine.core.GameEvent
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.handlers.effects.EffectEntryPayments
import com.wingedsheep.engine.handlers.effects.EnterUntappedReplacements
import com.wingedsheep.engine.handlers.effects.EntersWithReplacements
import com.wingedsheep.engine.handlers.effects.EntryCharacteristics
import com.wingedsheep.engine.handlers.effects.EntryPayment
import com.wingedsheep.engine.handlers.effects.PermanentEntryReplacements
import com.wingedsheep.engine.handlers.effects.ZoneTransitionService
import com.wingedsheep.engine.handlers.effects.copy.EffectCopyEntry
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.ComponentContainer
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.battlefield.DevouredComponent
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.ControllerComponent
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.EntersTapped
import com.wingedsheep.sdk.scripting.EntersWithDevour
import com.wingedsheep.sdk.scripting.costs.CostAtom
import com.wingedsheep.sdk.scripting.costs.PayCost
import com.wingedsheep.sdk.scripting.effects.Effect

/**
 * The copied card's own "as this enters" clauses on a token that's a copy of it (CR 707.2) which
 * have to be settled before the token exists: a price to enter at all
 * ([com.wingedsheep.sdk.scripting.EntersOnlyIfPaid]), life to enter untapped or simply entering
 * tapped ([EntersTapped]), and what it devours ([EntersWithDevour], CR 702.82a).
 *
 * The same prepare-then-replay shape as [EffectCopyEntry.prepareMinted]: [prepare] asks one
 * question at a time, keyed by creation order, and the creating effect runs again from the top with
 * the answer on its [EffectContext]. Nothing is devoured until the token enters ([arrive]), so what
 * is being copied may itself be sacrificed.
 */
internal class MintedEntry(
    private val cardRegistry: CardRegistry,
    private val predicateEvaluator: PredicateEvaluator,
) {
    private val zones by lazy { ZoneTransitionService(cardRegistry, predicateEvaluator) }

    /** The next question owed by one of the tokens about to enter, each with its own entry of [cards], or null. */
    fun prepare(
        state: GameState,
        effect: Effect,
        context: EffectContext,
        controllerId: EntityId,
        cards: List<CardComponent>,
        entersTapped: Boolean = false,
    ): EffectResult? {
        val choosable = TokenEntryGroups.choosable(state, context)
        val definitions = cards.map { cardRegistry.getCard(it.cardDefinitionId) }
        if (definitions.any { EntryPayment.costOf(it, state, entrantId = null) != null || EntryPayment.untappedLifeCostOf(it) != null }) {
            // Priced as the tokens would exist on the battlefield; the stand-ins never leave here.
            val keys = cards.indices.map(EffectCopyEntry::mintedKey)
            val prospective = keys.foldIndexed(choosable) { index, acc, key ->
                acc.withEntity(key, ComponentContainer.of(cards[index], ControllerComponent(controllerId)))
            }
            EffectEntryPayments.prepare(
                prospective, effect, context, keys.associateWith { controllerId }, cardRegistry, predicateEvaluator, entersTapped
            )?.let { asked -> return asked.copy(
                state = keys.fold(asked.state.copy(zones = state.zones)) { acc, key -> acc.withoutEntity(key) }) }
        }
        // One list of picks per token, in creation order; a token with nothing to ask devours nothing.
        var answered = context
        while (answered.entryDevourPicks.size < cards.size) {
            val card = cards[answered.entryDevourPicks.size]
            val devour = devourOf(card, state, tokenId = null)
            if (devour != null &&
                DevourTokenChooser.candidates(state, answered, controllerId, devour, predicateEvaluator).isNotEmpty()
            ) {
                return DevourTokenChooser.pause(
                    state, effect, answered, controllerId, cards.size, card.name, devour, predicateEvaluator
                )
            }
            answered = answered.copy(entryDevourPicks = answered.entryDevourPicks.plusElement(emptyList()))
        }
        return null
    }

    /**
     * Whether token [index] isn't created after all: its price to enter went unpaid. [beforeEntry] is
     * the board before the creation event ([TokenEntryGroups.boardBefore]), here and in [arrive].
     */
    fun refused(
        state: GameState, tokenId: EntityId, controllerId: EntityId, card: CardComponent, index: Int,
        context: EffectContext, beforeEntry: GameState,
    ): Boolean {
        val cost = priceOf(card, state, tokenId) ?: return false
        // "Sacrifice each …" is never a question: [arrive] simply does it.
        return cost !is CostAtom.SacrificeAll && !paid(context, index) && !losesAbilities(EntersWithReplacements.prospectiveEntryView(state, tokenId, beforeEntry), tokenId, controllerId)
    }

    /** Token [index] has just been placed as [tokenId]: tap it if its own clause says so, and let it devour. */
    fun arrive(
        state: GameState,
        tokenId: EntityId,
        controllerId: EntityId,
        index: Int,
        context: EffectContext,
        beforeEntry: GameState,
    ): Pair<GameState, List<GameEvent>> {
        val view = EntersWithReplacements.prospectiveEntryView(state, tokenId, beforeEntry)
        val card = state.getEntity(tokenId)?.get<CardComponent>() ?: return state to emptyList()
        val tapped = cardRegistry.getCard(card.cardDefinitionId).entryReplacements(state, tokenId)
            .filterIsInstance<EntersTapped>().firstOrNull()
        val devour = devourOf(card, state, tokenId)
        val sacrificesAll = priceOf(card, state, tokenId) is CostAtom.SacrificeAll
        if (tapped == null && devour == null && !sacrificesAll || losesAbilities(view, tokenId, controllerId)) return state to emptyList()
        var next = state
        if (sacrificesAll) {
            val cost = EntryPayment.costOf(cardRegistry.getCard(card.cardDefinitionId), state, tokenId)!!
            return EntryPayment.sacrificeAll(state, controllerId, tokenId, cost, zones)
                ?.let { it.state to it.events } ?: (state to emptyList())
        }
        if (tapped != null && entersTapped(view, tapped, tokenId, controllerId, index, context) &&
            !EnterUntappedReplacements.entersUntapped(view, tokenId, controllerId, predicateEvaluator = predicateEvaluator)
        ) {
            next = next.updateEntity(tokenId) { it.with(TappedComponent) }
        }
        val picks = context.entryDevourPicks.getOrNull(index).orEmpty()
        if (devour == null || picks.isEmpty()) return next to emptyList()
        val sacrifice = PermanentEntryReplacements.sacrificeForDevour(next, zones, controllerId, picks)
        val (placed, counterEvents) = EntersWithReplacements.placeEntryCounters(
            sacrifice.state.updateEntity(tokenId) { it.with(DevouredComponent(sacrifice.devoured)) },
            tokenId, devour.counterType, devour.counterCount(picks.size), controllerId, card.name,
            predicateEvaluator = predicateEvaluator, replacementSourceState = beforeEntry,
        )
        return placed to sacrifice.events + counterEvents
    }

    private fun entersTapped(
        state: GameState, clause: EntersTapped, tokenId: EntityId, controllerId: EntityId, index: Int, context: EffectContext,
    ): Boolean = when {
        clause.payLifeCost != null -> !paid(context, index)
        else -> clause.unlessCondition?.let {
            !predicateEvaluator.conditions.evaluate(state, it, EffectContext(sourceId = tokenId, controllerId = controllerId))
        } ?: true
    }

    private fun devourOf(card: CardComponent, state: GameState, tokenId: EntityId?): EntersWithDevour? =
        cardRegistry.getCard(card.cardDefinitionId).entryReplacements(state, tokenId).filterIsInstance<EntersWithDevour>().firstOrNull()

    private fun priceOf(card: CardComponent, state: GameState, tokenId: EntityId): CostAtom? =
        (EntryPayment.costOf(cardRegistry.getCard(card.cardDefinitionId), state, tokenId) as? PayCost.Atom)?.atom

    private fun paid(context: EffectContext, index: Int): Boolean = EffectEntryPayments.paid(context, EffectCopyEntry.mintedKey(index))

    private fun losesAbilities(state: GameState, tokenId: EntityId, controllerId: EntityId): Boolean =
        EntryCharacteristics.wouldLoseAllAbilities(state, tokenId, controllerId, cardRegistry, predicateEvaluator)
}
