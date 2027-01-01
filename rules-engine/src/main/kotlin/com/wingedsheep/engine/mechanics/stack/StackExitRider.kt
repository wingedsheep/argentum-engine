package com.wingedsheep.engine.mechanics.stack

import com.wingedsheep.engine.core.AlternativeCostType
import com.wingedsheep.engine.core.ZoneChangeEvent
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.ComponentContainer
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.ZoneKey
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.TextReplacementComponent
import com.wingedsheep.engine.state.components.stack.TargetsComponent
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.engine.state.components.identity.AfterResolveDestinationComponent
import com.wingedsheep.engine.state.components.stack.SpellOnStackComponent
import com.wingedsheep.sdk.core.Zone

/**
 * "Exile this card instead of putting it anywhere else any time it would leave the stack" — the
 * stack-side clause shared by flashback (CR 702.34a), aftermath (CR 702.127a), jump-start
 * (CR 702.133a) and beam me up. Every stack exit that isn't a resolution or a counter (those already honour the
 * graveyard-bound [AfterResolveDestinationComponent]) asks here before moving a spell: a bounce to
 * its owner's hand, a put-into-library, a generic zone move off the stack.
 */
object StackExitRider {

    /**
     * The zone [container]'s spell must go to instead of wherever it was headed as it leaves the
     * stack, or null when nothing overrides the move. Either an [AfterResolveDestinationComponent]
     * armed for [AfterResolveDestinationComponent.everyStackExit] (aftermath, a granted jump-start),
     * or a spell cast from the graveyard by paying its flashback, harmonize or beam me up cost.
     */
    fun overrideZone(container: ComponentContainer): Zone? {
        container.get<AfterResolveDestinationComponent>()?.takeIf { it.everyStackExit }?.let { return it.zone }
        val spell = container.get<SpellOnStackComponent>() ?: return null
        return Zone.EXILE.takeIf { paidGraveyardExileCost(spell) }
    }

    /**
     * Whether [spell] was cast from a graveyard by paying a cost that exiles it on every stack exit
     * (flashback, harmonize, beam me up). The cost recorded on the spell decides, not the card's current
     * abilities, so a conditional flashback whose condition lapsed still exiles (Viral Spawning).
     */
    fun paidGraveyardExileCost(spell: SpellOnStackComponent): Boolean =
        spell.castFromZone == Zone.GRAVEYARD &&
            (spell.alternativeCost == AlternativeCostType.FLASHBACK ||
                spell.alternativeCost == AlternativeCostType.HARMONIZE ||
                spell.alternativeCost == AlternativeCostType.BEAM_ME_UP)

    /**
     * Where a spell being put into its owner's [wanted] hand or library really goes: the exile its
     * cost calls for ([overrideZone]), or the command zone if it is a commander whose owner says so
     * (CR 903.9b). The returned state has that question on record while it is still unasked.
     */
    fun exitZone(state: GameState, spellId: EntityId, container: ComponentContainer, wanted: Zone): Pair<GameState, Zone> =
        overrideZone(container)?.let { state to it }
            ?: com.wingedsheep.engine.replacement.CommanderReplacement.destination(state, spellId, Zone.STACK, wanted)

    /**
     * Move [spellId] off the stack into its owner's [zone] as the rider directs — the shared move
     * for exits that would otherwise put the spell somewhere positional (a chosen library slot), so
     * they skip that placement entirely. Returns null when [spellId] is no longer on the stack.
     */
    fun moveOffStack(state: GameState, spellId: EntityId, ownerId: EntityId, zone: Zone, cardRegistry: CardRegistry): Pair<GameState, ZoneChangeEvent>? {
        if (spellId !in state.stack) return null
        val name = state.getEntity(spellId)?.get<CardComponent>()?.name ?: "Unknown"
        var newState = com.wingedsheep.engine.mechanics.CastCharacteristics.end(state.removeFromStack(spellId), spellId)
        newState = newState.updateEntity(spellId) { c ->
            // The rider is spent once the card is off the stack, so a later cast from exile starts clean.
            c.without<SpellOnStackComponent>()
                .without<TextReplacementComponent>()
                .without<TargetsComponent>()
                .without<AfterResolveDestinationComponent>()
        }
        newState = newState.addToZone(ZoneKey(ownerId, zone), spellId)
        newState = com.wingedsheep.engine.handlers.effects.ZoneTransitionService
            .recordArrival(newState, spellId, ownerId, Zone.STACK, zone, cardRegistry)
        return newState to ZoneChangeEvent(
            spellId, name, Zone.STACK, zone, ownerId,
            oldObject = state.objectRef(spellId),
            newObject = newState.objectRef(spellId)
        )
    }
}
