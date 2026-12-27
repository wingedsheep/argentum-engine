package com.wingedsheep.engine.handlers.effects.combat

import com.wingedsheep.engine.core.EffectResult
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.effects.EffectExecutor
import com.wingedsheep.engine.mechanics.layers.Layer
import com.wingedsheep.engine.mechanics.layers.SerializableModification
import com.wingedsheep.engine.mechanics.layers.addFloatingEffect
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.effects.ForceBlockEffect
import kotlin.reflect.KClass

/**
 * Executor for ForceBlockEffect.
 * "Target creature blocks this creature this combat if able."
 *
 * Creates a floating effect forcing the target to block the named attacker — the source by
 * default (Avalanche Tusker), or whichever creature `effect.attacker` resolves to for an
 * ANY-bound trigger that pins the blocker to the *triggering* attacker (Tolsimir, Midnight's
 * Light: "blocks that Wolf this combat if able").
 *
 * Unlike ProvokeExecutor, does NOT untap the target creature.
 */
class ForceBlockExecutor : EffectExecutor<ForceBlockEffect> {

    override val effectType: KClass<ForceBlockEffect> = ForceBlockEffect::class

    override fun execute(
        state: GameState,
        effect: ForceBlockEffect,
        context: EffectContext
    ): EffectResult {
        // The blocker is affected: an illegal (or gone) blocker target means the spell does nothing
        // to it (CR 608.2b) — a clean no-op, the rest of the spell still resolves.
        val targetId = context.resolveTarget(effect.target, state)
            ?: return EffectResult.success(state)

        if (!state.projectedState.isCreature(targetId)) {
            return EffectResult.success(state)
        }

        // The creature that must be blocked. Defaults to the ability's source; an ANY-bound
        // trigger can name the triggering attacker instead. It is only *referenced*, not affected,
        // so a spell target that became illegal still names it (CR 608.2b; Feral Contest: the
        // second creature still has to block the first). The referenced read keeps only a target
        // that is still the object chosen, so a creature blinked in response — same entity id
        // here, new object (CR 400.7) — names nothing and the requirement isn't created.
        val attackerId = context.resolveReferencedTarget(effect.attacker)
            ?: return EffectResult.success(state)

        // The named creature need not be attacking *yet*: an activated "blocks this creature this
        // turn if able" (Sisters of Stone Death) can resolve in the precombat main phase, and the
        // requirement then applies once the creature attacks. The block-declaration validator
        // reads the requirement per combat and ignores it while the named creature isn't
        // attacking (CR 509.1c), so a requirement created early is simply dormant, not wrong.
        if (state.getEntity(attackerId) == null) {
            return EffectResult.success(state)
        }

        // Create a floating effect forcing the target to block that attacker
        val newState = state.addFloatingEffect(
            layer = Layer.ABILITY,
            modification = SerializableModification.MustBlockSpecificAttacker(attackerId),
            affectedEntities = setOf(targetId),
            duration = Duration.EndOfTurn,
            context = context
        )

        return EffectResult.success(newState)
    }
}
