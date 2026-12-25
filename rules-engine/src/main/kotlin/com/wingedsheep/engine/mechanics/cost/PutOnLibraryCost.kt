package com.wingedsheep.engine.mechanics.cost

import com.wingedsheep.engine.core.AnswerContinuation
import com.wingedsheep.engine.core.DecisionContext
import com.wingedsheep.engine.core.ExecutionResult
import com.wingedsheep.engine.core.LibraryReorderedEvent
import com.wingedsheep.engine.core.OrderObjectsDecision
import com.wingedsheep.engine.core.SearchCardInfo
import com.wingedsheep.engine.core.suspendForDecision
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.handlers.effects.LibraryPlacement
import com.wingedsheep.engine.handlers.effects.ZoneEntryOptions
import com.wingedsheep.engine.handlers.effects.ZoneTransitionService
import com.wingedsheep.engine.handlers.effects.library.LibraryRevealUtils
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.ZoneKey
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.costs.CostAtom
import com.wingedsheep.sdk.scripting.effects.ZonePlacement

/** One pool, ordering question and simultaneous move for activation and resolution costs. */
internal object PutOnLibraryCost {
    fun candidates(
        state: GameState, payer: EntityId, source: EntityId, atom: CostAtom.PutOnLibrary,
        predicates: PredicateEvaluator
    ) = CostPaymentService.cardsInZone(state, payer, atom.filter, atom.zone, sourceId = source, predicateEvaluator = predicates)

    fun order(
        state: GameState, payer: EntityId, context: DecisionContext, cards: List<EntityId>,
        placement: ZonePlacement, answer: AnswerContinuation
    ): ExecutionResult {
        val top = placement == ZonePlacement.Top
        val end = if (top) "top" else "bottom"
        return state.suspendForDecision(
            question = { id -> OrderObjectsDecision(
                id, payer, "Arrange the cards going on the $end of your library in draw order.", context, cards,
                cardInfo = cards.associateWith { card ->
                    val c = state.getEntity(card)?.get<CardComponent>()
                    SearchCardInfo(c?.name ?: "Card", c?.manaCost?.toString().orEmpty(), c?.typeLine?.toString().orEmpty(), c?.imageUri)
                },
                orderingTitle = "Ordering Library Cards",
                firstLabel = if (top) "TOP OF LIBRARY" else "DRAWN FIRST",
                lastLabel = if (top) "DRAWN LAST" else "BOTTOM OF LIBRARY"
            ) },
            answer = answer
        )
    }

    /** The dialog reads in draw order. A prefilled payment lists placements, last nearest the end. */
    fun placementOrder(drawOrder: List<EntityId>, placement: ZonePlacement): List<EntityId> =
        if (placement == ZonePlacement.Top) drawOrder.reversed() else drawOrder

    fun pay(
        state: GameState, zones: ZoneTransitionService, payer: EntityId, atom: CostAtom.PutOnLibrary,
        cards: List<EntityId>
    ): CostPaymentExecution {
        // Publish the simultaneous departures in source-zone order so the event log never
        // discloses the order the payer chose for their library.
        val moving = state.getZone(payer, atom.zone).filter { it in cards }
        if (cards.size != atom.count || moving.size != atom.count) {
            return CostPaymentExecution(state, emptyList(), success = false)
        }
        val top = atom.placement == ZonePlacement.Top
        val moved = zones.moveToZoneBatch(
            state, moving, Zone.LIBRARY,
            ZoneEntryOptions(libraryPlacement = if (top) LibraryPlacement.Top else LibraryPlacement.Bottom, moverId = payer)
        )
        // A replacement may send some of the cards elsewhere. Reorder only the arrivals.
        val library = ZoneKey(payer, Zone.LIBRARY)
        val current = moved.state.getZone(library)
        val arrived = cards.filter { it in current }
        if (arrived.size < 2) return CostPaymentExecution(moved.state, moved.events, success = true)
        val order = if (top) arrived.reversed() else arrived
        val rest = current.filterNot { it in arrived }
        val ordered = moved.state.reorderZone(library, if (top) order + rest else rest + order)
        return CostPaymentExecution(
            LibraryRevealUtils.setPlacementKnowledge(ordered, arrived, setOf(payer)),
            moved.events + LibraryReorderedEvent(payer, arrived.size),
            success = true
        )
    }
}
