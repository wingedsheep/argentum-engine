package com.wingedsheep.ai.engine

import com.wingedsheep.engine.core.ChooseOptionDecision
import com.wingedsheep.engine.core.DiceRollContinuation
import com.wingedsheep.engine.core.DiceStep
import com.wingedsheep.engine.core.Suspension
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.AbilityCost
import com.wingedsheep.sdk.scripting.DieAdjustment
import com.wingedsheep.sdk.scripting.costs.CostAtom

/** Decide from the visible roll, without predicting RNG or parsing translated labels. */
internal object DieChoices {
    fun choose(state: GameState, decision: ChooseOptionDecision, player: EntityId): Int? {
        val waiting = state.peekContinuation() as? Suspension ?: return null
        if (waiting.question.id != decision.id) return null
        val frame = waiting.answer as? DiceRollContinuation ?: return null
        return choose(frame, player, state.lifeTotal(player))
    }

    internal fun choose(frame: DiceRollContinuation, player: EntityId, life: Int): Int {
        val group = frame.groups.first()
        val options = frame.choices
        // Index zero commits the selection. Never toggle an already selected die.
        return when (frame.step) {
            DiceStep.STORED -> {
                val largest = frame.stored.groupingBy { it.value }.eachCount().maxByOrNull { it.value }?.key
                options.indexOfFirst { option ->
                    val i = option.die ?: return@indexOfFirst false
                    i !in frame.selected && frame.stored[i].value != largest
                }.coerceAtLeast(0)
            }
            DiceStep.IGNORE -> options.indices.minByOrNull { i ->
                val die = frame.dice[requireNotNull(options[i].die)]
                val score = if (frame.effect.planar) {
                    if (die.natural > 2) 0 else 1
                } else die.result
                if (group.player == player) score else -score
            } ?: 0
            DiceStep.REROLL -> options.indexOfFirst { option ->
                val i = option.die ?: return@indexOfFirst false
                i !in frame.selected && if (frame.effect.planar) frame.dice[i].natural > 2
                    else frame.dice[i].natural <= group.sides / 2
            }.coerceAtLeast(0)
            // Pay only to reach the best face of the die.
            DiceStep.ADJUST -> options.indexOfFirst { option ->
                val i = option.die ?: return@indexOfFirst false
                val ability = frame.changes[requireNotNull(option.change)].ability
                val cost = (ability.cost as? AbilityCost.Atom)?.atom
                ability.adjustment == DieAdjustment.SHIFT && !frame.effect.planar &&
                    (cost !is CostAtom.PayLife || life > 2) && option.delta > 0 &&
                    frame.dice[i].result + option.delta == group.sides
            }.coerceAtLeast(0)
            DiceStep.DRAW, DiceStep.ORDER, DiceStep.FINISH -> 0
        }
    }
}
