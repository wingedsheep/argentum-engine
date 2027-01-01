package com.wingedsheep.engine.handlers.effects.library

import com.wingedsheep.engine.core.*
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.TargetFinder
import com.wingedsheep.engine.handlers.effects.combat.chooseDamageSource
import com.wingedsheep.engine.handlers.effects.combat.damageSourceChoices
import com.wingedsheep.engine.handlers.effects.combat.matches
import com.wingedsheep.sdk.scripting.targets.TargetObject
import com.wingedsheep.engine.handlers.effects.EffectExecutor
import com.wingedsheep.engine.handlers.effects.RandomTargetDraw
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.effects.SelectTargetEffect
import kotlin.reflect.KClass

/**
 * Executor for SelectTargetEffect — mid-resolution pipeline targeting.
 *
 * Finds legal targets using [TargetFinder], minus anything already in the
 * [SelectTargetEffect.excluding] collections, then:
 * - **No legal targets** → stores empty collection, pipeline continues
 * - **[SelectTargetEffect.atRandom]** → the engine picks one uniformly with the seeded RNG, no decision
 * - **Single legal target (non-optional)** → auto-selects, stores in [updatedCollections]
 * - **Multiple legal targets, or a single one the player may decline** → creates
 *   [ChooseTargetsDecision], pushes [SelectTargetPipelineContinuation], returns paused
 *
 * The requirement is single-target by construction — [createDecision] offers one slot — so a
 * requirement asking for more is rejected up front rather than turned into a decision no response
 * can satisfy.
 */
class SelectTargetPipelineExecutor(
    private val targetFinder: TargetFinder
) : EffectExecutor<SelectTargetEffect> {

    override val effectType: KClass<SelectTargetEffect> = SelectTargetEffect::class

    override fun execute(
        state: GameState,
        effect: SelectTargetEffect,
        context: EffectContext
    ): EffectResult {
        val controllerId = context.controllerId
        val sourceId = context.sourceId

        if (effect.damageSource) {
            val filter = (effect.requirement as TargetObject).filter.baseFilter
            val choices = damageSourceChoices(state, context).filter {
                it.matches(state, filter, context, targetFinder.predicateEvaluator)
            }
            if (choices.isEmpty()) {
                return EffectResult.success(state).copy(updatedCollections = mapOf(effect.storeAs to emptyList()))
            }
            return chooseDamageSource(state, context, choices, SelectTargetPipelineContinuation(
                playerId = controllerId,
                sourceId = sourceId,
                sourceName = sourceId?.let { state.getEntity(it)?.get<CardComponent>()?.name },
                objectReferences = context.objectReferences,
                storeAs = effect.storeAs,
                storedCollections = context.pipeline.storedCollections,
                damageSources = choices
            ))
        }

        // Earlier picks of the same resolution that this one must differ from ("choose a second
        // player", Gluntch) — read from the pipeline, so they survive any pause in between.
        val excluded = effect.excluding
            .flatMapTo(HashSet()) { context.pipeline.storedCollections[it].orEmpty() }

        val legalTargets = targetFinder.findLegalTargets(
            state = state,
            requirement = effect.requirement,
            controllerId = controllerId,
            sourceId = sourceId,
            // A non-targeting choice ("choose a player") isn't limited by hexproof or shroud.
            ignoreTargetingRestrictions = effect.nonTargeting,
            // Carry the resolving ability's granter so a target filter can exclude it via
            // StatePredicate.IsGrantingPermanent — e.g. Dire Blunderbuss's "an artifact other than
            // Dire Blunderbuss" (CR 201.5a). The pipeline's earlier picks are threaded too, so a
            // filter can scope to a player an earlier step chose — "a planeswalker that player
            // controls" over ControlledByReferencedPlayer(PipelineTarget) (Vial Smasher the Fierce).
            pipelineContext = com.wingedsheep.engine.handlers.PredicateContext(
                controllerId = controllerId,
                granterId = context.granterId,
                storedCollections = context.pipeline.storedCollections
            )
        ).let { found -> if (excluded.isEmpty()) found else found.filterNot { it in excluded } }

        if (legalTargets.isEmpty()) {
            // No legal targets — store empty collection, pipeline continues gracefully
            return EffectResult.success(state).copy(
                updatedCollections = mapOf(effect.storeAs to emptyList())
            )
        }

        if (effect.atRandom) {
            // "Choose … at random" — the engine draws one candidate with the game's seeded RNG;
            // no player makes this choice, so nothing is presented.
            val draw = RandomTargetDraw.draw(state, controllerId, sourceId, legalTargets)
            return EffectResult.success(draw.state, listOf(draw.event)).copy(
                updatedCollections = mapOf(effect.storeAs to listOf(draw.chosenId))
            )
        }

        if (legalTargets.size == 1 && effect.requirement.requiresExactlyOneTarget) {
            // Single mandatory legal target — auto-select
            return EffectResult.success(state).copy(
                updatedCollections = mapOf(effect.storeAs to legalTargets)
            )
        }

        // Multiple legal targets or an optional singleton — pause for player decision
        return createDecision(state, context, effect, legalTargets)
    }

    private fun createDecision(
        state: GameState,
        context: EffectContext,
        effect: SelectTargetEffect,
        legalTargets: List<EntityId>
    ): EffectResult {
        val controllerId = context.controllerId
        val sourceName = context.sourceId?.let { state.getEntity(it)?.get<CardComponent>()?.name }

        require(effect.requirement.count == 1) {
            "SelectTargetEffect offers one target slot, but ${effect.requirement.description} asks " +
                "for ${effect.requirement.count}"
        }
        val requirementInfo = TargetRequirementInfo(
            index = 0,
            // The client shows this line as the prompt; an authored prompt says what the choice is for.
            description = effect.prompt ?: effect.requirement.description,
            minTargets = effect.requirement.effectiveMinCount,
            maxTargets = 1
        )

        val decision = { decisionId: String -> ChooseTargetsDecision(
            id = decisionId,
            playerId = controllerId,
            prompt = effect.description,
            context = DecisionContext(
                sourceId = context.sourceId,
                sourceName = sourceName,
                phase = DecisionPhase.RESOLUTION
            ),
            targetRequirements = listOf(requirementInfo),
            legalTargets = mapOf(0 to legalTargets)
        ) }

        val continuation = SelectTargetPipelineContinuation(
            playerId = controllerId,
            sourceId = context.sourceId,
            objectReferences = context.objectReferences,
            sourceName = sourceName,
            storeAs = effect.storeAs,
            storedCollections = context.pipeline.storedCollections
        )

        return EffectResult.from(state.suspendForDecision(decision, continuation))
    }
}
