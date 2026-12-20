package com.wingedsheep.engine.handlers.effects.linkedexile

import com.wingedsheep.engine.core.*
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.effects.EffectExecutor
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.battlefield.LinkedExileComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.OwnerComponent
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.effects.Effect
import com.wingedsheep.sdk.scripting.effects.MoveToZoneEffect
import com.wingedsheep.sdk.scripting.effects.ReturnOneFromLinkedExileEffect
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import kotlin.reflect.KClass

/**
 * Executor for ReturnOneFromLinkedExileEffect.
 *
 * At the beginning of each player's upkeep, the active player returns one of their
 * owned exiled cards (from the source's LinkedExileComponent) to the battlefield.
 *
 * If there are multiple eligible cards, creates a SelectCardsDecision for the player.
 * If exactly one, auto-returns it. If none for this player, does nothing.
 * If no cards remain in the linked exile at all, removes the global triggered ability.
 */
class ReturnOneFromLinkedExileExecutor(
    private val executeEffect: (GameState, Effect, EffectContext) -> EffectResult,
) : EffectExecutor<ReturnOneFromLinkedExileEffect> {

    override val effectType: KClass<ReturnOneFromLinkedExileEffect> = ReturnOneFromLinkedExileEffect::class

    override fun execute(
        state: GameState,
        effect: ReturnOneFromLinkedExileEffect,
        context: EffectContext
    ): EffectResult {
        val sourceId = context.sourceId
            ?: return EffectResult.success(state)

        // Read the LinkedExileComponent from the source entity
        val sourceContainer = state.getEntity(sourceId)
            ?: return EffectResult.success(state)
        val linkedExile = sourceContainer.get<LinkedExileComponent>()
            ?: return EffectResult.success(state)

        // Find which linked cards are still in exile
        val allLinkedCards = linkedExile.exiledIds.filter { entityId ->
            state.zones.any { (zone, cards) -> zone.zoneType == Zone.EXILE && entityId in cards }
        }

        // If no cards remain in exile, remove the global triggered ability
        if (allLinkedCards.isEmpty()) {
            val newState = removeGlobalAbilityForSource(state, sourceId)
            return EffectResult.success(newState)
        }

        // The active player (whose upkeep it is) is the triggering entity
        val activePlayerId = context.triggeringEntityId
            ?: return EffectResult.success(state)

        // Find cards owned by the active player
        val playerCards = allLinkedCards.filter { entityId ->
            val container = state.getEntity(entityId)
            val ownerId = container?.get<OwnerComponent>()?.playerId
                ?: container?.get<CardComponent>()?.ownerId
            ownerId == activePlayerId
        }

        if (playerCards.isEmpty()) {
            return EffectResult.success(state)
        }

        if (playerCards.size == 1) {
            return returnCardToBattlefield(state, playerCards.first(), sourceId, executeEffect)
        }

        // Multiple eligible cards — create a decision

        val cardInfoMap = playerCards.associateWith { cardId ->
            val container = state.getEntity(cardId)
            val cardComponent = container?.get<CardComponent>()
            SearchCardInfo(
                name = cardComponent?.name ?: "Unknown",
                manaCost = cardComponent?.manaCost?.toString() ?: "",
                typeLine = cardComponent?.typeLine?.toString() ?: "",
                imageUri = null
            )
        }

        val sourceName = sourceContainer.get<CardComponent>()?.name ?: "Unknown"

        val decision = { decisionId: String -> SelectCardsDecision(
            id = decisionId,
            playerId = activePlayerId,
            prompt = "Choose a card to return to the battlefield",
            context = DecisionContext(
                sourceId = sourceId,
                sourceName = sourceName,
                phase = DecisionPhase.RESOLUTION
            ),
            options = playerCards,
            minSelections = 1,
            maxSelections = 1,
            ordered = false,
            cardInfo = cardInfoMap
        ) }

        val continuation = ReturnFromLinkedExileContinuation(
            playerId = activePlayerId,
            sourceId = sourceId,
            eligibleCards = playerCards
        )

        return EffectResult.from(state.suspendForDecision(decision, continuation))
    }

    companion object {
        /**
         * Put [cardId] onto the battlefield under its owner's control, as the ordinary move of one
         * card: it enters with its counters, tapped or attached as it should, asks its own as-enters
         * questions, and a replacement can send it elsewhere (Containment Priest).
         *
         * It is then no longer one of "those cards", even if it is exiled again (CR 400.7) or a
         * replacement exiled it from exile. One that couldn't enter at all — an Aura with nothing to
         * enchant (CR 303.4g) — is still the same exiled card, and stays in the pile.
         */
        fun returnCardToBattlefield(
            state: GameState,
            cardId: EntityId,
            sourceId: EntityId,
            executeEffect: (GameState, Effect, EffectContext) -> EffectResult,
        ): EffectResult {
            val container = state.getEntity(cardId) ?: return EffectResult.success(state)
            val ownerId = container.get<OwnerComponent>()?.playerId
                ?: container.get<CardComponent>()?.ownerId
                ?: return EffectResult.success(state)
            val exiled = state.objectRef(cardId)
            val returned = executeEffect(
                state,
                MoveToZoneEffect(target = EffectTarget.SpecificEntity(cardId), destination = Zone.BATTLEFIELD, fromZone = Zone.EXILE),
                EffectContext(sourceId = sourceId, controllerId = ownerId),
            )
            // A pause is a question asked as it enters, so it is on its way out of the pile.
            if (returned.outcome !is Outcome.Paused && exiled != null && returned.state.isCurrentObject(exiled)) return returned
            val unlinked = returned.state.updateEntity(sourceId) { source ->
                val pile = source.get<LinkedExileComponent>()
                if (pile == null) source else source.with(LinkedExileComponent(pile.exiledIds - cardId))
            }
            return returned.copy(state = dropAbilityIfPileEmpty(unlinked, sourceId))
        }

        /** Once no linked card remains in exile, the source's returning ability goes too. */
        private fun dropAbilityIfPileEmpty(state: GameState, sourceId: EntityId): GameState {
            val linkedExile = state.getEntity(sourceId)?.get<LinkedExileComponent>() ?: return state
            val remaining = linkedExile.exiledIds.filter { entityId ->
                state.zones.any { (zone, cards) -> zone.zoneType == Zone.EXILE && entityId in cards }
            }
            return if (remaining.isEmpty()) removeGlobalAbilityForSource(state, sourceId) else state
        }

        fun removeGlobalAbilityForSource(state: GameState, sourceId: EntityId): GameState {
            val filtered = state.globalGrantedTriggeredAbilities.filter { global ->
                global.sourceId != sourceId ||
                    global.ability.effect !is ReturnOneFromLinkedExileEffect
            }
            return state.copy(globalGrantedTriggeredAbilities = filtered)
        }
    }
}
