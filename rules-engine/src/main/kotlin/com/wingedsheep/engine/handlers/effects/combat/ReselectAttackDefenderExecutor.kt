package com.wingedsheep.engine.handlers.effects.combat

import com.wingedsheep.engine.core.AttackDefenderChangedEvent
import com.wingedsheep.engine.core.EffectResult
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.effects.EffectExecutor
import com.wingedsheep.engine.handlers.effects.token.EnteringAttackDefenderChooser
import com.wingedsheep.engine.mechanics.combat.AttackedPermanents
import com.wingedsheep.engine.mechanics.combat.CombatDefenders
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.combat.AttackingComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.sdk.scripting.effects.ReselectAttackDefenderEffect

/** Reselection ignores declaration costs, restrictions and requirements, like entering attacking. */
class ReselectAttackDefenderExecutor : EffectExecutor<ReselectAttackDefenderEffect> {
    override val effectType = ReselectAttackDefenderEffect::class

    override fun execute(state: GameState, effect: ReselectAttackDefenderEffect, context: EffectContext): EffectResult {
        val attacker = context.resolveTarget(effect.target, state) ?: return EffectResult.success(state)
        val entity = state.getEntity(attacker) ?: return EffectResult.success(state)
        val attack = entity.get<AttackingComponent>()
        val fixedDefender = effect.assignment ==
            com.wingedsheep.sdk.scripting.effects.AttackAssignment.JOIN_AGAINST_DEFENDING_PLAYER
        val join = fixedDefender || effect.assignment == com.wingedsheep.sdk.scripting.effects.AttackAssignment.JOIN_ATTACK
        if (attack == null && !join) return EffectResult.success(state)
        if (join && !state.projectedState.isCreature(attacker)) return EffectResult.success(state)
        val controller = state.projectedState.getController(attacker) ?: return EffectResult.success(state)
        val playersOnly = effect.assignment == com.wingedsheep.sdk.scripting.effects.AttackAssignment.RESELECT_PLAYER
        val chosenPlayer = effect.defender
        val defender = if (chosenPlayer != null) {
            listOfNotNull(context.resolvePlayerTarget(chosenPlayer, state)?.takeIf { state.areOpponents(controller, it) })
        } else if (fixedDefender) {
            listOfNotNull(context.resolvePlayerTarget(
                com.wingedsheep.sdk.scripting.targets.EffectTarget.PlayerRef(
                    com.wingedsheep.sdk.scripting.references.Player.DefendingPlayer
                ), state
            ))
        } else EnteringAttackDefenderChooser.defenders(
            state, context, controller, 1, attackedOnly = join, playersOnly = playersOnly,
        )
            ?: return EnteringAttackDefenderChooser.pause(
                state, effect, context, controller, 1, entity.get<CardComponent>()?.name ?: "this creature",
                chooserId = context.controllerId, attackedOnly = join, playersOnly = playersOnly,
            )
        val id = defender.singleOrNull() ?: return EffectResult.success(state)
        val updated = CombatDefenders.attackAt(state, id, attack?.bandId, attack?.hadToAttack == true)
        if (updated == attack) return EffectResult.success(state)
        val redirected = state.updateEntity(attacker) { it.with(updated) }
        return EffectResult.success(
            AttackedPermanents.markAttacked(redirected, id),
            listOf(AttackDefenderChangedEvent(attacker, id)),
        )
    }
}
