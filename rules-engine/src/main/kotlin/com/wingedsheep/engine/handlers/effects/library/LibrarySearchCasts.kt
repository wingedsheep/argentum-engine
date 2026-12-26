package com.wingedsheep.engine.handlers.effects.library

import com.wingedsheep.engine.core.CastWhileSearchingContinuation
import com.wingedsheep.engine.core.DecisionContext
import com.wingedsheep.engine.core.DecisionPhase
import com.wingedsheep.engine.core.EffectResult
import com.wingedsheep.engine.core.EndResolutionControlContinuation
import com.wingedsheep.engine.core.Outcome
import com.wingedsheep.engine.core.ResumeSearchAfterCastContinuation
import com.wingedsheep.engine.core.SearchCardInfo
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.core.suspendForDecision
import com.wingedsheep.engine.handlers.ConditionEvaluator
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.PipelineState
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.ResolutionControl
import com.wingedsheep.engine.state.ZoneKey
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.rememberResolutionControlHands
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.MayCastSelfFromZones
import com.wingedsheep.sdk.scripting.effects.CastFromCollectionWithoutPayingCostEffect
import com.wingedsheep.sdk.scripting.effects.Effect
import com.wingedsheep.sdk.scripting.effects.GatherCardsEffect

/**
 * "While you're searching your library, you may cast this card from your library" (Panglacial Wurm,
 * [MayCastSelfFromZones.whileSearching]).
 *
 * The search gather calls [offer] before it finds anything. When the searcher can cast such a card,
 * the gather is put aside, they cast one at a time as CR 608.2g describes, and the gather then runs
 * from the start on the library as it is by then — so a card cast this way can't be found.
 *
 * @param execute the registry's re-entrant entry point.
 */
class LibrarySearchCasts(
    private val cardRegistry: CardRegistry,
    private val conditions: ConditionEvaluator,
    private val execute: (GameState, Effect, EffectContext) -> EffectResult,
) {

    /**
     * Ask [searcher] whether to cast a card of [lookedAt], the part of their library [gather] looks
     * at. Null when there is nothing to ask: no such card, none they can cast and pay for now, or
     * this search already had its offer.
     */
    fun offer(
        state: GameState,
        gather: GatherCardsEffect,
        context: EffectContext,
        searcher: EntityId,
        lookedAt: List<EntityId>,
    ): EffectResult? {
        if (alreadyOffered(context, searcher)) return null
        val options = permitted(state, searcher, lookedAt).filter { canCast(state, context, searcher, it) }
        if (options.isEmpty()) return null

        // Opposition Agent controls the searcher for the whole search, this cast included.
        val control = LibrarySearchControl.controllerOf(state, searcher, listOf(searcher))?.let { controller ->
            state.continuationStack.filterIsInstance<EndResolutionControlContinuation>().lastOrNull()
                ?.let { ResolutionControl(it.resolvingObject, searcher, controller) }
        }
        val asked = if (control == null) state else
            state.copy(resolutionControls = state.resolutionControls + control)
                .rememberResolutionControlHands(control.resolvingObject)

        // Searching is looking at the whole of it, so they see the rest before they decide.
        val rest = lookedAt - options.toSet()

        return EffectResult.from(asked.suspendForDecision(
            question = { decisionId -> SelectCardsDecision(
                id = decisionId,
                playerId = control?.controllerId ?: searcher,
                prompt = if (control == null) "While searching your library, you may cast a card from it"
                    else "You control your opponent's search. You may have them cast a card from their library, paying its costs",
                context = DecisionContext(
                    sourceId = context.sourceId,
                    sourceName = context.sourceId?.let { state.getEntity(it)?.get<CardComponent>()?.name },
                    phase = DecisionPhase.CASTING,
                ),
                options = options,
                minSelections = 0,
                maxSelections = 1,
                declineLabel = "Don't cast",
                nonSelectableOptions = rest,
                cardInfo = lookedAt.associateWith { cardInfo(state, it) },
            ) },
            answer = CastWhileSearchingContinuation(gather, context, searcher, options, control),
        ))
    }

    /** What the gather publishes so that no later step of the same search offers again. */
    fun offeredMark(
        context: EffectContext, searcher: EntityId, state: GameState, lookedAt: List<EntityId>,
    ): Map<String, List<EntityId>> =
        if (alreadyOffered(context, searcher) || permitted(state, searcher, lookedAt).isNotEmpty()) mark(searcher)
        else emptyMap()

    /** The cards of [lookedAt] whose own permission lets [playerId] cast them during this search. */
    private fun permitted(state: GameState, playerId: EntityId, lookedAt: List<EntityId>): List<EntityId> =
        lookedAt.filter { id ->
            val definition = state.getEntity(id)?.get<CardComponent>()?.let { cardRegistry.getCard(it.cardDefinitionId) }
            definition != null && definition.script.staticAbilities.any { ability ->
                ability is MayCastSelfFromZones && ability.whileSearching && ability.condition.let {
                    it == null || conditions.evaluate(state, it, EffectContext(sourceId = id, controllerId = playerId))
                }
            }
        }

    /** Tries the cast on a throwaway state, so prohibitions, taxes and payment are all judged by the cast itself. */
    private fun canCast(state: GameState, context: EffectContext, playerId: EntityId, cardId: EntityId): Boolean {
        val attempt = execute(state, CAST_ONE, castContext(context, playerId, cardId))
        return when (attempt.outcome) {
            is Outcome.Paused -> true
            is Outcome.Done -> cardId !in attempt.state.getZone(ZoneKey(playerId, Zone.LIBRARY))
            else -> false
        }
    }

    private fun cardInfo(state: GameState, cardId: EntityId): SearchCardInfo {
        val card = state.getEntity(cardId)?.get<CardComponent>()
        return SearchCardInfo(
            name = card?.name ?: "Unknown",
            manaCost = card?.manaCost?.toString() ?: "",
            typeLine = card?.typeLine?.toString() ?: "",
            imageUri = null,
            colors = if (card == null) emptyList() else state.projectedState.colorsOf(cardId).toList(),
        )
    }

    companion object {
        private const val CAST_KEY = "__castWhileSearching"

        /** One cast, for its normal costs. */
        val CAST_ONE = CastFromCollectionWithoutPayingCostEffect(from = CAST_KEY, payManaCost = true)

        /** The context [searcher] casts [cardId] in: they are the caster, whoever controls the search effect. */
        fun castContext(context: EffectContext, searcher: EntityId, cardId: EntityId): EffectContext =
            context.copy(controllerId = searcher).with(CAST_KEY to listOf(cardId))

        /** [context] for running the gather once [searcher] is done casting. */
        fun doneCasting(context: EffectContext, searcher: EntityId): EffectContext =
            context.with(PipelineState.SEARCH_CASTS_OFFERED_KEY to listOf(searcher))

        /** Give back the control [LibrarySearchCasts.offer] took. */
        fun release(state: GameState, control: ResolutionControl?): GameState =
            if (control == null) state else state.copy(resolutionControls = state.resolutionControls - control)

        private fun mark(searcher: EntityId) = mapOf(PipelineState.SEARCH_CASTS_OFFERED_KEY to listOf(searcher))

        private fun alreadyOffered(context: EffectContext, searcher: EntityId): Boolean =
            searcher in context.pipeline.storedCollections[PipelineState.SEARCH_CASTS_OFFERED_KEY].orEmpty()

        private fun EffectContext.with(entry: Pair<String, List<EntityId>>): EffectContext =
            copy(pipeline = pipeline.copy(storedCollections = pipeline.storedCollections + entry))
    }
}
