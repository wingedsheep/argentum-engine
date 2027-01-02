package com.wingedsheep.engine.handlers.effects

import com.wingedsheep.engine.core.CardsChosenAtRandomEvent
import com.wingedsheep.engine.core.OptionDrawnAtRandomEvent
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.nameVisibleToAll
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.EntityId

/** The [CardsChosenAtRandomEvent] of a random pick of cards, from the state the pick was made in. */
internal object RandomCardDraw {

    /**
     * What to tell about [chosen] having been drawn from [pool]; nothing when no card was. Also told
     * when every card of the pool was taken: leaving that out would give away how many cards in a
     * hidden hand could have been picked. [playerId] is whoever the cards belong to, or discards them.
     */
    fun eventFor(
        state: GameState,
        playerId: EntityId,
        pool: List<EntityId>,
        chosen: List<EntityId>,
        sourceId: EntityId?,
        discarding: Boolean,
    ): CardsChosenAtRandomEvent? {
        if (chosen.isEmpty()) return null
        return CardsChosenAtRandomEvent(
            playerId = playerId,
            zone = zoneOf(state, chosen.first()),
            sourceId = sourceId,
            sourceName = sourceId?.let { nameOf(state, it) },
            candidateIds = pool,
            chosenIds = chosen,
            chosenNames = chosen.map { nameOf(state, it) ?: "a card" },
            discarding = discarding,
        )
    }

    private fun zoneOf(state: GameState, id: EntityId): Zone? =
        state.zones.entries.firstOrNull { (_, cards) -> id in cards }?.key?.zoneType

    private fun nameOf(state: GameState, id: EntityId): String? =
        state.getEntity(id)?.get<CardComponent>()?.name
}

/** The [OptionDrawnAtRandomEvent] of a draw out of [options]; null when there was only one to draw. */
internal fun randomDraw(state: GameState, sourceId: EntityId?, options: List<String>, chosen: String): OptionDrawnAtRandomEvent? =
    if (options.size < 2) null
    else OptionDrawnAtRandomEvent(
        sourceId = sourceId,
        sourceName = sourceId?.let { id -> state.getEntity(id)?.get<CardComponent>()?.name?.let { nameVisibleToAll(state, id, it) } },
        options = options, chosen = chosen,
    )
