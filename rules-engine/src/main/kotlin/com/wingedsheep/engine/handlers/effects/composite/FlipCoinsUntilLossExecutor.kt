package com.wingedsheep.engine.handlers.effects.composite

import com.wingedsheep.engine.core.suspendForDecision
import com.wingedsheep.engine.core.CoinFlipChoiceContinuation
import com.wingedsheep.engine.core.DecisionPhase
import com.wingedsheep.engine.core.EffectResult
import com.wingedsheep.engine.core.FlipCoinsUntilLossContinuation
import com.wingedsheep.engine.core.GameEvent
import com.wingedsheep.engine.core.GameLimits
import com.wingedsheep.engine.handlers.DecisionHandler
import com.wingedsheep.engine.handlers.DynamicAmountEvaluator
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.effects.CoinFlipService
import com.wingedsheep.engine.handlers.effects.EffectExecutor
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.effects.FlipCoinsUntilLossEffect
import com.wingedsheep.sdk.scripting.values.DynamicAmount
import kotlin.reflect.KClass

/**
 * Executor for [FlipCoinsUntilLossEffect] — "flip a coin until you lose a flip or choose to stop
 * flipping", tallying the flips won (Fiery Gambit).
 *
 * In the optional form (`mayStop = true`) one call flips exactly **one** coin: a lost flip finishes
 * the run synchronously, and a won flip pauses on "flip again?". The mandatory form
 * (`mayStop = false`, Mirror March) has no question to ask, so a won flip is followed by the next
 * flip in the same call, stopping at the declared limit or the engine backstop. Every later optional flip arrives through
 * [FlipCoinsUntilLossContinuation] on the resume path, and the running tally rides *in that frame* —
 * not in the pipeline. That is deliberate: pipeline `storedNumbers` only reach a consumer when they
 * are published on the finishing result, so a tally threaded through the pipeline would be lost on
 * each pause and the card would behave differently depending on whether a prompt happened to be
 * raised. The tally is therefore published exactly once, when the run ends.
 *
 * Flip → check → ask is the order the card's own ruling demands ("after each flip, you choose whether
 * to continue flipping"): the choice only ever follows a *won* flip, because a lost flip has already
 * ended the run and there is nothing left to decide.
 *
 * This run has **two** pause points, and they must not be confused. The coin itself can pause under a
 * [com.wingedsheep.sdk.scripting.FlipAdditionalCoins] replacement (Krark's Thumb: "which of these two
 * do you keep?", a [CoinFlipChoiceContinuation]), and only once that coin has settled does the
 * "flip again?" question arise. The tally therefore has to survive the *first* pause too, which is
 * why [CoinFlipChoiceContinuation.winsSoFar] exists.
 *
 * Unlike [FlipCoinsExecutor], each coin here is its own flip event: [CoinFlipService] is called once
 * per coin, so a "the first time you flip one or more coins each turn" replacement (Edgar, King of
 * Figaro) applies to the first coin only and the rest are honest flips.
 */
class FlipCoinsUntilLossExecutor(
    private val cardRegistry: CardRegistry,
    private val amountEvaluator: DynamicAmountEvaluator,
    private val decisionHandler: DecisionHandler = DecisionHandler()
) : EffectExecutor<FlipCoinsUntilLossEffect> {

    override val effectType: KClass<FlipCoinsUntilLossEffect> = FlipCoinsUntilLossEffect::class

    override fun execute(
        state: GameState,
        effect: FlipCoinsUntilLossEffect,
        context: EffectContext
    ): EffectResult {
        // Freeze the limit before flips change the game. A replacement-choice frame carries
        // this same effect, and the optional "flip again?" frame carries the frozen number.
        val limit = effect.maxFlips?.let { amountEvaluator.evaluate(state, it, context) }
        if (limit != null && limit <= 0) return finish(state, effect.storeWinsAs, 0, emptyList())
        return advance(
            state = state,
            effect = if (limit == null) effect else effect.copy(maxFlips = DynamicAmount.Fixed(limit)),
            context = context,
            winsSoFar = 0,
            cardRegistry = cardRegistry,
            decisionHandler = decisionHandler,
            priorEvents = emptyList()
        )
    }

    companion object {

        /**
         * Advance to the next decision or the end of this run. [settledFlip] is the result kept
         * after a replacement choice. Mandatory runs use a loop so a large chosen number and a
         * forced-win replacement cannot exhaust the stack or copy prior events for each flip.
         */
        fun advance(
            state: GameState,
            effect: FlipCoinsUntilLossEffect,
            context: EffectContext,
            winsSoFar: Int,
            cardRegistry: CardRegistry,
            decisionHandler: DecisionHandler,
            priorEvents: List<GameEvent>,
            settledFlip: Boolean? = null
        ): EffectResult {
            var current = state
            val events = priorEvents.toMutableList()
            var wins = winsSoFar
            var kept = settledFlip
            val limit = (effect.maxFlips as? DynamicAmount.Fixed)?.amount
            val backstop = if (limit == null) GameLimits.MAX_COIN_FLIPS_PER_EFFECT else GameLimits.MAX_REPEAT_ITERATIONS
            while (true) {
                val won = kept ?: when (val flip = CoinFlipService.flip(
                    current, context.controllerId, 1, context.sourceId, cardRegistry, hasWinner = true
                )) {
                    is CoinFlipService.Resolution.NeedsChoice -> return EffectResult.from(
                        flip.state.suspendForDecision(
                            flip.question,
                            CoinFlipChoiceContinuation(
                                effect = effect, effectContext = context, pending = flip.pending, winsSoFar = wins
                            ),
                            events + flip.events
                        )
                    )
                    is CoinFlipService.Resolution.Resolved -> {
                        current = flip.state
                        events += flip.events
                        flip.results.single()
                    }
                }
                kept = null
                if (!won) return finish(current, effect.storeWinsAs, wins, events)
                wins++
                if (wins == limit) return finish(current, effect.storeWinsAs, wins, events)
                if (wins >= backstop) {
                    System.err.println("GameLimits: flip-until-loss reached $wins won flips — stopping")
                    return finish(current, effect.storeWinsAs, wins, events)
                }
                if (effect.mayStop) break
            }

            val sourceId = context.sourceId
            val sourceName = sourceId?.let { current.getEntity(it)?.get<CardComponent>()?.name } ?: "Unknown"

            val continuation = FlipCoinsUntilLossContinuation(
                flipperId = context.controllerId,
                storeWinsAs = effect.storeWinsAs,
                winsSoFar = wins,
                maxFlips = limit,
                sourceId = sourceId
            )

            val decisionResult = decisionHandler.createYesNoDecision(
                state = current,
                playerId = context.controllerId,
                sourceId = sourceId,
                sourceName = sourceName,
                prompt = "Flip another coin? You have won $wins " +
                    if (wins == 1) "flip so far." else "flips so far.",
                yesText = "Flip again",
                noText = "Stop flipping",
                phase = DecisionPhase.RESOLUTION,
                answer = continuation
            )
            if (decisionResult.pendingDecision == null) return EffectResult.error(current, "Failed to create continue-flipping decision")

            return EffectResult.propagatePause(
                decisionResult.state,
                events + decisionResult.events
            )
        }

        /** The run's flipper and source, rebuilt for a resume that only kept the frame's fields. */
        fun contextFor(flipperId: EntityId, sourceId: EntityId?): EffectContext =
            EffectContext(sourceId = sourceId, controllerId = flipperId)

        private fun finish(
            state: GameState,
            storeWinsAs: String,
            wins: Int,
            events: List<GameEvent>
        ): EffectResult = EffectResult(
            state = state,
            events = events,
            updatedStoredNumbers = mapOf(storeWinsAs to wins)
        )
    }
}
