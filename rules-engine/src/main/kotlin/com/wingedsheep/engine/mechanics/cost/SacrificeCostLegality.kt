package com.wingedsheep.engine.mechanics.cost

import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Whether a permanent may be sacrificed **to pay a cost of casting a spell or activating an
 * ability** (mana abilities included) — the one question every sacrifice-cost candidate pool,
 * validator and payment asks, so the answer can't drift between what is offered and what is accepted.
 *
 * Two projected flags say no:
 * - [AbilityFlag.CANT_BE_SACRIFICED] — the permanent can't be sacrificed at all, so no cost can
 *   sacrifice it either (Zurgo, Thunder's Decree's Warrior tokens during your end step).
 * - [AbilityFlag.CANT_BE_SACRIFICED_FOR_COSTS] — "Players can't sacrifice creatures to cast spells
 *   or activate abilities" (Angel of Jubilation). A cost that needs such a permanent can't be paid:
 *   "Sacrifice a creature" with only creatures, "Sacrifice this creature", emerge, casualty.
 *
 * Sacrifices a *resolving* spell or ability performs (an edict, exploit, "sacrifice it unless you
 * pay") ask only [canBeSacrificed] — they are neither casting nor activating.
 */
object SacrificeCostLegality {

    /**
     * Whether a permanent may be sacrificed **at all** — the question every sacrifice a resolving
     * spell or ability performs asks (edicts, "sacrifice N", a pipeline's sacrifice move, "sacrifice
     * it"). [AbilityFlag.CANT_BE_SACRIFICED] says no; a player told to sacrifice a permanent can't
     * choose one that can't be sacrificed, and a forced sacrifice of one simply doesn't happen.
     */
    fun canBeSacrificed(state: GameState, permanentId: EntityId, context: EffectContext? = null): Boolean =
        !state.projectedState.hasKeyword(permanentId, AbilityFlag.CANT_BE_SACRIFICED) &&
            (context == null || !protectedFromTrigger(state, permanentId, context, AbilityFlag.CANT_BE_SACRIFICED_BY_OWN_TRIGGERS))

    fun canBeExiled(state: GameState, permanentId: EntityId, context: EffectContext): Boolean =
        !protectedFromTrigger(state, permanentId, context, AbilityFlag.CANT_BE_EXILED_BY_OWN_TRIGGERS)

    private fun protectedFromTrigger(
        state: GameState, permanentId: EntityId, context: EffectContext, flag: AbilityFlag
    ): Boolean = context.resolvingTriggeredAbility != null &&
        state.projectedState.hasKeyword(permanentId, flag) &&
        state.projectedState.getController(permanentId) == (context.effectControllerId ?: context.controllerId)

    /**
     * The source permanent, if the ability resolving in [context] can sacrifice it ("sacrifice this
     * creature"): still the same object (a blinked one is new, CR 400.7), on the battlefield, under
     * the ability controller's control, and able to be sacrificed. Null otherwise. Control is read
     * from projection, not the zone it is filed under, which can still be a previous controller's.
     */
    fun sacrificeableSource(state: GameState, context: EffectContext): EntityId? =
        context.resolveTarget(EffectTarget.Self, state)?.takeIf {
            it in state.getBattlefield() &&
                state.projectedState.getController(it) == context.controllerId &&
                canBeSacrificed(state, it, context)
        }

    fun canSacrificeForCost(state: GameState, permanentId: EntityId): Boolean =
        canBeSacrificed(state, permanentId) &&
            !state.projectedState.hasKeyword(permanentId, AbilityFlag.CANT_BE_SACRIFICED_FOR_COSTS)

    /** [candidates] narrowed to the permanents a cost may sacrifice. */
    fun sacrificeableForCost(state: GameState, candidates: List<EntityId>): List<EntityId> =
        candidates.filter { canSacrificeForCost(state, it) }
}
