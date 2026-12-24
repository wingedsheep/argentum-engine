package com.wingedsheep.engine.handlers.effects.token

import com.wingedsheep.engine.core.EffectProgram
import com.wingedsheep.engine.core.EffectResult
import com.wingedsheep.engine.core.GameLimits
import com.wingedsheep.engine.core.Outcome
import com.wingedsheep.engine.handlers.DynamicAmountEvaluator
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.effects.EffectExecutor
import com.wingedsheep.engine.mechanics.layers.StaticAbilityHandler
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.state.components.identity.TokenComponent
import com.wingedsheep.sdk.scripting.effects.*
import com.wingedsheep.sdk.scripting.values.DynamicAmount
import kotlin.reflect.KClass

/** The saved snapshot is also the scope marker carried through existing resolution continuations. */
internal object TokenCreationBatch {
    const val BEFORE = "__tokenCreationBatchBefore"
    const val SOURCES = "__tokenCreationBatchSources"
    /** The player the batch was for before a controller redirect (Crafty Cutpurse). */
    const val WOULD_BE_CONTROLLER = "__tokenCreationBatchWouldBeController"
    fun sources(context: EffectContext): Set<com.wingedsheep.sdk.model.EntityId>? =
        context.pipeline.storedCollections[SOURCES]?.toSet()
    fun active(context: EffectContext): Boolean = BEFORE in context.pipeline.storedCollections

    /**
     * Who controls the delayed triggers a batch group sets up ("sacrifice it at the beginning of the
     * next end step"): the creating effect's player, even when the batch was redirected to someone
     * else — the groups themselves run under the redirected controller.
     */
    fun wouldBeController(context: EffectContext): com.wingedsheep.sdk.model.EntityId? =
        context.pipeline.storedCollections[WOULD_BE_CONTROLLER]?.singleOrNull()
}

class CreateTokenBatchExecutor(
    private val executeEffect: (GameState, Effect, EffectContext) -> EffectResult,
    private val amountEvaluator: DynamicAmountEvaluator,
    private val cardRegistry: CardRegistry,
    private val staticAbilityHandler: StaticAbilityHandler,
) : EffectExecutor<CreateTokenBatchEffect> {
    override val effectType: KClass<CreateTokenBatchEffect> = CreateTokenBatchEffect::class

    /** Read only for the would-be tokens a batch-wide substitution question tests. */
    private val creatureTokens by lazy { CreateTokenExecutor(amountEvaluator, staticAbilityHandler, cardRegistry) }
    private val predefinedTokens by lazy { CreatePredefinedTokenExecutor(cardRegistry, staticAbilityHandler, amountEvaluator) }

    override fun execute(state: GameState, effect: CreateTokenBatchEffect, context: EffectContext): EffectResult {
        if (effect.groups.isEmpty()) {
            if (!TokenCreationBatch.active(context)) return EffectResult.success(state)
            val before = context.pipeline.storedCollections.getValue(TokenCreationBatch.BEFORE).toHashSet()
            val created = state.getBattlefield().filter {
                it !in before && state.getEntity(it)?.has<TokenComponent>() == true
            }
            val (after, events) = TokenCreationReplacementHelper.applyAdditionalTokenReplacements(
                state, context.controllerId, created,
                originalTapped = created.isNotEmpty() && created.all { state.getEntity(it)?.has<TappedComponent>() == true },
                cardRegistry, staticAbilityHandler, amountEvaluator.predicates,
                eligibleSources = TokenCreationBatch.sources(context),
            )
            return EffectResult(after, events, updatedCollections = mapOf(CREATED_TOKENS to created))
        }
        check(!TokenCreationBatch.active(context)) { "Token creation batches cannot nest" }
        val wouldBeController = effect.controller?.let { context.resolvePlayerTarget(it, state) }
            ?: if (effect.controller == null) context.controllerId else return EffectResult.success(state)
        // "Created under your control instead" (Crafty Cutpurse, Gather Specimens) — before the
        // count replacements below, and the groups then run under the new controller without
        // redirecting again. A redirect's filter judges each kind of token on its own ("if a
        // creature would enter": a Treasure and a Soldier of one batch can part ways), so each group
        // is redirected; groups that end up under different players are separate creation events,
        // each run as a batch of its own.
        val redirected = effect.groups.map { group ->
            val prospective = prospectiveToken(state, group, context, wouldBeController)
            if (prospective == null) wouldBeController
            else when (val redirect = TokenCreationReplacementHelper.redirectController(
                state, wouldBeController, prospective, context, effect, amountEvaluator.predicates
            )) {
                is TokenControllerRedirect.Resolved -> redirect.controllerId
                is TokenControllerRedirect.Ask -> return redirect.result
            }
        }
        if (redirected.distinct().size > 1) {
            val parts = effect.groups.indices.groupBy { redirected[it] }.values
                .map { indices -> effect.copy(groups = indices.map { effect.groups[it] }) }
            return executeEffect(state, CompositeEffect(parts), context)
        }
        val controller = redirected.first()
        val counts = effect.groups.map {
            when (it) {
                is CreateTokenEffect -> amountEvaluator.evaluate(state, it.count, context).coerceAtLeast(0)
                is CreatePredefinedTokenEffect -> it.dynamicCount?.let { amount ->
                    amountEvaluator.evaluate(state, amount, context).coerceAtLeast(0)
                } ?: it.count.coerceAtLeast(0)
                else -> error("Unsupported token group")
            }
        }
        val baseCount = counts.fold(0) { total, count -> GameLimits.addClamped(total, count) }
        if (baseCount == 0) return EffectResult.success(state)
        val adjustedCounts = TokenCreationReplacementHelper.applyBatchCountReplacements(
            state, controller, counts, amountEvaluator.predicates,
        )
        val totalCount = GameLimits.cappedTokenCount(
            adjustedCounts.fold(0) { total, count -> GameLimits.addClamped(total, count) }, "token batch",
        )
        var capacity = totalCount
        val groups = effect.groups.mapIndexed { index, group ->
            val count = minOf(adjustedCounts[index], capacity)
            capacity -= count
            when (group) {
                is CreateTokenEffect -> group.copy(
                    count = DynamicAmount.Fixed(count),
                    dynamicPower = group.dynamicPower?.let { DynamicAmount.Fixed(amountEvaluator.evaluate(state, it, context)) },
                    dynamicToughness = group.dynamicToughness?.let { DynamicAmount.Fixed(amountEvaluator.evaluate(state, it, context)) },
                )
                is CreatePredefinedTokenEffect -> group.copy(count = count, dynamicCount = null)
                else -> error("Unsupported token group")
            }
        }
        // A batch is one creation event, so a substitution that asks (Jinnie Fay's Cats or Dogs)
        // asks once for all of it, before any group is created; every group then reads the answer.
        if (totalCount > 0) {
            for (group in groups) {
                val prospective = prospectiveToken(state, group, context, controller) ?: continue
                val lookup = TokenCreationReplacementHelper.findTokenSubstitution(
                    state, controller, prospective, amountEvaluator.predicates,
                    choices = context.pipeline.chosenValues,
                )
                if (lookup is TokenSubstitutionChoice) {
                    return TokenCreationReplacementHelper.askForSubstitution(state, lookup, effect, context, totalCount)
                }
            }
        }
        val batchContext = context.copy(controllerId = controller, pipeline = context.pipeline.copy(
            storedCollections = context.pipeline.storedCollections + mapOf(
                TokenCreationBatch.BEFORE to state.getBattlefield(),
                TokenCreationBatch.SOURCES to com.wingedsheep.engine.replacement.ActiveReplacements.all(state).map { it.sourceId }.distinct(),
                TokenCreationBatch.WOULD_BE_CONTROLLER to listOf(wouldBeController),
            ),
        ))
        val finish = CreateTokenBatchEffect(emptyList())
        // The finalizer is below a replacement decision. Both accepting the copy replacement and
        // declining it reach that same finalizer, including after serialization of a paused game.
        val pendingFinish = state.pushContinuation(EffectProgram.queued(listOf(finish), batchContext,
            origin = batchContext.programOrigin))
        val replacement = TokenCreationReplacementHelper.checkReplacement(
            pendingFinish, CompositeEffect(groups), batchContext, totalCount, controller,
            cardRegistry, staticAbilityHandler, amountEvaluator.predicates,
        )
        if (replacement != null) {
            if (replacement.outcome is Outcome.Paused) return replacement
            val (_, clean) = replacement.state.popContinuation()
            val finalized = execute(clean, finish, batchContext)
            return finalized.copy(events = replacement.events + finalized.events)
        }
        return executeEffect(state, CompositeEffect(groups + finish), batchContext)
    }

    /** The would-be token one batch group creates, as replacements judge it. */
    private fun prospectiveToken(
        state: GameState,
        group: Effect,
        context: EffectContext,
        controller: com.wingedsheep.sdk.model.EntityId,
    ) = when (group) {
        is CreateTokenEffect -> creatureTokens.identity(state, group, context).prospective(group, controller)
        is CreatePredefinedTokenEffect -> predefinedTokens.definitionAtCreation(state, group, context)
            ?.let { predefinedTokens.prospectiveToken(it, group, controller) }
        else -> null
    }
}
