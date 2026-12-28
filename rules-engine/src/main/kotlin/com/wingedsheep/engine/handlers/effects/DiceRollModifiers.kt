package com.wingedsheep.engine.handlers.effects

import com.wingedsheep.engine.core.DieChange
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.FaceDownComponent
import com.wingedsheep.engine.state.components.identity.RoomFaceStatics
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.ModifyDieRoll
import com.wingedsheep.sdk.scripting.RollAdditionalDice
import com.wingedsheep.sdk.scripting.StaticAbility

/** Replacements and optional adjustments that apply to one roll instruction. */
internal data class DiceRollModifiers(
    val state: GameState,
    val lowest: Int,
    val ignoring: List<EntityId>,
    val changes: List<DieChange>,
) {
    companion object {
        fun gather(state: GameState, cards: CardRegistry, player: EntityId, sides: Int, planar: Boolean,
                   entering: Set<EntityId> = emptySet()): DiceRollModifiers {
            val projected = state.projectedState
            val changes = mutableListOf<DieChange>()
            val ignoring = mutableListOf<EntityId>()
            var lowest = 0
            fun read(id: EntityId, ability: StaticAbility) {
                when (ability) {
                    is RollAdditionalDice -> when {
                        ability.nextRollChosenByGrantor -> Unit
                        ability.planarOnly && planar -> repeat(ability.extraDice) { ignoring += player }
                        !ability.planarOnly && !planar -> lowest += ability.extraDice
                    }
                    is ModifyDieRoll -> if (ability.sides == null || (!planar && ability.sides == sides)) {
                        if (!ability.onceEachTurn || state.objectRef(id) !in state.usedDieModifiers) {
                            changes += DieChange(id, ability)
                        }
                    }
                    else -> Unit
                }
            }
            for (id in projected.getBattlefieldControlledBy(player)) {
                if (id in entering || projected.hasLostAllAbilities(id)) continue
                val entity = state.getEntity(id) ?: continue
                if (entity.has<FaceDownComponent>()) continue
                val card = entity.get<CardComponent>()?.let { cards.getCard(it.cardDefinitionId) } ?: continue
                RoomFaceStatics.activeStaticAbilities(state, id, entity, card).forEach { read(id, it) }
            }
            val remaining = state.grantedStaticAbilities.filterNot { grant ->
                val extra = grant.ability as? RollAdditionalDice
                if (grant.entityId == player && extra?.nextRollChosenByGrantor == true) {
                    repeat(extra.extraDice) { ignoring += grant.controllerId ?: player }
                    true
                } else {
                    if (grant.entityId !in entering && projected.getController(grant.entityId) == player &&
                        !projected.hasLostAllAbilities(grant.entityId)) read(grant.entityId, grant.ability)
                    false
                }
            }
            val next = if (remaining.size == state.grantedStaticAbilities.size) state
                else state.copy(grantedStaticAbilities = remaining)
            return DiceRollModifiers(next, lowest, ignoring, changes)
        }
    }
}
