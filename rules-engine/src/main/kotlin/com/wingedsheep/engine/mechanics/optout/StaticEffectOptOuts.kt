package com.wingedsheep.engine.mechanics.optout

import com.wingedsheep.engine.handlers.ConditionEvaluator
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.effects.library.LibrarySearchRestrictions
import com.wingedsheep.engine.mechanics.cost.SacrificeCostLegality
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.battlefield.AttachedToComponent
import com.wingedsheep.engine.state.components.battlefield.GainedEnchantRestrictionComponent
import com.wingedsheep.engine.state.components.identity.faceUpCardDefinition
import com.wingedsheep.engine.state.components.player.IgnoresStaticEffectsComponent
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.PlayersCantPlayLands
import com.wingedsheep.sdk.scripting.PreventActivatedAbilities
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Costs and eligibility for special actions that end a continuous effect (CR 116.2c)
 * or let a player ignore one for the turn (CR 116.2d). The enumerator and handler
 * use the same checks for mana payments and permanent sacrifices.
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

    /** The same condition gates both the prohibition and the option to pay it off. */
    fun landLockApplies(
        state: GameState, playerId: EntityId, sourceId: EntityId, controller: EntityId,
        lock: PlayersCantPlayLands, evaluator: ConditionEvaluator
    ): Boolean {
        val affected = when (lock.affected) {
            is Player.Each -> playerId in state.activePlayers
            is Player.You -> playerId == controller
            is Player.EachOpponent -> playerId in state.getOpponents(controller)
            else -> false
        }
        if (!affected) return false
        val condition = lock.condition ?: return true
        val context = EffectContext(
            sourceId = sourceId,
            controllerId = if (lock.conditionFromCaster) playerId else controller,
        )
        return evaluator.evaluate(state, condition, context)
    }

    fun sacrificeOptions(
        state: GameState, playerId: EntityId, sourceId: EntityId, registry: CardRegistry,
        evaluator: ConditionEvaluator
    ): List<EntityId> {
        val source = state.getEntity(sourceId) ?: return emptyList()
        val abilities = source.faceUpCardDefinition(registry)?.staticAbilities ?: return emptyList()
        if (abilities.none { ability ->
                when (ability) {
                    is PreventActivatedAbilities -> ability.maySacrificeToIgnore &&
                        source.get<AttachedToComponent>()?.targetId?.let(state.projectedState::getController) == playerId
                    is PlayersCantPlayLands -> ability.maySacrificeToIgnore &&
                        landLockApplies(state, playerId, sourceId, state.projectedState.getController(sourceId) ?: return@none false, ability, evaluator)
                    else -> false
                }
            }) return emptyList()
        if (sourceId !in state.getBattlefield() || state.projectedState.hasLostAllAbilities(sourceId) ||
            ignored(state, playerId, sourceId)) return emptyList()
        return state.projectedState.getBattlefieldControlledBy(playerId).filter {
            SacrificeCostLegality.canSacrificeForCost(state, it)
        }
    }
}
