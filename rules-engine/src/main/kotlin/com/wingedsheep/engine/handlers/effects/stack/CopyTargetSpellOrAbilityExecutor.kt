package com.wingedsheep.engine.handlers.effects.stack

import com.wingedsheep.engine.core.*
import com.wingedsheep.engine.handlers.DependentTargetSelection
import com.wingedsheep.engine.handlers.DynamicAmountEvaluator
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.ObjectReferenceEnvironment
import com.wingedsheep.engine.handlers.TargetFinder
import com.wingedsheep.engine.handlers.actions.decision.completeSelection
import com.wingedsheep.engine.handlers.effects.EffectExecutor
import com.wingedsheep.engine.mechanics.stack.StackPlacement
import com.wingedsheep.engine.mechanics.targeting.withSetRestrictions
import com.wingedsheep.engine.state.ComponentContainer
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.identity.CantBeCopiedComponent
import com.wingedsheep.engine.state.components.stack.ActivatedAbilityOnStackComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.state.components.stack.TargetsComponent
import com.wingedsheep.engine.state.components.stack.TriggeredAbilityOnStackComponent
import com.wingedsheep.engine.handlers.PredicateContext
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.effects.CopyTargetSpellEffect
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.effects.CopyTargetSpellOrAbilityEffect
import com.wingedsheep.sdk.scripting.targets.TargetOther
import com.wingedsheep.sdk.scripting.targets.TargetRequirement
import kotlin.reflect.KClass

/**
 * Executor for [CopyTargetSpellOrAbilityEffect] — "copy target instant/sorcery spell, activated
 * ability, or triggered ability. You may choose new targets for the copy." (Return the Favor), plus
 * the multi-copy form "copy target activated or triggered ability you control X times" (Gogo, Master
 * of Mimicry).
 *
 * The single target requirement can resolve to any of three stack-object kinds, so this executor
 * dispatches at resolution on the chosen entity's stack component (CR 707.10 — each copy is created
 * on the stack, controlled by the copier, inheriting cast-time choices; CR 707.10c lets the copier
 * pick new targets):
 *
 *  - **Spell** (instant/sorcery, has no ability component) → delegate to [CopyTargetSpellExecutor]
 *    ([CopyTargetSpellOrAbilityEffect.copies] carries over — that executor loops copies itself).
 *  - **Activated or triggered ability** → [driveAbilityCopies] makes `copies` independent copies,
 *    pausing per copy that has targets so the copier can retarget it. A no-target ability is copied
 *    just the same (CR — Gogo can copy any ability on the stack, not only targeted ones).
 *
 * An ability tagged [CantBeCopiedComponent] ("This ability can't be copied") produces no
 * copies at all.
 */
class CopyTargetSpellOrAbilityExecutor(
    private val dynamicAmountEvaluator: DynamicAmountEvaluator,
    private val targetFinder: TargetFinder
) : EffectExecutor<CopyTargetSpellOrAbilityEffect> {

    override val effectType: KClass<CopyTargetSpellOrAbilityEffect> =
        CopyTargetSpellOrAbilityEffect::class

    private val spellExecutor = CopyTargetSpellExecutor(dynamicAmountEvaluator, targetFinder)

    override fun execute(
        state: GameState,
        effect: CopyTargetSpellOrAbilityEffect,
        context: EffectContext
    ): EffectResult {
        // "Copy that spell or ability" names the triggering object, which may have been countered
        // by now: the copies are still made from it as it last existed on the stack (CR 608.2h).
        // A departed spell is the spell executor's own fallback; a countered ability is read here.
        val departedRef = context.objectReferences.triggering
            ?.takeIf { effect.target == EffectTarget.TriggeringEntity }
        val targetId = context.resolveTarget(effect.target)
            ?: departedRef?.takeIf { state.departedSpellEntity(it) != null }?.let {
                return spellExecutor.execute(state, CopyTargetSpellEffect(effect.target, copies = effect.copies), context)
            }
            ?: departedRef?.takeIf { state.departedAbility(it) != null }?.entityId
            ?: return EffectResult.error(state, "No target spell or ability to copy")

        val container = stackObjectOrLastKnown(state, targetId)
            ?: return EffectResult.error(state, "Target spell or ability entity not found on stack")

        val isAbility = container.has<TriggeredAbilityOnStackComponent>() ||
            container.has<ActivatedAbilityOnStackComponent>()

        return when {
            isAbility -> copyAbility(
                state, targetFinder, targetId, context, dynamicAmountEvaluator.evaluate(state, effect.copies, context)
            )

            // Otherwise it's a spell on the stack (instant/sorcery). The spell executor handles
            // modal / targeted / no-target paths, the choose-new-targets prompt, and the
            // per-copy loop, so `copies` carries over unchanged.
            else -> spellExecutor.execute(
                state, CopyTargetSpellEffect(effect.target, copies = effect.copies), context
            )
        }
    }

    companion object {
        /**
         * Copy the ability at [abilityEntityId] [copies] times for [context]'s controller. An ability
         * that "can't be copied" makes no copies.
         */
        fun copyAbility(
            state: GameState,
            targetFinder: TargetFinder,
            abilityEntityId: EntityId,
            context: EffectContext,
            copies: Int = 1,
        ): EffectResult {
            if (stackObjectOrLastKnown(state, abilityEntityId)?.has<CantBeCopiedComponent>() == true) {
                return EffectResult.success(state)
            }
            return EffectResult.from(
                driveAbilityCopies(
                    state = state,
                    targetFinder = targetFinder,
                    abilityEntityId = abilityEntityId,
                    controllerId = context.controllerId,
                    copierSourceId = context.sourceId,
                    remainingCopies = copies,
                    totalCopies = copies,
                    priorEvents = emptyList()
                )
            )
        }

        /**
         * Drive the "copy this ability [remainingCopies] times" loop. Each iteration clones the
         * source ability on the stack (activated or triggered) into a fresh copy controlled by
         * [controllerId] and pushes it. When the source has targets and legal replacements exist, it
         * pauses with a [ChooseTargetsDecision] + [CopyAbilityTargetContinuation] so the copier picks
         * new targets for that copy, as many as the source has (CR 707.10c); the loop resumes for the
         * next copy from the resumer. A no-target ability, or one with no legal set of replacements,
         * is copied without a prompt (the latter inheriting the source's — possibly now-illegal —
         * targets, per CR 707.10c). Copies are pushed one at a time, so they end up above the source and resolve
         * before it.
         *
         * Called from [execute] on first entry and from the resumer after each copy's targets are
         * chosen.
         */
        fun driveAbilityCopies(
            state: GameState,
            targetFinder: TargetFinder,
            abilityEntityId: EntityId,
            controllerId: EntityId,
            copierSourceId: EntityId?,
            remainingCopies: Int,
            totalCopies: Int,
            priorEvents: List<GameEvent>
        ): ExecutionResult {
            var currentState = state
            val allEvents = priorEvents.toMutableList()
            var copiesLeft = remainingCopies

            while (copiesLeft > 0) {
                val container = stackObjectOrLastKnown(currentState, abilityEntityId)
                    ?: return ExecutionResult.success(currentState, allEvents) // source gone — stop
                val targetsComponent = container.get<TargetsComponent>()
                val originalTargets = targetsComponent?.targets.orEmpty()
                // How many targets each requirement has was chosen for the original (CR 707.10).
                val targetRequirements = SpellCopyTargets.alignedRequirements(
                    targetsComponent?.targetRequirements.orEmpty(), originalTargets.size
                ).filter { it.count > 0 }

                // No targets — clone and push directly (CR: any ability may be copied, not just
                // targeted ones).
                if (targetRequirements.isEmpty()) {
                    val push = cloneAndPush(currentState, abilityEntityId, controllerId)
                    if (push.outcome !is Outcome.Done) return push
                    currentState = push.newState
                    allEvents.addAll(push.events)
                    copiesLeft--
                    continue
                }

                // CR 707.10c: no legal set of replacements — the copy is still made,
                // inheriting the source's targets (which may be illegal, so it's removed on
                // resolution per CR 608.2b). The board doesn't change between copies, so this holds
                // for every remaining copy.
                // Otherwise pause so the copier chooses new targets for this copy.
                val sourceName = sourceNameOf(container)
                val copyNumber = totalCopies - copiesLeft + 1
                val copyLabel = if (totalCopies > 1)
                    "copy $copyNumber of $totalCopies of $sourceName's ability"
                else "copy of $sourceName's ability"
                val question = newTargetsQuestion(
                    currentState, targetFinder, container, originalTargets, targetRequirements, controllerId, copierSourceId
                )
                val decision = { decisionId: String -> ChooseTargetsDecision(
                    id = decisionId,
                    playerId = controllerId,
                    prompt = "Choose new targets for $copyLabel",
                    context = DecisionContext(
                        phase = DecisionPhase.CASTING,
                        sourceName = sourceName,
                        effectHint = "Copy of $sourceName's ability"
                    ),
                    targetRequirements = question.requirements,
                    legalTargets = question.legal
                ) }
                if (decision("").completeSelection(currentState) == null) {
                    val push = cloneAndPush(
                        currentState, abilityEntityId, controllerId,
                        originalTargets, targetRequirements
                    )
                    if (push.outcome !is Outcome.Done) return push
                    currentState = push.newState
                    allEvents.addAll(push.events)
                    copiesLeft--
                    continue
                }

                val continuation = CopyAbilityTargetContinuation(
                    abilityEntityId = abilityEntityId,
                    controllerId = controllerId,
                    copierSourceId = copierSourceId,
                    targetRequirements = targetRequirements,
                    remainingCopies = copiesLeft,
                    totalCopies = totalCopies
                )
                return currentState.suspendForDecision(decision, continuation, allEvents)
            }

            return ExecutionResult.success(currentState, allEvents)
        }

        /**
         * Clone the ability at [abilityEntityId] (activated or triggered) into a fresh copy
         * controlled by [controllerId] and push it onto the stack with [targets]. The copy inherits
         * every cast-time value (X, sacrificed/tapped permanents, modal choices) per CR 707.10. The
         * mode slices follow the new targets, and a division keeps its amounts, target for target.
         */
        fun cloneAndPush(
            state: GameState,
            abilityEntityId: EntityId,
            controllerId: EntityId,
            targets: List<ChosenTarget> = emptyList(),
            targetRequirements: List<TargetRequirement> = emptyList()
        ): ExecutionResult {
            val container = stackObjectOrLastKnown(state, abilityEntityId)
                ?: return ExecutionResult.error(state, "Ability to copy no longer on stack")

            val originalTargets = container.get<TargetsComponent>()?.targets.orEmpty()
            container.get<TriggeredAbilityOnStackComponent>()?.let { triggered ->
                val copy = CopyTargetTriggeredAbilityExecutor.cloneAbility(triggered, controllerId).copy(
                    modeTargetsOrdered = StackRetargeting.resliced(triggered.modeTargetsOrdered, targets),
                    damageDistribution = StackRetargeting.redivided(triggered.damageDistribution, originalTargets, targets)
                )
                return StackPlacement.putTriggeredAbility(state, copy, targets, targetRequirements)
            }

            val activated = container.get<ActivatedAbilityOnStackComponent>()
                ?: return ExecutionResult.error(state, "Target entity is not an ability on the stack")
            // CR 707.10: the copy inherits cast-time values and is controlled by the copier. It
            // isn't "activated", so suppress the AbilityActivatedEvent (it would re-fire "whenever
            // you activate an ability" triggers off the copy).
            val copy = activated.copy(
                controllerId = controllerId,
                modeTargetsOrdered = StackRetargeting.resliced(activated.modeTargetsOrdered, targets),
                damageDistribution = StackRetargeting.redivided(activated.damageDistribution, originalTargets, targets)
            )
            return StackPlacement.putActivatedAbility(
                state, copy, targets, targetRequirements, emitActivationEvent = false
            )
        }

        /**
         * The new-target choices for one copy. The copy takes as many targets for each of
         * [requirements] as the original had, with the same restrictions on them as a set, and a
         * division's amounts go to them in order. Legality is found from the *copier's* perspective (its source).
         */
        private fun newTargetsQuestion(
            state: GameState,
            targetFinder: TargetFinder,
            ability: ComponentContainer,
            originalTargets: List<ChosenTarget>,
            requirements: List<TargetRequirement>,
            controllerId: EntityId,
            sourceId: EntityId?,
        ): SpellCopyTargets.Prompt {
            // A copied trigger keeps its trigger (CR 707.10), so a restriction reading
            // Player.TriggeringPlayer ("another target player", The Lord of Pain) sees the same player.
            val trigger = ability.get<TriggeredAbilityOnStackComponent>()?.triggerContext
            val predicates = PredicateContext(controllerId = controllerId, sourceId = sourceId,
                triggeringEntityId = trigger?.triggeringEntityId, triggeringPlayerId = trigger?.triggeringPlayerId)
            // A slot that reads an earlier target ("target land that player controls") is offered per
            // earlier pick, as when the original was put on the stack.
            val prefixTables = if (DependentTargetSelection.isRequired(requirements) && requirements.dropLast(1).all { it.count == 1 }) {
                DependentTargetSelection.prefixTables(state, requirements, predicates, targetFinder)
            } else null
            val division = ability.get<TriggeredAbilityOnStackComponent>()?.damageDistribution
                ?: ability.get<ActivatedAbilityOnStackComponent>()?.damageDistribution
            val amounts = originalTargets.map { target -> ContestedRetargetLogic.entityIdOf(target)?.let { division?.get(it) } }

            val legal = mutableMapOf<Int, List<EntityId>>()
            var slot = 0
            val infos = requirements.mapIndexed { index, requirement ->
                val choices = prefixTables?.get(index)?.values?.flatten()?.distinct()
                    ?: targetFinder.findLegalTargets(state, requirement, controllerId, sourceId,
                        triggeringEntityId = trigger?.triggeringEntityId, pipelineContext = trigger?.let { predicates })
                legal[index] = choices
                val shares = amounts.subList(slot, slot + requirement.count).filterNotNull()
                slot += requirement.count
                TargetRequirementInfo(
                    index = index,
                    description = if (shares.isEmpty()) requirement.description
                        else "${requirement.description} (in order: ${shares.joinToString()})",
                    minTargets = requirement.count,
                    maxTargets = requirement.count,
                    mustDifferFromEarlier = requirement is TargetOther,
                    legalTargetsByPrefix = prefixTables?.get(index)?.takeIf { index > 0 },
                ).withSetRestrictions(state, requirement, choices, targetFinder.predicateEvaluator.amounts) {
                    targetContext(ability, controllerId)
                }.let {
                    // "For each opponent" counts who has a candidate now; the copy keeps the original's count.
                    it.copy(minTargets = requirement.count, maxTargets = minOf(it.maxTargets, requirement.count))
                }
            }
            return SpellCopyTargets.Prompt(infos, legal)
        }

        /**
         * What an amount in a target restriction ("total mana value X or less") reads for a copy of
         * [ability] controlled by [controllerId]: the original's X, trigger and source (CR 707.10).
         */
        private fun targetContext(ability: ComponentContainer, controllerId: EntityId): EffectContext {
            ability.get<TriggeredAbilityOnStackComponent>()?.let {
                return EffectContext.forTriggeredAbility(it.copy(controllerId = controllerId))
            }
            val activated = ability.get<ActivatedAbilityOnStackComponent>()
            return EffectContext(
                sourceId = activated?.sourceId,
                controllerId = controllerId,
                xValue = activated?.xValue,
                sourceBattlefieldTimestamp = activated?.sourceBattlefieldTimestamp,
                objectReferences = activated?.objectReferences ?: ObjectReferenceEnvironment(),
                lastKnownSourceSnapshot = activated?.lastKnownSourceSnapshot,
            )
        }

        /** The ability on the stack, or — once it was countered — as it last existed there. */
        private fun stackObjectOrLastKnown(state: GameState, entityId: EntityId): ComponentContainer? =
            state.getEntity(entityId) ?: state.departedAbilities[entityId]?.ability

        private fun sourceNameOf(container: ComponentContainer): String =
            container.get<TriggeredAbilityOnStackComponent>()?.sourceName
                ?: container.get<ActivatedAbilityOnStackComponent>()?.sourceName
                ?: "ability"
    }
}
