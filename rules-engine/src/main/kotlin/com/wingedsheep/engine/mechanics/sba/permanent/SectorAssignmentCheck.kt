package com.wingedsheep.engine.mechanics.sba.permanent

import com.wingedsheep.engine.core.ChooseOptionDecision
import com.wingedsheep.engine.core.DecisionContext
import com.wingedsheep.engine.core.DecisionPhase
import com.wingedsheep.engine.core.ExecutionResult
import com.wingedsheep.engine.core.SectorChoiceContinuation
import com.wingedsheep.engine.core.suspendForDecision
import com.wingedsheep.engine.mechanics.layers.containsKeyword
import com.wingedsheep.engine.mechanics.sba.SbaOrder
import com.wingedsheep.engine.mechanics.sba.StateBasedActionCheck
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.stack.ActivatedAbilityOnStackComponent
import com.wingedsheep.engine.state.components.stack.TriggeredAbilityOnStackComponent
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Sector

/** CR 704.5u. Each answer repeats the check, walking controllers in two APNAP groups. */
class SectorAssignmentCheck : StateBasedActionCheck {
    override val name = "704.5u Space Sculptor"
    override val order = SbaOrder.SECTOR_ASSIGNMENT

    override fun check(state: GameState): ExecutionResult {
        val projected = state.projectedState
        val sculptor = Keyword.SPACE_SCULPTOR
        val active = projected.anyHasKeyword(sculptor)
        if (!active && state.sectors.isEmpty()) return ExecutionResult.success(state)

        // CR 702.158b. An ability on the stack keeps existing designations alive (in
        // particular after paying the last loyalty counter), but doesn't assign new ones.
        if (!active && state.stack.none { id ->
                val ability = state.getEntity(id)
                val source = ability?.get<ActivatedAbilityOnStackComponent>()?.lastKnownSourceSnapshot
                    ?: ability?.get<TriggeredAbilityOnStackComponent>()?.lastKnownSourceSnapshot
                source?.keywords?.containsKeyword(sculptor) == true
            }) {
            return ExecutionResult.success(state.copy(sectors = emptyMap()))
        }
        val live = state.sectors.filterValues { state.isCurrentObject(it.permanent) }
        val current = if (live.size == state.sectors.size) state else state.copy(sectors = live)
        if (!active) return ExecutionResult.success(current)

        val permanents = state.getBattlefield()
        val unassigned = permanents.filter { it !in live && projected.isCreature(it) }
        if (unassigned.isEmpty()) return ExecutionResult.success(current)
        val sculptors = permanents.filter { projected.hasKeyword(it, sculptor) }.mapNotNull { projected.getController(it) }
        val order = state.activePlayerId?.let { state.turnOrderStartingWith(it) } ?: state.turnOrder
        for (player in order.sortedBy { it in sculptors }) {
            val creature = unassigned.firstOrNull { projected.getController(it) == player } ?: continue
            val name = if (projected.isFaceDown(creature)) "face-down creature" else
                projected.getName(creature)?.takeIf { it.isNotBlank() } ?: "unnamed creature"
            return current.suspendForDecision(
                { decisionId -> ChooseOptionDecision(
                    id = decisionId,
                    playerId = player,
                    prompt = "Choose a sector for $name",
                    context = DecisionContext(
                        sourceId = creature,
                        sourceName = name,
                        subjectEntityId = creature,
                        phase = DecisionPhase.STATE_BASED
                    ),
                    options = Sector.entries.map { it.label }
                ) },
                SectorChoiceContinuation(creature),
                emptyList()
            )
        }
        return ExecutionResult.success(current)
    }
}
