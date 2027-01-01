package com.wingedsheep.engine.handlers.effects.stack

import com.wingedsheep.engine.core.ChangeSpellTargetContinuation
import com.wingedsheep.engine.core.EffectResult
import com.wingedsheep.engine.handlers.DecisionHandler
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.effects.EffectExecutor
import com.wingedsheep.engine.handlers.effects.TargetResolutionUtils
import com.wingedsheep.engine.handlers.TargetFinder
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.state.components.stack.TargetsComponent
import com.wingedsheep.sdk.scripting.effects.ChangeSpellTargetEffect
import kotlin.reflect.KClass

/**
 * Executor for ChangeSpellTargetEffect.
 * "If target spell has only one target and that target is a creature,
 * change that spell's target to another creature."
 *
 * Logic:
 * 1. Get the target spell from context
 * 2. Check the spell has exactly one target and that target is a creature
 * 3. If not, the effect does nothing (the "if" condition fails)
 * 4. Find all other creatures on the battlefield as legal new targets
 * 5. Present a selection decision to Meddle's controller
 * 6. Push ChangeSpellTargetContinuation
 */
class ChangeSpellTargetExecutor(
    private val targetFinder: TargetFinder
) : EffectExecutor<ChangeSpellTargetEffect> {

    override val effectType: KClass<ChangeSpellTargetEffect> = ChangeSpellTargetEffect::class

    private val decisionHandler = DecisionHandler()
    override fun execute(
        state: GameState,
        effect: ChangeSpellTargetEffect,
        context: EffectContext
    ): EffectResult {
        // 1. Get target spell
        val targetSpell = context.targets.firstOrNull()
        if (targetSpell !is ChosenTarget.Spell) {
            return EffectResult.error(state, "No valid spell target for ChangeSpellTarget")
        }

        val spellEntity = state.getEntity(targetSpell.spellEntityId)
            ?: return EffectResult.error(state, "Spell not found on stack")

        // 2. Get the spell's targets
        val targetsComponent = spellEntity.get<TargetsComponent>()
        val spellTargets = targetsComponent?.targets ?: emptyList()

        // 3. Validate: spell must have exactly one target
        if (spellTargets.size != 1) {
            return EffectResult.success(state)
        }

        // 4. Validate: that target must be a creature on the battlefield
        val singleTarget = spellTargets.first()
        if (singleTarget !is ChosenTarget.Permanent) {
            return EffectResult.success(state)
        }

        val projected = state.projectedState

        // Check the target is a creature using projected types
        if (!projected.hasType(singleTarget.entityId, "CREATURE")) {
            return EffectResult.success(state)
        }

        // If targetMustBeSource, verify the spell's target is the source of this effect
        if (effect.targetMustBeSource && singleTarget.entityId != context.sourceId) {
            return EffectResult.success(state)
        }

        // 5. Find all other creatures on the battlefield as legal new targets
        val currentTargetId = singleTarget.entityId
        val requirement = targetsComponent?.requirementsAsRead(state, targetSpell.spellEntityId)?.singleOrNull()
        val spellController = TargetResolutionUtils.stackObjectController(state, targetSpell.spellEntityId) ?: context.controllerId
        val candidates = requirement?.let {
            targetFinder.findLegalTargets(state, it, spellController, targetSpell.spellEntityId)
        } ?: state.getBattlefield()
        val otherCreatures = candidates.filter { entityId ->
            entityId != currentTargetId && projected.isCreature(entityId)
        }

        if (otherCreatures.isEmpty()) {
            // No other creatures to redirect to
            return EffectResult.success(state)
        }

        // 6. Present selection decision to the controller
        val sourceName = context.sourceId?.let { state.getEntity(it)?.get<CardComponent>()?.name }
        val continuation = ChangeSpellTargetContinuation(
            spellEntityId = targetSpell.spellEntityId,
            sourceId = context.sourceId,
            objectReferences = context.objectReferences
        )

        val decisionResult = decisionHandler.createCardSelectionDecision(
            state = state,
            playerId = context.controllerId,
            sourceId = context.sourceId,
            sourceName = sourceName,
            prompt = "Choose a new creature target",
            options = otherCreatures,
            minSelections = 1,
            maxSelections = 1,
            useTargetingUI = true,
            answer = continuation
        )

        return EffectResult.propagatePause(
            decisionResult.state,
            decisionResult.events
        )
    }
}
