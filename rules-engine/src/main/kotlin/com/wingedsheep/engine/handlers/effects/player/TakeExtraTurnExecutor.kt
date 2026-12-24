package com.wingedsheep.engine.handlers.effects.player

import com.wingedsheep.engine.core.EffectResult
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.effects.EffectExecutor
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.core.ExtraTurnQueue
import com.wingedsheep.engine.state.components.player.PendingExtraTurn
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.effects.TakeExtraTurnEffect
import kotlin.reflect.KClass

/**
 * Executor for TakeExtraTurnEffect.
 * "Take an extra turn after this one."
 *
 * The turn joins [ExtraTurnQueue], which `TurnManager` draws from before any regular turn.
 *
 * The extra turn is always created. A replacement such as Ugin's Nexus or Trouble in Pairs
 * (`SkipExtraTurns`) skips it only when it would *begin* — `TurnManager` applies that — so if the
 * source has left the battlefield by then the turn happens. The riders ([TakeExtraTurnEffect.loseAtEndStep],
 * [TakeExtraTurnEffect.powerUpAbilitiesCantBeActivated], [TakeExtraTurnEffect.damageCantBePrevented], [TakeExtraTurnEffect.skipUntapStep]) are recorded on the pending extra turn
 * ([PendingExtraTurn]) and applied by `TurnManager` when that turn begins, so a skipped turn never
 * applies them and the lockout lands on exactly the turn this effect created.
 */
class TakeExtraTurnExecutor : EffectExecutor<TakeExtraTurnEffect> {

    override val effectType: KClass<TakeExtraTurnEffect> = TakeExtraTurnEffect::class

    override fun execute(
        state: GameState,
        effect: TakeExtraTurnEffect,
        context: EffectContext
    ): EffectResult {
        // The default target is already Controller. Never redirect a missing recipient.
        val turnTakerId = context.resolveTarget(effect.target, state)
            ?: return EffectResult.success(state)

        if (state.getOpponents(turnTakerId).isEmpty()) {
            return EffectResult.error(state, "No opponent found")
        }
        return EffectResult.success(
            insertExtraTurn(
                state, turnTakerId,
                PendingExtraTurn(
                    loseAtEndStep = effect.loseAtEndStep,
                    powerUpAbilitiesCantBeActivated = effect.powerUpAbilitiesCantBeActivated,
                    damageCantBePrevented = effect.damageCantBePrevented,
                    skipUntapStep = effect.skipUntapStep,
                )
            )
        )
    }

    companion object {
        /** Insert one extra turn for [takerId] directly after the current turn (CR 500.7). */
        fun insertExtraTurn(state: GameState, takerId: EntityId, turn: PendingExtraTurn = PendingExtraTurn()): GameState =
            ExtraTurnQueue.add(state, takerId, turn)
    }
}
