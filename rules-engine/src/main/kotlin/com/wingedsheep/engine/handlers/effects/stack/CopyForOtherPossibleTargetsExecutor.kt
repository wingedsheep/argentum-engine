package com.wingedsheep.engine.handlers.effects.stack

import com.wingedsheep.engine.handlers.effects.stack.SpellCopyTargets.asCopied
import com.wingedsheep.engine.core.CopyForPossibleTargetsContinuation
import com.wingedsheep.engine.core.DecisionContext
import com.wingedsheep.engine.core.EffectResult
import com.wingedsheep.engine.core.ExecutionResult
import com.wingedsheep.engine.core.GameEvent
import com.wingedsheep.engine.core.Outcome
import com.wingedsheep.engine.core.OrderObjectsDecision
import com.wingedsheep.engine.core.SearchCardInfo
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.core.suspendForDecision
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.PredicateContext
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.handlers.TargetFinder
import com.wingedsheep.engine.handlers.TargetingSourceType
import com.wingedsheep.engine.handlers.continuations.entityIdToChosenTarget
import com.wingedsheep.engine.handlers.effects.EffectExecutor
import com.wingedsheep.engine.handlers.effects.TargetResolutionUtils
import com.wingedsheep.engine.handlers.effects.library.KeywordActionAmountModifier
import com.wingedsheep.engine.handlers.effects.stack.SpellCopyTargets.entityId
import com.wingedsheep.engine.mechanics.stack.StackPlacement
import com.wingedsheep.engine.state.ComponentContainer
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.faceDownDisplayName
import com.wingedsheep.engine.state.components.identity.CantBeCopiedComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.PlayerComponent
import com.wingedsheep.engine.state.components.stack.ActivatedAbilityOnStackComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.state.components.stack.SpellOnStackComponent
import com.wingedsheep.engine.state.components.stack.TargetsComponent
import com.wingedsheep.engine.state.components.stack.TriggeredAbilityOnStackComponent
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.effects.CopyForOtherPossibleTargetsEffect
import com.wingedsheep.sdk.scripting.effects.CopyTargetSpellEffect
import com.wingedsheep.sdk.scripting.effects.PossibleTargetCopies
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import kotlin.reflect.KClass

/**
 * Executor for [CopyForOtherPossibleTargetsEffect] — CR 707.10d, the Zada / Mirrorwing Dragon /
 * Agrus Kos shape: copy a spell or ability once for each *other* object it could target, each copy
 * auto-assigned a distinct one of those objects.
 *
 * Unlike [CopyTargetSpellExecutor], no copy is ever retargeted by the player: the candidate set and
 * each copy's target fall out of the board. The copier only orders several copies, or makes
 * `ONE_CHOSEN`'s pick among several candidates (both below):
 *
 *  1. The effect's **copier** is the reference player throughout — it controls the copies, and the
 *     effect's `candidates` filter and each candidate's legality are evaluated relative to it. "You
 *     copy" (Zada, Agrus Kos) and "that player copies … they control" (Mirrorwing Dragon, which
 *     watches every seat) differ only in which player that is.
 *  2. A candidate must be a legal target for **every** instance of the word "target" the copied
 *     object has a target for (707.10d) — so the legal-target sets of those requirements are
 *     intersected, which also folds in hexproof, shroud, protection and per-requirement filters for
 *     free. An "up to one target" its controller left out asks nothing.
 *  3. The objects the original already targets are removed — the "each **other** …" of the card text.
 *  4. Each surviving candidate gets one copy with as many targets as the original has (707.10 — a
 *     copy keeps the choices made for it), all of them that candidate (707.10d: "if the spell or
 *     ability has more than one target, each of its targets must be the same player or object"). A
 *     modal original's per-mode targets are rewritten the same way (700.2g).
 *
 * 707.10d puts the copies on the stack in the order of their controller's choice. With two or more
 * copies the copier answers an [OrderObjectsDecision] over the copies' targets, first to resolve
 * first; a lone copy asks nothing. Copies a copy-count replacement adds go on after the ordered ones.
 *
 * With [PossibleTargetCopies.ONE_CHOSEN] (Beamsplitter Mage) the same candidate set is computed, but
 * only one copy is made: aimed at the sole candidate, or — when there are several — at the one the
 * copier picks from a board selection. Either answer resumes into [copyOnto] through
 * [CopyForPossibleTargetsContinuation].
 *
 * With `collection` set (CR 707.10e — "copy a spell or ability and specify a new target for the copy",
 * Frontline Heroism's "the copy targets that token") the candidates are further narrowed to the
 * objects in that pipeline collection; legality is the same 707.10d check, so an illegal token gets
 * no copy, and several legal ones (a token doubler) go through `ONE_CHOSEN`'s pick.
 *
 * An object flagged can't-be-copied yields no copies at all.
 */
class CopyForOtherPossibleTargetsExecutor(
    private val targetFinder: TargetFinder,
    private val predicateEvaluator: PredicateEvaluator
) : EffectExecutor<CopyForOtherPossibleTargetsEffect> {

    override val effectType: KClass<CopyForOtherPossibleTargetsEffect> =
        CopyForOtherPossibleTargetsEffect::class

    private val spellCopier = CopyTargetSpellExecutor(predicateEvaluator.amounts, targetFinder)

    override fun execute(
        state: GameState,
        effect: CopyForOtherPossibleTargetsEffect,
        context: EffectContext
    ): EffectResult {
        // "Copy that spell" names the triggering spell, which may have left the stack without
        // resolving (countered, bounced) and so become a new object (CR 400.7). The copy is then made
        // from the spell as it last existed on the stack (CR 608.2h), as for [CopyTargetSpellExecutor].
        val originalId = context.resolveTarget(effect.target)
            ?: context.objectReferences.triggering
                ?.takeIf { effect.target == EffectTarget.TriggeringEntity }
                ?.let(state::departedSpellEntity)
            ?: return EffectResult.success(state)
        val container = stackObjectOrLastKnown(state, originalId)
            ?: return EffectResult.success(state)
        if (container.has<CantBeCopiedComponent>()) return EffectResult.success(state)

        val triggered = container.get<TriggeredAbilityOnStackComponent>()
        val activated = container.get<ActivatedAbilityOnStackComponent>()
        val isAbility = triggered != null || activated != null
        if (!isAbility && !container.has<SpellOnStackComponent>()) return EffectResult.success(state)

        val copierId = TargetResolutionUtils.resolvePlayerRef(effect.copier, context, state)
            ?: return EffectResult.success(state)

        // 707.10e: a specified new target ("the copy targets that token") narrows the candidates to
        // the objects an earlier step of this resolution recorded.
        val among = effect.collection?.let { context.pipeline.storedCollections[it].orEmpty().toSet() }
        val defender = effect.otherDefender?.let { ref ->
            val player = context.resolveTarget(ref, state) ?: return EffectResult.success(state)
            val originalPlayers = container.get<TargetsComponent>()?.targets.orEmpty().mapNotNull {
                when (it) {
                    is ChosenTarget.Player -> it.playerId
                    is ChosenTarget.Permanent -> state.projectedState.getController(it.entityId)
                    else -> null
                }
            }
            if (player in originalPlayers) return EffectResult.success(state)
            player
        }
        val candidates = otherPossibleTargets(
            state, targetFinder, predicateEvaluator, originalId, effect.candidates, copierId,
            filterSourceId = context.sourceId, includePlayers = effect.includePlayers,
            differentController = effect.differentController
        ).let { all -> if (among == null) all else all.filter { it in among } }
            .let { all ->
                if (defender == null) all
                else all.filter { it == defender || state.projectedState.getController(it) == defender }
            }
        effect.storeCandidatesAs?.let { key ->
            return EffectResult(state = state, updatedCollections = mapOf(key to candidates))
        }
        if (candidates.isEmpty()) return EffectResult.success(state)

        if (candidates.size > 1) {
            val sourceName = context.sourceId?.let { state.getEntity(it)?.get<CardComponent>()?.name }
            val copiedName = if (isAbility) "that ability" else container.get<CardComponent>()?.name ?: "that spell"
            val continuation = CopyForPossibleTargetsContinuation(
                effect = effect,
                effectContext = context,
                originalId = originalId,
                copierId = copierId,
                candidates = candidates
            )
            val decisionContext = DecisionContext(sourceId = context.sourceId, sourceName = sourceName)
            return EffectResult.from(state.suspendForDecision({ decisionId ->
                when (effect.selection) {
                    PossibleTargetCopies.ONE_CHOSEN -> SelectCardsDecision(
                        id = decisionId,
                        playerId = copierId,
                        prompt = "Choose the target for the copy of $copiedName",
                        context = decisionContext,
                        options = candidates,
                        minSelections = 1,
                        maxSelections = 1,
                        useTargetingUI = true
                    )
                    // Offered in the order that stacks the copies in candidate order when confirmed
                    // unchanged.
                    PossibleTargetCopies.EACH -> OrderObjectsDecision(
                        id = decisionId,
                        playerId = copierId,
                        prompt = "Order the copies of $copiedName, shown by their targets.",
                        context = decisionContext,
                        objects = candidates.asReversed(),
                        cardInfo = candidates.associateWith { copyTargetInfo(state, it) },
                        orderingTitle = "Order Copies",
                        firstLabel = "RESOLVES FIRST",
                        lastLabel = "RESOLVES LAST"
                    )
                }
            }, continuation))
        }

        return copyOnto(state, effect, context, originalId, copierId, candidates)
    }

    /** How a copy's target is shown while ordering: a player by name, a face-down permanent by its label only. */
    private fun copyTargetInfo(state: GameState, id: EntityId): SearchCardInfo {
        val entity = state.getEntity(id)
        entity?.get<PlayerComponent>()?.let { return SearchCardInfo(name = it.name, manaCost = "", typeLine = "Player") }
        faceDownDisplayName(state, id)?.let { return SearchCardInfo(name = it, manaCost = "", typeLine = "Creature") }
        val card = entity?.get<CardComponent>()
        return SearchCardInfo(
            name = card?.name ?: "Permanent",
            manaCost = card?.manaCost?.toString() ?: "",
            typeLine = card?.typeLine?.toString() ?: "",
            imageUri = card?.imageUri
        )
    }

    /**
     * Put one copy of [originalId] on the stack per entry of [copyTargets], in that order (the last
     * resolves first), each with that object in place of every target the original has, then add any
     * copies a copy-count replacement (Twinning Staff) asks for.
     */
    fun copyOnto(
        state: GameState,
        effect: CopyForOtherPossibleTargetsEffect,
        context: EffectContext,
        originalId: EntityId,
        copierId: EntityId,
        copyTargets: List<EntityId>
    ): EffectResult {
        val container = stackObjectOrLastKnown(state, originalId) ?: return EffectResult.success(state)
        val isAbility = container.has<TriggeredAbilityOnStackComponent>() ||
            container.has<ActivatedAbilityOnStackComponent>()
        val original = container.get<TargetsComponent>() ?: return EffectResult.success(state)

        var currentState = state
        val allEvents = mutableListOf<GameEvent>()
        copyTargets.forEachIndexed { index, candidateId ->
            val copyResult = if (isAbility) {
                CopyTargetSpellOrAbilityExecutor.cloneAndPush(
                    currentState, originalId, copierId,
                    original.targets.map { copyTarget(currentState, candidateId) }, original.targetRequirements
                )
            } else {
                pushSpellCopy(currentState, container, originalId, copierId, candidateId, original, index, copyTargets.size)
            }
            if (copyResult.outcome is Outcome.Done) {
                currentState = copyResult.newState
                allEvents.addAll(copyResult.events)
            }
        }

        // "Copy it for each …" is one copy instruction, so a copy-count replacement (Twinning Staff)
        // adds copies to it. Those aren't aimed at a candidate: each is an ordinary copy of the
        // original, keeping its targets unless the copier chooses new ones.
        val additional = if (isAbility) 0 else KeywordActionAmountModifier.copySpell(
            state, copierId, originalId, copyTargets.size, predicateEvaluator
        ) - copyTargets.size
        if (additional > 0) {
            val extra = spellCopier.copySpellTimes(
                currentState, CopyTargetSpellEffect(target = effect.target), context.copy(controllerId = copierId),
                originalId, additional
            )
            return extra.copy(events = allEvents + extra.events)
        }

        return EffectResult.success(currentState, allEvents)
    }

    private fun copyTarget(state: GameState, id: EntityId): ChosenTarget =
        entityIdToChosenTarget(state, id)

    private fun pushSpellCopy(
        state: GameState,
        container: ComponentContainer,
        spellId: EntityId,
        copierId: EntityId,
        candidateId: EntityId,
        original: TargetsComponent,
        index: Int,
        total: Int
    ): ExecutionResult {
        // A modal spell keeps its chosen modes (700.2g — "the copies will have the same mode; a
        // different mode cannot be chosen"), but its targets live per-mode as well as flat. Retarget
        // both, or the copy's mode would still point at the original target.
        val copyModeTargets = container.get<SpellOnStackComponent>()?.modeTargetsOrdered
            ?.map { perMode -> perMode.map { copyTarget(state, candidateId) } }
            ?.takeIf { it.isNotEmpty() }
        return StackPlacement.putSpellCopy(
            state = state,
            sourceSpellId = spellId,
            targets = original.targets.map { copyTarget(state, candidateId) },
            targetRequirements = original.targetRequirements,
            modeTargetsOrdered = copyModeTargets,
            copyIndex = index + 1,
            copyTotal = total,
            controllerId = copierId
        )
    }

    companion object {
        /**
         * The ability on the stack, or the spell as it is on the stack or — once it left without
         * resolving — as it last existed there ([GameState.spellOrLastKnown]).
         */
        private fun stackObjectOrLastKnown(state: GameState, id: EntityId): ComponentContainer? =
            state.getEntity(id)?.takeIf {
                it.has<TriggeredAbilityOnStackComponent>() || it.has<ActivatedAbilityOnStackComponent>()
            } ?: state.spellOrLastKnown(id)

        /**
         * The CR 707.10d candidate set for copying [originalId] (a spell or an ability on the stack):
         * objects matching [candidates] — read relative to [copierId] and [filterSourceId] — that
         * are a legal target for **every** instance of the word "target" it has a target for, minus
         * what it already targets. "Mana value X or less" reads the X of the object being copied.
         * Empty when the object is gone or has no targets. Shared with the trigger-time
         * `SpellCastPredicate.CouldTargetOther` check, so an intervening "if" and the
         * resolution agree on the set.
         */
        fun otherPossibleTargets(
            state: GameState,
            targetFinder: TargetFinder,
            predicateEvaluator: PredicateEvaluator,
            originalId: EntityId,
            candidates: GameObjectFilter,
            copierId: EntityId,
            filterSourceId: EntityId?,
            includePlayers: Boolean = false,
            differentController: Boolean = false,
        ): List<EntityId> {
            val container = stackObjectOrLastKnown(state, originalId) ?: return emptyList()
            val triggered = container.get<TriggeredAbilityOnStackComponent>()
            val activated = container.get<ActivatedAbilityOnStackComponent>()
            val targetsComponent = container.get<TargetsComponent>()
            // The number of targets is a choice the copy keeps (CR 707.10), so an instance of "target"
            // nothing was chosen for asks nothing of a candidate.
            // An ability's were put in its source's words as it went on the stack.
            val recorded = targetsComponent?.targetRequirements.orEmpty()
            val requirements = SpellCopyTargets.alignedRequirements(
                if (container.has<SpellOnStackComponent>()) recorded.asCopied(state) else recorded,
                targetsComponent?.targets.orEmpty().size
            ).filter { it.count > 0 }
            // An object with no targets has nothing it "could target".
            if (requirements.isEmpty()) return emptyList()

            // Legality is judged for a copy the copier controls; the targeting source is the spell
            // itself, or the permanent an ability came from (what protection and "another target"
            // read). Protection / hexproof "from activated (or triggered) abilities" reads the kind
            // of object doing the targeting, so a copy can't be aimed past it (707.10d: "is just
            // ignored").
            val targetingSourceId = triggered?.sourceId ?: activated?.sourceId ?: originalId
            val targetingSourceType = when {
                triggered != null -> TargetingSourceType.TRIGGERED_ABILITY
                activated != null -> TargetingSourceType.ACTIVATED_ABILITY
                else -> TargetingSourceType.SPELL
            }

            // A copy has the original's X (CR 707.10), so "mana value X or less" is judged with it. The
            // finder reads an unbound X as "not announced yet" and lets everything through. A
            // spell's X can also be the life paid for it, as in [EffectContext.forSpellOnStack]. A
            // copied trigger keeps its trigger too, so "that player" is the same player.
            val spell = container.get<SpellOnStackComponent>()
            val copiedObject = triggered?.let {
                PredicateContext.fromEffectContext(EffectContext.forTriggeredAbility(it).copy(controllerId = copierId))
            } ?: PredicateContext(
                controllerId = copierId,
                sourceId = targetingSourceId,
                granterId = activated?.granterId,
                xValue = activated?.xValue ?: spell?.xValue ?: spell?.additionalCostPayXLifeAmount
            )

            // Legal for *every* instance of "target" — intersect the per-requirement legal sets,
            // keeping the first requirement's ordering so the copies go on the stack deterministically.
            var couldTarget: List<EntityId> = targetFinder.findLegalTargets(
                state, requirements.first(), controllerId = copierId, sourceId = targetingSourceId,
                targetingSourceType = targetingSourceType, pipelineContext = copiedObject
            )
            for (requirement in requirements.drop(1)) {
                if (couldTarget.isEmpty()) break
                val legal = targetFinder.findLegalTargets(
                    state, requirement, controllerId = copierId, sourceId = targetingSourceId,
                    targetingSourceType = targetingSourceType, pipelineContext = copiedObject
                ).toSet()
                couldTarget = couldTarget.filter { it in legal }
            }

            // "each other …" — drop what the original already targets.
            val alreadyTargeted = targetsComponent?.targets.orEmpty().mapTo(mutableSetOf()) { it.entityId() }

            // `candidates` is card text on the *ability's* source, so "this creature" in it is that
            // permanent (Ivy, Gleeful Spellthief: "The copy targets Ivy" is `Creature.sourceItself()`),
            // not the spell being copied — legality above still reads the targeting object.
            val predicateContext = PredicateContext(controllerId = copierId, sourceId = filterSourceId ?: targetingSourceId)
            val projected = state.projectedState
            val excludedControllers = if (differentController) alreadyTargeted.mapNotNull { projected.getController(it) } else emptyList()
            return couldTarget.filter { candidateId ->
                candidateId !in alreadyTargeted && if (candidateId in state.turnOrder) includePlayers
                // The unqualified “each other object” includes spells and cards in other
                // zones. Their legality has already been checked against the original target.
                else (candidates == GameObjectFilter.Any || candidateId in state.getBattlefield()) &&
                    (!differentController || projected.getController(candidateId) !in excludedControllers) &&
                    predicateEvaluator.matches(state, projected, candidateId, candidates, predicateContext)
            }
        }
    }
}
