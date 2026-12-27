package com.wingedsheep.engine.handlers.effects.zones

import com.wingedsheep.engine.state.components.identity.withTextChangesOf
import com.wingedsheep.engine.state.components.identity.functioningCardDefinition
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.PredicateContext
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.FaceDownComponent
import com.wingedsheep.engine.state.components.identity.copiableCardComponent
import com.wingedsheep.engine.state.components.player.PlayerLeftGameComponent
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.scripting.CantEnterTheBattlefield
import com.wingedsheep.sdk.scripting.ConditionalStaticAbility
import com.wingedsheep.sdk.model.EntityId

/**
 * "<Cards> can't enter the battlefield" ([CantEnterTheBattlefield] — Worms of the Earth, Soulless
 * Jailer).
 *
 * Its own object rather than a private helper because the lock is global: it is owned by whichever
 * permanent prints it, not by the card being moved, so every path that puts a card onto the
 * battlefield has to ask the same question. `ZoneTransitionService.moveToZone` asks it for every
 * move; `MoveToZoneEffectExecutor` asks it early too, so a locked card never prompts for an Aura
 * host or an "as this enters" choice it will not use.
 */
object EntryLocks {

    /**
     * True if [controllerId] has left the game: an object that would be put onto the battlefield
     * under their control remains in its current zone (CR 800.4b).
     */
    fun controllerHasLeft(state: GameState, controllerId: EntityId): Boolean =
        state.getEntity(controllerId)?.has<PlayerLeftGameComponent>() == true

    /**
     * True if a permanent on the battlefield forbids [entityId] from entering the battlefield out
     * of [fromZone]. The card is matched where it is — before it moves — so its own
     * characteristics decide (a permanent card in a graveyard, a land in a library).
     *
     * A [faceDown] entry (manifest, cloak, manifest dread) is the exception: the card would enter
     * as a nameless, colorless 2/2 creature with no mana cost (CR 708.2a), so the lock is matched
     * against those characteristics instead of the card's own — manifesting any card from a
     * library while Grafdigger's Cage is out is an impossible action, per its ruling.
     */
    fun cantEnter(
        state: GameState,
        entityId: EntityId,
        fromZone: Zone,
        cardRegistry: CardRegistry,
        predicateEvaluator: PredicateEvaluator,
        faceDown: Boolean = false
    ): Boolean {
        // A move that starts on the battlefield (a same-zone instruction) isn't an entry.
        if (fromZone == Zone.BATTLEFIELD) return false
        // The entrant isn't on the battlefield, so the matchers read its base CardComponent off
        // whichever state they are handed: give them one where it already wears its face-down values.
        val probe = if (!faceDown) state else state.updateEntity(entityId) { container ->
            val faceDownCard = container.with(FaceDownComponent).copiableCardComponent()
            if (faceDownCard == null) container else container.with(faceDownCard)
        }
        // A resolving effect can leave an entry prohibition with a player. It remains
        // in force for its own duration even if its original source has gone.
        val projected = state.projectedState
        for (grant in projected.liveStaticGrants) {
            val lock = grant.ability as? CantEnterTheBattlefield ?: continue
            if (lock.fromZones?.contains(fromZone) == false) continue
            val holder = projected.getController(grant.entityId) ?: grant.controllerId ?: grant.entityId
            if (predicateEvaluator.matches(
                    probe, projected, entityId, lock.filter,
                    PredicateContext(controllerId = holder, sourceId = grant.sourceId ?: grant.entityId)
                )
            ) return true
        }
        for (sourceId in state.abilitySources()) {
            val cardDef = state.functioningCardDefinition(sourceId, cardRegistry) ?: continue
            for (ability in cardDef.script.staticAbilities.withTextChangesOf(state, sourceId)) {
                val lock = when (ability) {
                    is CantEnterTheBattlefield -> ability
                    is ConditionalStaticAbility -> {
                        val inner = ability.ability as? CantEnterTheBattlefield ?: continue
                        val controller = state.projectedState.getController(sourceId) ?: continue
                        val context = EffectContext(sourceId = sourceId, controllerId = controller)
                        if (!predicateEvaluator.conditions.evaluate(state, ability.condition, context)) continue
                        inner
                    }
                    else -> continue
                }
                if (lock.fromZones?.contains(fromZone) == false) continue
                val controller = state.projectedState.getController(sourceId) ?: continue
                if (predicateEvaluator.matches(
                        probe, state.projectedState, entityId, lock.filter,
                        PredicateContext(controllerId = controller, sourceId = sourceId)
                    )
                ) return true
            }
        }
        return false
    }
}
