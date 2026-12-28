package com.wingedsheep.engine.mechanics

import com.wingedsheep.engine.core.*
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.ZoneKey
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.TokenComponent
import com.wingedsheep.engine.state.components.identity.isCopyOfSpell
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.EntityId

/**
 * Preserve existing cards and let each owner order only the simultaneous arrivals, top first.
 *
 * Asked only in a game where [GameState.preserveGraveyardOrder] is on, which game setup derives from
 * whether any card in the game reads graveyard order (Nether Shadow); otherwise arrivals keep their
 * arrival order without a prompt.
 */
object GraveyardOrdering {
    /**
     * [sourceId] is the spell or ability whose moves these are, named in the prompt. When the caller
     * doesn't know it (a settle after resolution), the last spell or ability that resolved in
     * [result]'s events stands in; state-based deaths and combat damage have none.
     */
    fun finish(result: EffectResult, sourceId: EntityId? = null): EffectResult {
        // A meld or merge may have split into several public cards (CR 123.5c). The
        // owner decides which one retains the stickers before order or trigger choices.
        if (result.state.stickerSheets.isNotEmpty() && result.outcome is Outcome.Done) {
            StickerSeparation.ask(result, sourceId)?.let { return it }
        }
        if (result.outcome !is Outcome.Done || !result.events.any { it is ZoneChangeEvent && it.toZone == Zone.GRAVEYARD && !it.graveyardOrderFinalized }) return result
        if (!result.state.preserveGraveyardOrder) return result
        val events = result.events.map { if (it is ZoneChangeEvent && it.toZone == Zone.GRAVEYARD) it.copy(graveyardOrderFinalized = true) else it }
        val groups = result.events.filterIsInstance<ZoneChangeEvent>()
            .filter { it.toZone == Zone.GRAVEYARD && !it.graveyardOrderFinalized && it.entityId in result.state.getGraveyard(it.ownerId) }
            .filterNot { move -> result.state.getEntity(move.entityId)?.let { it.has<TokenComponent>() || it.isCopyOfSpell() } == true }
            .groupBy { it.ownerId }.mapValues { (_, moves) -> moves.map { it.entityId }.distinct() }
            .filterValues { it.size > 1 && !allSameCard(result.state, it) }
        if (groups.isEmpty()) return result.copy(events = events)
        val source = sourceId ?: result.events.lastOrNull { it is ResolvedEvent || it is AbilityResolvedEvent }?.let {
            when (it) { is ResolvedEvent -> it.entityId; is AbilityResolvedEvent -> it.sourceId; else -> null }
        }
        val paused = ask(result.state, groups, events, result.updatedCollections, result.updatedStoredNumbers, result.updatedChosenValues, result.updatedSubtypeGroups, result.updatedSacrificedPermanents, source, result.updatedDepartedPermanents)
        return result.copy(state = paused.state, events = paused.events, outcome = paused.outcome)
    }

    /**
     * Copies of one card are interchangeable in a graveyard, so every order of them is the same
     * graveyard: don't ask the owner to sort two Pond Prophets that died together.
     */
    internal fun allSameCard(state: GameState, cards: List<EntityId>): Boolean =
        cards.map { state.getEntity(it)?.get<CardComponent>()?.cardDefinitionId ?: return false }.distinct().size == 1

    fun finish(result: ExecutionResult, sourceId: EntityId? = null): ExecutionResult =
        finish(EffectResult.from(result), sourceId).toExecutionResult()

    fun ask(state: GameState, groups: Map<EntityId, List<EntityId>>, events: List<GameEvent>,
            collections: Map<String, List<EntityId>> = emptyMap(),
            numbers: Map<String, Int> = emptyMap(),
            chosenValues: Map<String, String> = emptyMap(),
            subtypeGroups: Map<String, List<Set<String>>> = emptyMap(),
            sacrificed: List<com.wingedsheep.engine.state.components.stack.EntitySnapshot> = emptyList(),
            sourceId: EntityId? = null,
            departed: List<com.wingedsheep.engine.state.components.stack.EntitySnapshot> = emptyList(),
            wholeGraveyard: Boolean = false): ExecutionResult {
        if (groups.isEmpty()) return ExecutionResult.success(state, events)
        val active = state.turnOrder.indexOf(state.activePlayerId).coerceAtLeast(0)
        val order = state.turnOrder.drop(active) + state.turnOrder.take(active)
        val owner = order.first { it in groups }
        val cards = groups.getValue(owner)
        val sourceName = sourceId?.let { state.getEntity(it)?.get<CardComponent>()?.name }
        val prompt = when {
            wholeGraveyard -> "Reorder your graveyard as you choose (top card first)"
            sourceName != null -> "Order the cards $sourceName put into your graveyard (top card first)"
            else -> "Order the cards entering your graveyard (top card first)"
        }
        return state.suspendForDecision(
            { id -> OrderObjectsDecision(id, owner, prompt,
                DecisionContext(sourceId = sourceId, sourceName = sourceName, phase = DecisionPhase.RESOLUTION), cards,
                cards.associateWith { cardId ->
                    val c = state.getEntity(cardId)?.get<CardComponent>()
                    SearchCardInfo(name = c?.name ?: "Card", manaCost = c?.manaCost?.toString() ?: "",
                        typeLine = c?.typeLine?.toString() ?: "", imageUri = c?.imageUri)
                }, orderingTitle = if (wholeGraveyard) "Reorder Graveyard" else "Order Graveyard", firstLabel = "TOP OF GRAVEYARD",
                lastLabel = if (wholeGraveyard) "BOTTOM OF GRAVEYARD" else "BOTTOM OF NEW CARDS") },
            GraveyardOrderContinuation(owner, cards, groups - owner, events, collections, numbers, chosenValues, subtypeGroups, sacrificed, sourceId, departed)
        )
    }

    /**
     * "Reorder your graveyard as you choose" (Fossil Find): [owner] orders every card already in
     * their graveyard. Moves nothing, so no card becomes a new object. Asked only where graveyard
     * order is tracked ([GameState.preserveGraveyardOrder]) and the answer can tell two graveyards
     * apart — two or more cards, not all copies of one card; otherwise it resolves with no prompt.
     */
    fun reorderWhole(state: GameState, owner: EntityId, sourceId: EntityId?): ExecutionResult {
        val cards = state.getGraveyard(owner).asReversed()
        if (!state.preserveGraveyardOrder || cards.size < 2 || allSameCard(state, cards)) return ExecutionResult.success(state)
        return ask(state, mapOf(owner to cards), emptyList(), sourceId = sourceId, wholeGraveyard = true)
    }

    fun reorder(state: GameState, owner: EntityId, cards: List<EntityId>, topFirst: List<EntityId>): GameState {
        val zone = ZoneKey(owner, Zone.GRAVEYARD)
        val existing = state.getZone(zone)
        // Graveyards store oldest first, unlike a library whose first card is its top.
        return state.reorderZone(zone, existing.filter { it !in cards } + topFirst.asReversed())
    }
}
