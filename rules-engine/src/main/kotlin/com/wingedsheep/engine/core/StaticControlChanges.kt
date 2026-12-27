package com.wingedsheep.engine.core

import com.wingedsheep.engine.handlers.effects.permanent.control.afterControlChange
import com.wingedsheep.engine.mechanics.combat.CombatRemovalHelper
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.battlefield.SummoningSicknessComponent
import com.wingedsheep.engine.state.components.combat.AttackingComponent
import com.wingedsheep.engine.state.components.combat.BlockingComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.sdk.model.EntityId

/**
 * Publishes the control changes that static abilities cause: an Aura such as Control Magic
 * attaching, moving, changing hands or leaving. No executor carries those out, so nothing else
 * emits their [ControlChangedEvent] or does the bookkeeping the control executors do (summoning
 * sickness, CR 302.6; removal from combat, CR 506.4; the Ring-bearer designation, CR 701.54a).
 *
 * Compares projected controllers across a step of the game. Changes the step already announced
 * are left alone. Boards with no static control effect on either side cost one battlefield scan.
 */
internal object StaticControlChanges {

    fun publish(before: GameState, result: GameState, events: List<GameEvent>): Pair<GameState, List<GameEvent>> {
        if (before === result) return result to events
        val after = removeTakenCombatants(before, result)
        if (!ControlHistory.hasStaticControlEffects(before) && !ControlHistory.hasStaticControlEffects(after)) {
            return after to events
        }
        val was = before.projectedState
        val now = after.projectedState
        val announced = events.filterIsInstance<ControlChangedEvent>()
        var state = after
        val changes = mutableListOf<GameEvent>()
        for (id in after.getBattlefield()) {
            val old = was.getController(id) ?: continue
            val new = now.getController(id) ?: continue
            if (old == new) continue
            // A permanent that left and came back is a new object; nobody lost control of it.
            if (before.objectRef(id)?.let(after::isCurrentObject) != true) continue
            if (announced.any { it.permanentId == id && it.newControllerId == new }) continue
            state = afterControlChange(
                state.updateEntity(id) { it.with(SummoningSicknessComponent) }, id, new
            )
            changes += ControlChangedEvent(
                permanentId = id,
                permanentName = after.getEntity(id)?.get<CardComponent>()?.name ?: "",
                oldControllerId = old,
                newControllerId = new,
            )
        }
        return if (changes.isEmpty()) after to events else state to (events + changes)
    }

    /**
     * CR 506.4 for control that moved without an executor: an Aura, or a "for as long as" effect
     * whose condition ended. Only what was already in combat [before] is compared, so a creature
     * taken and then put into the attack stays in it.
     */
    private fun removeTakenCombatants(before: GameState, after: GameState): GameState {
        fun GameState.inCombat(id: EntityId) =
            getEntity(id)?.let { it.has<AttackingComponent>() || it.has<BlockingComponent>() } == true
        val combatants = after.getBattlefield().filter { after.inCombat(it) && before.inCombat(it) }
        if (combatants.isEmpty()) return after
        val was = before.projectedState
        val now = after.projectedState
        return combatants
            .filter { was.getController(it) != now.getController(it) }
            .fold(after) { state, id -> CombatRemovalHelper.removeFromCombat(state, id) }
    }
}
