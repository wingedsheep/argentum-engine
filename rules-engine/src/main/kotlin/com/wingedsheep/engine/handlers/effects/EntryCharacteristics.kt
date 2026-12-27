package com.wingedsheep.engine.handlers.effects

import com.wingedsheep.engine.handlers.PredicateContext
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.handlers.effects.copy.EffectCopyEntry
import com.wingedsheep.engine.handlers.effects.copy.EntryCopyChoice
import com.wingedsheep.engine.handlers.effects.copy.GrantedEntryCopy
import com.wingedsheep.engine.handlers.effects.zones.CharacteristicsEntry
import com.wingedsheep.engine.mechanics.layers.ContinuousEffectSourceComponent
import com.wingedsheep.engine.mechanics.layers.Modification
import com.wingedsheep.engine.mechanics.layers.StaticAbilityHandler
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.ZoneKey
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.ControllerComponent
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.effects.EntersWithCharacteristics

/**
 * An object's characteristics as it would exist on the battlefield — what a replacement effect on
 * its entry judges it by (CR 614.12). Containment Priest's "if a nontoken creature would enter"
 * exiles an artifact that March of the Machines would make a creature, but not a Heliod whose
 * devotion is too low for it to be one, nor a Phyrexian Metamorph entering as a copy of a
 * noncreature artifact.
 *
 * Read off a scratch state with the object placed on the battlefield under [controllerId], its own
 * static abilities installed and any entry copy applied, then projected — so the layer system answers
 * it exactly as it will once the object is there. Callers pass it lazily: only a battlefield-entry
 * replacement that filters on card type ever asks.
 */
object EntryCharacteristics {

    fun wouldBeCreature(
        state: GameState,
        entityId: EntityId,
        controllerId: EntityId?,
        entryCopy: EntryCopyChoice?,
        faceDown: Boolean,
        cardRegistry: CardRegistry,
        predicateEvaluator: PredicateEvaluator,
        entersWith: EntersWithCharacteristics? = null,
    ): Boolean {
        // A face-down permanent is a 2/2 creature with no other characteristics (CR 708.2a).
        if (faceDown) return true
        return projectedAsEntering(state, entityId, controllerId, entryCopy, cardRegistry, predicateEvaluator, entersWith)
            ?.isCreature(entityId) == true
    }

    /**
     * The projection of [entityId] as it would exist on the battlefield — the scratch state
     * [wouldBeCreature] judges by, for a caller that reads more than the creature type off it
     * (Sunburst reads both whether it is a creature and whether it still has the keyword).
     * Null when the object or its controller can't be found.
     */
    fun projectedAsEntering(
        state: GameState,
        entityId: EntityId,
        controllerId: EntityId?,
        entryCopy: EntryCopyChoice?,
        cardRegistry: CardRegistry,
        predicateEvaluator: PredicateEvaluator,
        entersWith: EntersWithCharacteristics? = null,
    ): com.wingedsheep.engine.mechanics.layers.ProjectedState? {
        val choice = GrantedEntryCopy.find(state, entityId, predicateEvaluator, controllerId)?.chosen(entryCopy) ?: entryCopy
        val scratch = choice?.takeIf { it.copiedCard != null }
            ?.let { EffectCopyEntry.apply(state, entityId, it, cardRegistry) } ?: state
        val container = scratch.getEntity(entityId) ?: return null
        val controller = controllerId
            ?: container.get<ControllerComponent>()?.playerId
            ?: container.get<CardComponent>()?.ownerId
            ?: return null
        return asEntering(scratch, entityId, controller, cardRegistry, predicateEvaluator, entersWith).projectedState
    }

    /**
     * A scratch [state] in which [entityId], as it is now (any entry copy already applied), has
     * entered under [controllerId]: standing on the battlefield, its own static abilities installed,
     * the effect's [entersWith] rider and the printed "enters as" replacements applied. Read-only.
     */
    fun asEntering(
        state: GameState,
        entityId: EntityId,
        controllerId: EntityId,
        cardRegistry: CardRegistry,
        predicateEvaluator: PredicateEvaluator,
        entersWith: EntersWithCharacteristics? = null,
    ): GameState {
        val statics = StaticAbilityHandler(cardRegistry)
        var scratch = standingOnBattlefield(state, entityId, controllerId)
            .updateEntity(entityId) { statics.addContinuousEffectComponent(it.with(ControllerComponent(controllerId))) }
        // The effect's own "enters as a … creature" rider (Dance of the Manse) is part of how it enters.
        if (entersWith != null && riderApplies(state, entityId, controllerId, entersWith, cardRegistry, predicateEvaluator)) {
            scratch = CharacteristicsEntry.apply(scratch, entityId, controllerId, entersWith)
        }
        // So are the printed "enters as a … in addition to its other types" replacements (EntersAs).
        return EntersWithReplacements.applyEntersAsToScratch(scratch, entityId, controllerId, cardRegistry, predicateEvaluator)
    }

    /**
     * Whether [entersWith]'s `onlyIf` lets it apply to [entityId] entering under [controllerId] —
     * "if it's a creature, it's a Zombie …" (Lim-Dûl the Necromancer) — read off the entrant without
     * the rider. The previews and the real entry both ask here, so they can't disagree. Ungated
     * riders cost nothing.
     */
    fun riderApplies(
        state: GameState,
        entityId: EntityId,
        controllerId: EntityId,
        entersWith: EntersWithCharacteristics,
        cardRegistry: CardRegistry,
        predicateEvaluator: PredicateEvaluator,
    ): Boolean {
        val gate = entersWith.onlyIf ?: return true
        val entered = asEntering(state, entityId, controllerId, cardRegistry, predicateEvaluator)
        return predicateEvaluator.matches(
            entered, entered.projectedState, entityId, gate,
            PredicateContext(controllerId = controllerId, sourceId = entityId)
        )
    }

    /**
     * A scratch [state] in which [entityId], as it is now, stands on the battlefield under
     * [controllerId]. Read-only: for judging an entrant the entry hasn't placed yet.
     */
    fun standingOnBattlefield(state: GameState, entityId: EntityId, controllerId: EntityId): GameState {
        val detached = state.logicalZone(entityId)?.let { state.removeFromZone(it, entityId) } ?: state
        return detached.addToZone(ZoneKey(controllerId, Zone.BATTLEFIELD), entityId)
    }

    /**
     * Whether [entityId] would have lost all its abilities as it exists on the battlefield — so its
     * own "enters tapped" and other entry replacements never apply (CR 614.12; Blood Sun's and Blood
     * Moon's rulings). Only a battlefield static that removes abilities can do that to an object
     * that isn't there yet (a floating effect's affected set is locked before it arrives), so the
     * scratch projection is built only when one exists.
     */
    fun wouldLoseAllAbilities(
        state: GameState,
        entityId: EntityId,
        controllerId: EntityId?,
        cardRegistry: CardRegistry,
        predicateEvaluator: PredicateEvaluator,
        entryCopy: EntryCopyChoice? = null,
    ): Boolean {
        val anyRemover = state.getBattlefield().any { id ->
            state.getEntity(id)?.get<ContinuousEffectSourceComponent>()?.effects
                ?.any { it.modification is Modification.RemoveAllAbilities } == true
        }
        if (!anyRemover) return false
        return projectedAsEntering(state, entityId, controllerId, entryCopy, cardRegistry, predicateEvaluator)
            ?.hasLostAllAbilities(entityId) == true
    }
}
