package com.wingedsheep.engine.mechanics.combat.rules

import com.wingedsheep.engine.handlers.PredicateContext
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.mechanics.combat.CombatStaticScan
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.BlockingAssumption
import com.wingedsheep.sdk.scripting.CanBlockAsThough

/**
 * Single source of truth for the keywords a blocking rule reads off one blocker/attacker pair,
 * once [CanBlockAsThough] permissions are applied:
 * - [blockerHas] — the blocker has the keyword, or a `BlockerHas(keyword)` permission covers it for
 *   this attacker ("can block Dragons as though it had reach", Dragon Hunter; "can block creatures
 *   with shadow as though it had shadow", Heartwood Dryad).
 * - [attackerHas] — the attacker has the keyword and no `AttackerLacks(keyword)` permission covering
 *   this blocker pretends it away ("can block creatures with shadow as though they didn't have
 *   shadow", Aetherflame Wall).
 *
 * The statics are read through [CombatStaticScan] like the other declaration-time combat statics:
 * live statics on battlefield permanents (not face down, not ability-stripped, text changes
 * applied, conditions evaluated) plus runtime grants still in force. The blocker is matched by the
 * static's group filter and the attacker by its `attackers` filter, both with the holder as
 * predicate source. [blockerHas] scans only when the blocker lacks the keyword, [attackerHas] only
 * when the attacker has it; `ShadowRule` consults either only for a shadow attacker.
 *
 * Read by the engine's [FlyingRule] and [ShadowRule] and by the AI's combat math, so the blockers
 * the AI predicts agree with the ones the engine allows.
 */
object BlockAsThough {

    fun blockerHas(
        state: GameState,
        blockerId: EntityId,
        attackerId: EntityId,
        keyword: Keyword,
        cardRegistry: CardRegistry,
        predicateEvaluator: PredicateEvaluator
    ): Boolean = state.projectedState.hasKeyword(blockerId, keyword) ||
        assumed(state, blockerId, attackerId, cardRegistry, predicateEvaluator) {
            it is BlockingAssumption.BlockerHas && it.keyword == keyword
        }

    fun attackerHas(
        state: GameState,
        attackerId: EntityId,
        blockerId: EntityId,
        keyword: Keyword,
        cardRegistry: CardRegistry,
        predicateEvaluator: PredicateEvaluator
    ): Boolean = state.projectedState.hasKeyword(attackerId, keyword) &&
        !assumed(state, blockerId, attackerId, cardRegistry, predicateEvaluator) {
            it is BlockingAssumption.AttackerLacks && it.keyword == keyword
        }

    private inline fun assumed(
        state: GameState,
        blockerId: EntityId,
        attackerId: EntityId,
        cardRegistry: CardRegistry,
        predicateEvaluator: PredicateEvaluator,
        crossinline wanted: (BlockingAssumption) -> Boolean
    ): Boolean {
        val projected = state.projectedState
        val entries = CombatStaticScan.collect(state, cardRegistry, predicateEvaluator) { ability ->
            (ability as? CanBlockAsThough)?.takeIf { wanted(it.assumption) }
        }
        return entries.any { entry ->
            CombatStaticScan.covers(state, predicateEvaluator, entry.holder, entry.controller, entry.ability.filter, blockerId) &&
                predicateEvaluator.matches(
                    state, projected, attackerId, entry.ability.attackers,
                    PredicateContext(sourceId = entry.holder, controllerId = entry.controller)
                )
        }
    }
}
