package com.wingedsheep.engine.mechanics.optout

import com.wingedsheep.engine.handlers.effects.library.LibrarySearchRestrictions
import com.wingedsheep.engine.legalactions.AdditionalCostData
import com.wingedsheep.engine.mechanics.cost.SacrificeCostLegality
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.battlefield.AttachedToComponent
import com.wingedsheep.engine.state.components.battlefield.GainedEnchantRestrictionComponent
import com.wingedsheep.engine.state.components.identity.faceUpCardDefinition
import com.wingedsheep.engine.state.components.player.IgnoresStaticEffectsComponent
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.PreventActivatedAbilities

/**
 * Costs and eligibility for special actions that end a continuous effect (CR 116.2c)
 * or let a player ignore one for the turn (CR 116.2d). The enumerator and handler
 * use the same eligibility checks and payment choices.
 */
object StaticEffectOptOuts {

    /**
     * The cost [playerId] may pay now to ignore [sourceId]'s static effect until end of turn, or
     * null when [sourceId] has no such effect binding them or they've already paid for it this turn.
     */
    fun ignoreCost(state: GameState, playerId: EntityId, sourceId: EntityId): ManaCost? =
        auraEndCost(state, playerId, sourceId) ?: LibrarySearchRestrictions.ignoreCost(state, playerId, sourceId)

    /** Ending a continuous effect is a special action (CR 116.2c), even if abilities are suppressed. */
    fun auraEndCost(state: GameState, playerId: EntityId, sourceId: EntityId): ManaCost? {
        val cost = state.getEntity(sourceId)?.get<GainedEnchantRestrictionComponent>()?.endCost ?: return null
        return cost.takeIf { sourceId in state.getBattlefield() && state.projectedState.getController(sourceId) == playerId }
    }

    fun ignored(state: GameState, playerId: EntityId?, sourceId: EntityId): Boolean {
        val ignored = playerId?.let { state.getEntity(it)?.get<IgnoresStaticEffectsComponent>() } ?: return false
        return state.objectRef(sourceId) in ignored.sources
    }

    /** A single cost picker on the Aura, only for the current controller of its host. */
    fun cardPayment(
        state: GameState, playerId: EntityId, sourceId: EntityId, registry: CardRegistry
    ): AdditionalCostData? {
        val source = state.getEntity(sourceId) ?: return null
        val host = source.get<AttachedToComponent>()?.targetId ?: return null
        val projected = state.projectedState
        if (sourceId !in state.getBattlefield() || projected.getController(host) != playerId ||
            projected.hasLostAllAbilities(sourceId) || ignored(state, playerId, sourceId)) return null
        val lock = source.faceUpCardDefinition(registry)?.staticAbilities?.firstOrNull {
            it is PreventActivatedAbilities && it.canIgnore
        } as? PreventActivatedAbilities ?: return null

        if (lock.maySacrificeToIgnore) {
            val sacrifices = projected.getBattlefieldControlledBy(playerId).filter {
                SacrificeCostLegality.canSacrificeForCost(state, it)
            }
            if (sacrifices.isEmpty()) return null
            return AdditionalCostData(
                description = "Sacrifice a permanent",
                costType = "SacrificePermanent",
                validSacrificeTargets = sacrifices,
            )
        }

        val count = lock.exileFromGraveyardToIgnore
        val cards = state.getGraveyard(playerId)
        if (cards.size < count) return null
        return AdditionalCostData(
            description = if (count == 1) "Exile a card from your graveyard" else "Exile $count cards from your graveyard",
            costType = "ExileFromGraveyard",
            validExileTargets = cards,
            exileMinCount = count,
            exileMaxCount = count,
        )
    }
}
