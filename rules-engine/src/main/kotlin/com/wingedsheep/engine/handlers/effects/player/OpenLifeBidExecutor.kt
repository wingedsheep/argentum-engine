package com.wingedsheep.engine.handlers.effects.player

import com.wingedsheep.engine.core.GameLimits
import com.wingedsheep.engine.core.EffectResult
import com.wingedsheep.engine.core.ExecutionResult
import com.wingedsheep.engine.core.OpenLifeBidContinuation
import com.wingedsheep.engine.core.OpenLifeBidStage
import com.wingedsheep.engine.handlers.DecisionHandler
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.effects.EffectExecutor
import com.wingedsheep.engine.handlers.effects.TargetResolutionUtils
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.sdk.scripting.effects.Effect
import com.wingedsheep.sdk.scripting.effects.LoseLifeEffect
import com.wingedsheep.sdk.scripting.effects.OpenLifeBidEffect
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.values.DynamicAmount
import kotlin.reflect.KClass

/** The caster opens the auction. The next eligible player is asked first. */
class OpenLifeBidExecutor(
    private val executeEffect: (GameState, Effect, EffectContext) -> EffectResult
) : EffectExecutor<OpenLifeBidEffect> {

    override val effectType: KClass<OpenLifeBidEffect> = OpenLifeBidEffect::class

    override fun execute(
        state: GameState,
        effect: OpenLifeBidEffect,
        context: EffectContext
    ): EffectResult {
        val casterId = context.controllerId

        val eligible = TargetResolutionUtils.resolvePlayerTargets(
            EffectTarget.PlayerRef(effect.participant), state, context
        )
        val bidders = state.turnOrderStartingWith(casterId).filter { it == casterId || it in eligible }
        val auction = OpenLifeBidContinuation(
            casterId = casterId,
            bidders = bidders,
            highBidder = casterId,
            highBid = effect.openingBid ?: 0,
            bidderToAsk = casterId,
            stage = OpenLifeBidStage.AWAITING_TOP_DECISION,
            onWin = effect.onWin,
            anyWinner = effect.anyWinner,
            targets = context.targets,
            sourceId = context.sourceId,
            sourceName = context.sourceId?.let { state.getEntity(it)?.get<CardComponent>()?.name },
            effectContext = context,
            objectReferences = context.objectReferences
        )
        if (effect.openingBid == null) return EffectResult.from(OpenLifeBidLogic.askAmount(state, auction))
        return EffectResult.from(OpenLifeBidLogic.advance(state, auction, executeEffect, context))
    }
}

object OpenLifeBidLogic {
    private val decisionHandler = DecisionHandler()

    /** A pass skips one bidder. A full circuit back to the current high bidder ends the auction. */
    fun advance(
        state: GameState,
        auction: OpenLifeBidContinuation,
        executeEffect: (GameState, Effect, EffectContext) -> EffectResult,
        context: EffectContext
    ): ExecutionResult {
        val bidders = auction.bidders
        var index = bidders.indexOf(auction.bidderToAsk)
        do {
            index = (index + 1) % bidders.size
            // A bidder who left the game mid-auction is skipped; the high bidder always ends the circuit.
        } while (bidders[index] != auction.highBidder && bidders[index] !in state.activePlayers)
        val next = bidders[index]
        if (next == auction.highBidder || auction.highBid >= GameLimits.MAX_QUANTITY) {
            return resolve(state, auction, executeEffect, context)
        }
        val continuation = auction.copy(bidderToAsk = next, stage = OpenLifeBidStage.AWAITING_TOP_DECISION)
        val decisionResult = decisionHandler.createYesNoDecision(
            state = state,
            playerId = next,
            sourceId = auction.sourceId,
            sourceName = auction.sourceName,
            prompt = "The high bid is ${auction.highBid} life. Top the bid?",
            yesText = "Top the bid",
            noText = "Pass",
            answer = continuation
        )

        return ExecutionResult.propagatePause(
            decisionResult.state,
            decisionResult.events
        )
    }

    /**
     * Ask [OpenLifeBidContinuation.bidderToAsk] for the amount to top the high bid by.
     */
    fun askAmount(state: GameState, continuation: OpenLifeBidContinuation): ExecutionResult {
        // Life loss is not a payment, so any number is a legal bid, even above the bidder's life
        // total. The bids worth considering are the ones they survive.
        // Only the first bidder can be both the asked player and the current high bidder.
        val opening = continuation.bidderToAsk == continuation.highBidder
        val life = state.lifeTotal(continuation.bidderToAsk)
        val decisionResult = decisionHandler.createNumberDecision(
            state = state,
            playerId = continuation.bidderToAsk,
            sourceId = continuation.sourceId,
            sourceName = continuation.sourceName,
            prompt = if (opening) "Choose an opening bid (you have $life life)"
                else "Bid more than ${continuation.highBid} life (you have $life)",
            minValue = if (opening) 0 else continuation.highBid + 1,
            maxValue = GameLimits.MAX_QUANTITY,
            practicalMax = life - 1,
            answer = continuation.copy(stage = OpenLifeBidStage.AWAITING_BID_AMOUNT)
        )

        return ExecutionResult.propagatePause(
            decisionResult.state,
            decisionResult.events
        )
    }

    private fun resolve(
        state: GameState,
        auction: OpenLifeBidContinuation,
        executeEffect: (GameState, Effect, EffectContext) -> EffectResult,
        context: EffectContext
    ): ExecutionResult {
        // The high bidder left the game: nobody loses life or gets the award.
        if (auction.highBidder !in state.activePlayers) return ExecutionResult.success(state)
        val winner = context.forIteratedPlayer(auction.highBidder).copy(targets = auction.targets)
        val loss = LoseLifeEffect(DynamicAmount.Fixed(auction.highBid), EffectTarget.PlayerRef(Player.You))
        val award = auction.anyWinner || auction.highBidder == auction.casterId
        val effect = when {
            !award -> loss
            auction.highBid == 0 -> auction.onWin
            else -> loss then auction.onWin
        }
        return executeEffect(state, effect, winner).orNothing().toExecutionResult()
    }
}
