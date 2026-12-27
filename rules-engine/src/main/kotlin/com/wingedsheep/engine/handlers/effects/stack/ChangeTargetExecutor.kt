package com.wingedsheep.engine.handlers.effects.stack

import com.wingedsheep.engine.core.ChangeSpellTargetContinuation
import com.wingedsheep.engine.core.EffectResult
import com.wingedsheep.engine.handlers.DecisionHandler
import com.wingedsheep.engine.handlers.DependentTargetSelection
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.PredicateContext
import com.wingedsheep.engine.handlers.effects.EffectExecutor
import com.wingedsheep.engine.handlers.effects.TargetResolutionUtils
import com.wingedsheep.engine.handlers.TargetFinder
import com.wingedsheep.engine.handlers.TargetingSourceType
import com.wingedsheep.engine.handlers.continuations.entityIdToChosenTarget
import com.wingedsheep.engine.mechanics.targeting.NumericTargetEquality
import com.wingedsheep.engine.state.ComponentContainer
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.identity.ControllerComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.stack.ActivatedAbilityOnStackComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.state.components.stack.SpellOnStackComponent
import com.wingedsheep.engine.state.components.stack.TargetsComponent
import com.wingedsheep.engine.state.components.stack.TriggeredAbilityOnStackComponent
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.effects.ChangeTargetEffect
import com.wingedsheep.sdk.scripting.effects.ChangedTargets
import com.wingedsheep.sdk.scripting.targets.*
import kotlin.reflect.KClass

/**
 * Executor for ChangeTargetEffect.
 * "Change the target of target spell or ability with a single target."
 *
 * Logic:
 * 1. Get the target spell/ability from context
 * 2. A fixed new target ("…to this creature") replaces one legal slot — see redirectOneToFixedTarget —
 *    or, with [ChangedTargets.ALL], every slot; otherwise the spell must have exactly one target
 *    ([ChangedTargets.ONE]), or the effect does nothing
 * 3. Find all legal new targets based on the spell/ability's target requirement
 * 4. Present a selection decision to the controller
 * 5. Push ChangeSpellTargetContinuation (reused)
 */
class ChangeTargetExecutor(
    private val targetFinder: TargetFinder
) : EffectExecutor<ChangeTargetEffect> {

    override val effectType: KClass<ChangeTargetEffect> = ChangeTargetEffect::class

    private val decisionHandler = DecisionHandler()
    override fun execute(
        state: GameState,
        effect: ChangeTargetEffect,
        context: EffectContext
    ): EffectResult {
        // 1. The spell/ability being redirected: the effect's chosen target, or one named by
        // reference (the triggering spell of a cast trigger). A named spell that already left the
        // stack has nothing to redirect.
        val spellEntityId = if (effect.spell == EffectTarget.ContextTarget(0)) {
            (context.targets.firstOrNull() as? ChosenTarget.Spell)?.spellEntityId
                ?: return EffectResult.error(state, "No valid spell/ability target for ChangeTarget")
        } else {
            context.resolveTarget(effect.spell, state)?.takeIf { it in state.stack }
                ?: return EffectResult.success(state)
        }
        val targetSpell = ChosenTarget.Spell(spellEntityId)

        val stackEntity = state.getEntity(targetSpell.spellEntityId)
            ?: return EffectResult.error(state, "Spell/ability not found on stack")

        // 2. Get the spell/ability's targets
        val targetsComponent = stackEntity.get<TargetsComponent>()
        val spellTargets = targetsComponent?.targets ?: emptyList()
        val targetRequirements = targetsComponent?.requirementsAsRead(state, spellEntityId) ?: emptyList()

        val judge = Judge(state, spellEntityId, targetRequirements, spellTargets, context.controllerId, targetFinder)

        // "…to this creature" (Hydroelectric Specimen, Spellskite, Muck Drubb): no choice of new target.
        effect.newTarget?.let { fixed ->
            val newTargetId = context.resolveTarget(fixed, state) ?: return EffectResult.success(state)
            if (effect.newTargetMustBePlayer && newTargetId !in state.turnOrder) return EffectResult.success(state)
            if (!passesNewTargetFilter(state, effect, newTargetId, context)) return EffectResult.success(state)
            if (effect.changes == ChangedTargets.ALL) {
                if (newTargetId !in judge.legalForEveryTarget()) return EffectResult.success(state)
                return replaceTargetSlots(state, spellEntityId, spellTargets.indices.toList(), newTargetId)
            }
            return redirectOneToFixedTarget(state, context, effect, newTargetId, spellTargets, judge, spellEntityId)
        }

        // A chosen new target needs exactly one current target — if not, the effect does nothing —
        // unless every target changes together.
        if (spellTargets.isEmpty() || (effect.changes == ChangedTargets.ONE && spellTargets.size != 1)) {
            return EffectResult.success(state)
        }

        // "…if that target is you" (Reflecting Mirror). Checked at resolution, so a spell whose
        // target changed hands in response is no longer redirectable.
        if (effect.onlyIfCurrentTargetIsController &&
            spellTargets.any { getTargetEntityId(it) != context.controllerId }
        ) {
            return EffectResult.success(state)
        }

        // 3. Find all legal new targets
        var legalNewTargets = judge.legalForEveryTarget()

        // "The new target must be a player" (Reflecting Mirror) — narrowed *after* the spell's own
        // requirement, so the redirect can never make an otherwise-illegal choice legal.
        if (effect.newTargetMustBePlayer) {
            legalNewTargets = legalNewTargets.filter { it in state.turnOrder }
        }
        legalNewTargets = legalNewTargets.filter { passesNewTargetFilter(state, effect, it, context) }

        if (legalNewTargets.isEmpty()) {
            // No other legal targets to redirect to
            return EffectResult.success(state)
        }

        // 4. Present selection decision to the controller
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
            prompt = "Choose a new target",
            options = legalNewTargets,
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

    /** "The new target must be a creature" (Silver Wyvern): a permanent on the battlefield (CR 109.2). */
    private fun passesNewTargetFilter(
        state: GameState, effect: ChangeTargetEffect, candidate: EntityId, context: EffectContext
    ): Boolean {
        val filter = effect.newTargetFilter ?: return true
        return candidate in state.getBattlefield() && targetFinder.predicateEvaluator.matches(
            state, state.projectedState, candidate, filter, PredicateContext.fromEffectContext(context)
        )
    }

    /**
     * Change one of the spell's targets to the fixed object [newTargetId]. CR 115.7a — a target
     * changes only to another legal target, judged by that target's own requirement from the
     * spell's controller's side; otherwise it stays as it was. A slot qualifies when [newTargetId]
     * isn't already its target, is legal for its requirement, and isn't already chosen for another
     * slot of the same instance of the word "target" (CR 115.3) — the change can't make the spell's
     * other targets illegal. With several qualifying targets, the controller chooses which one
     * changes (Spellskite's ruling); "with a single target" wordings restrict at targeting instead.
     */
    private fun redirectOneToFixedTarget(
        state: GameState,
        context: EffectContext,
        effect: ChangeTargetEffect,
        newTargetId: EntityId,
        targets: List<ChosenTarget>,
        judge: Judge,
        spellEntityId: EntityId
    ): EffectResult {
        val legalByGroup = HashMap<Int, Boolean>()
        val candidateSlots = targets.indices.filter { slot ->
            val group = judge.groupOfSlot.getOrNull(slot) ?: return@filter false
            val currentId = getTargetEntityId(targets[slot])
            currentId != newTargetId &&
                (!effect.onlyIfCurrentTargetIsController || currentId == context.controllerId) &&
                targets.indices.none { other ->
                    other != slot && judge.groupOfSlot.getOrNull(other) == group &&
                        getTargetEntityId(targets[other]) == newTargetId
                } &&
                // A requirement that reads an earlier target ("target land that player controls") is
                // judged against the spell's other targets as they stand.
                legalByGroup.getOrPut(group) { newTargetId in judge.legalTargets(group, targets) }
        }
        if (candidateSlots.isEmpty()) return EffectResult.success(state)

        val candidateIds = candidateSlots.mapNotNull { getTargetEntityId(targets[it]) }.distinct()
        if (candidateIds.size <= 1) {
            return replaceTargetSlots(state, spellEntityId, candidateSlots.take(1), newTargetId)
        }

        val sourceName = context.sourceId?.let { state.getEntity(it)?.get<CardComponent>()?.name }
        val decisionResult = decisionHandler.createCardSelectionDecision(
            state = state,
            playerId = context.controllerId,
            sourceId = context.sourceId,
            sourceName = sourceName,
            prompt = "Choose the target to change",
            options = candidateIds,
            minSelections = 1,
            maxSelections = 1,
            useTargetingUI = true,
            answer = ChangeSpellTargetContinuation(
                spellEntityId = spellEntityId,
                sourceId = context.sourceId,
                objectReferences = context.objectReferences,
                fixedNewTarget = newTargetId,
                candidateSlots = candidateSlots
            )
        )
        return EffectResult.propagatePause(decisionResult.state, decisionResult.events)
    }

    /**
     * Judges new targets for [stackObjectId] as the spell or ability itself would (CR 115.7a): by
     * its own requirements, from its controller's side, with its source, kind, X and trigger.
     */
    internal class Judge(
        private val state: GameState,
        private val stackObjectId: EntityId,
        private val requirements: List<TargetRequirement>,
        private val targets: List<ChosenTarget>,
        fallbackController: EntityId,
        private val targetFinder: TargetFinder,
        // A copy effect may test the original as it last existed, or from the copier's perspective.
        container: ComponentContainer? = state.getEntity(stackObjectId),
        targetingPlayer: EntityId? = null,
    ) {
        private val spell = container?.get<SpellOnStackComponent>()
        private val activated = container?.get<ActivatedAbilityOnStackComponent>()
        private val triggered = container?.get<TriggeredAbilityOnStackComponent>()

        private val controllerId = targetingPlayer ?: TargetResolutionUtils.stackObjectController(state, stackObjectId)
            ?: container?.get<ControllerComponent>()?.playerId
            ?: fallbackController
        private val sourceId = activated?.sourceId ?: triggered?.sourceId ?: stackObjectId
        private val xValue = activated?.xValue ?: spell?.xValue ?: spell?.additionalCostPayXLifeAmount
        private val sourceType = when {
            spell != null -> TargetingSourceType.SPELL
            activated != null -> TargetingSourceType.ACTIVATED_ABILITY
            triggered != null -> TargetingSourceType.TRIGGERED_ABILITY
            else -> TargetingSourceType.ANY
        }
        private val aligned =
            if (requirements.isEmpty()) emptyList() else SpellCopyTargets.alignedRequirements(requirements, targets.size)

        /** Which requirement — which instance of the word "target" — each target slot belongs to. */
        val groupOfSlot: List<Int> = aligned.flatMapIndexed { group, requirement -> List(requirement.count) { group } }

        private val readsEarlierTargets = DependentTargetSelection.isRequired(requirements)

        /**
         * Alternative targets for the next slot that leave a legal change for *every* later slot.
         * Several instances of "target" may name the same object. Slots within one instance may
         * not. For independent groups the pool is shared, with just one different forbidden id
         * per slot, so enough distinct choices suffice unless the last slot is stuck with itself.
         * A filter reading earlier answers or a restriction on a group needs a completion search.
         */
        fun completeChanges(chosen: List<ChosenTarget>): List<EntityId> {
            if (groupOfSlot.size != targets.size) return emptyList()
            val old = state.getEntity(stackObjectId)?.get<TargetsComponent>() ?: return emptyList()
            val fixed = targets.map { ContestedRetargetLogic.entityIdOf(it)?.takeUnless { id -> old.isDifferentObject(state, id) } }
            val checkGroups = aligned.any { req ->
                req is TargetObject && (req.sameController || req.sameOwner || req.ownerDistribution != null ||
                    req.sameNumericProperty != null || req.differentNumericProperty != null || req.sameCreatureType ||
                    req.noSharedCreatureType || req.sameCardType || req.totalAtMost != null || req.differentNames ||
                    req.differentControllers || req.onePerCardType || req.onePerColor)
            }
            val dependsOnPrefix = checkGroups || readsEarlierTargets || requirements.any { it is TargetOther }
            val independent = mutableMapOf<Int, List<EntityId>>()
            fun pool(group: Int, prefix: List<ChosenTarget>): List<EntityId> {
                val legal = if (readsEarlierTargets) legalTargets(group, prefix)
                    else independent.getOrPut(group) { legalTargets(group, emptyList()) }
                val used = prefix.indices.filter { requirements[group] is TargetOther || groupOfSlot[it] == group }
                    .mapNotNull { ContestedRetargetLogic.entityIdOf(prefix[it]) }
                // Skip whole graveyards or value groups that cannot fill the original slots.
                // Otherwise an isolated card could require trying every permutation of a large graveyard.
                val req = aligned[group]
                val compatible = if (req is TargetObject && !readsEarlierTargets)
                    NumericTargetEquality.compatibleGroups(state, legal, req, req.count) else null
                val candidates = compatible?.filter { it.containsAll(used) }?.flatten() ?: legal
                return candidates.filter { it !in used }
            }
            fun canFinish(prefix: List<ChosenTarget>): Boolean {
                if (prefix.size == targets.size) {
                    // Judge only the final set, with the original split across instances of "target".
                    // An empty retained set means a recheck with every slot newly selected.
                    return !checkGroups || targetFinder.validator.validateTargets(
                        state, prefix, aligned, controllerId,
                        sourceColors = state.projectedState.colorSetOf(sourceId),
                        sourceSubtypes = state.getEntity(sourceId)?.get<CardComponent>()?.typeLine?.subtypes
                            .orEmpty().mapTo(mutableSetOf()) { it.value },
                        sourceId = sourceId, xValue = xValue, targetingSourceType = sourceType,
                        retainedTargetIndices = emptySet(), groupCounts = aligned.map { it.count }
                    ) == null
                }
                val next = prefix.size
                if (dependsOnPrefix) {
                    return pool(groupOfSlot[next], prefix).any { id ->
                        id != fixed[next] && canFinish(prefix + entityIdToChosenTarget(state, id))
                    }
                }
                var start = next
                while (start < targets.size) {
                    val group = groupOfSlot[start]
                    val options = pool(group, prefix)
                    var end = start + 1
                    while (end < targets.size && groupOfSlot[end] == group) end++
                    if (options.size < end - start || (options.size == 1 && options.first() == fixed[start])) return false
                    start = end
                }
                return true
            }
            return pool(groupOfSlot[chosen.size], chosen).filter { id ->
                id != fixed[chosen.size] && canFinish(chosen + entityIdToChosenTarget(state, id))
            }
        }

        /** Legal targets for requirement [group] while the object's targets are [bound]. */
        fun legalTargets(group: Int, bound: List<ChosenTarget>): List<EntityId> = targetFinder.findLegalTargets(
            state, requirements[group], controllerId, sourceId,
            targetingSourceType = sourceType,
            // A copied trigger retains its original trigger and pipeline. For a spell, the
            // chosen X may be life paid as an additional cost.
            pipelineContext = triggered?.let {
                val choices = if (readsEarlierTargets) bound else emptyList()
                PredicateContext.fromEffectContext(
                    EffectContext.forTriggeredAbility(it, choices, aligned).copy(controllerId = controllerId)
                )
            } ?: PredicateContext(
                controllerId = controllerId,
                sourceId = sourceId,
                granterId = activated?.granterId,
                xValue = xValue,
                targetPlayerId = bound.firstNotNullOfOrNull { (it as? ChosenTarget.Player)?.playerId },
                targets = if (readsEarlierTargets) bound else emptyList(),
                namedTargets = if (readsEarlierTargets) EffectContext.buildNamedTargets(aligned, bound) else emptyMap(),
            )
        ).filter { it != stackObjectId } // CR 115.5: a spell or ability can't target itself.

        /**
         * The objects all of the targets could change to at once: not a current target, and legal
         * for every slot with every slot changed (CR 115.7e — only the final set is judged). One
         * instance of "target" naming several objects can't name this one twice (CR 115.3).
         */
        fun legalForEveryTarget(): List<EntityId> {
            val groups = groupOfSlot.distinct()
            if (groups.isEmpty() || groups.size != groupOfSlot.size) return emptyList()
            val current = targets.map(ContestedRetargetLogic::entityIdOf).toSet()
            val candidates = legalTargets(groups.first(), emptyList()).filter { it !in current }
            if (groups.size == 1 || candidates.isEmpty()) return candidates
            if (!readsEarlierTargets) {
                val legal = groups.drop(1).map { legalTargets(it, emptyList()).toSet() }
                return candidates.filter { id -> legal.all { id in it } }
            }
            return candidates.filter { id ->
                val bound = targets.map { entityIdToChosenTarget(state, id) }
                groups.drop(1).all { id in legalTargets(it, bound) }
            }
        }
    }

    private fun getTargetEntityId(target: ChosenTarget): EntityId? {
        return when (target) {
            is ChosenTarget.Permanent -> target.entityId
            is ChosenTarget.Player -> target.playerId
            is ChosenTarget.Card -> target.cardId
            is ChosenTarget.Spell -> target.spellEntityId
        }
    }

    companion object {
        /** Change target [slots] of [spellEntityId] to [newTargetId]. */
        fun replaceTargetSlots(state: GameState, spellEntityId: EntityId, slots: List<Int>, newTargetId: EntityId): EffectResult {
            val targets = state.getEntity(spellEntityId)?.get<TargetsComponent>()?.targets
                ?: return EffectResult.success(state)
            val newTarget = entityIdToChosenTarget(state, newTargetId)
            return StackRetargeting.replaceTargets(
                state, spellEntityId, targets.mapIndexed { slot, target -> if (slot in slots) newTarget else target }
            )
        }
    }
}
