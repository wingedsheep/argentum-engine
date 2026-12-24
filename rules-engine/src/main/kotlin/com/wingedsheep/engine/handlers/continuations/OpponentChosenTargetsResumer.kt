package com.wingedsheep.engine.handlers.continuations

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.CancelDecisionResponse
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.DecisionResponse
import com.wingedsheep.engine.core.EngineServices
import com.wingedsheep.engine.core.ExecutionResult
import com.wingedsheep.engine.core.OpponentChosenTargetsContinuation
import com.wingedsheep.engine.core.OpponentTargetAnnouncement
import com.wingedsheep.engine.core.OpponentTargetChooserContinuation
import com.wingedsheep.engine.core.OptionChosenResponse
import com.wingedsheep.engine.core.Outcome
import com.wingedsheep.engine.core.PaymentStrategy
import com.wingedsheep.engine.core.TargetsResponse
import com.wingedsheep.engine.handlers.actions.OpponentChosenTargets
import com.wingedsheep.engine.handlers.actions.ability.ActivateAbilityHandler
import com.wingedsheep.engine.mechanics.targeting.ControllingOpponentTargets
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.sdk.scripting.targets.TargetChooser

/**
 * Resumes a spell or activated ability after an opponent has chosen the target(s) for its "… of an
 * opponent's choice" requirement (Evangelize, Cuombajj Witches).
 *
 * The handler paused before paying any cost. The opponent's picks are merged with the announcing
 * player's own ([OpponentChosenTargets.merge]) and the handler is re-entered with
 * `opponentTargetChooserId` set, so the question isn't raised again and payment and stack placement
 * run exactly once.
 */
class OpponentChosenTargetsResumer(
    private val services: EngineServices
) : ContinuationResumerModule {

    private val abilityHandler: ActivateAbilityHandler by lazy { ActivateAbilityHandler.create(services) }
    private val opponentTargets by lazy { OpponentChosenTargets(services.targetFinder) }

    override fun resumers(): List<ContinuationResumer<*>> = listOf(
        resumer(OpponentTargetChooserContinuation::class, ::resumeOpponentChooser),
        resumer(OpponentChosenTargetsContinuation::class, ::resumeOpponentTargets)
    )

    private fun resumeOpponentChooser(
        state: GameState,
        continuation: OpponentTargetChooserContinuation,
        response: DecisionResponse,
        checkForMore: CheckForMore
    ): ExecutionResult {
        if (response is CancelDecisionResponse) return abandon(state, continuation.announcement, checkForMore)
        if (response !is OptionChosenResponse) {
            return ExecutionResult.error(state, "Expected option response for opponent chooser")
        }
        val deciderId = continuation.opponentIds.getOrNull(response.optionIndex)
            ?: return ExecutionResult.error(state, "Invalid opponent choice")
        return opponentTargets.askDecider(state, continuation.announcement, deciderId)
    }

    private fun resumeOpponentTargets(
        state: GameState,
        continuation: OpponentChosenTargetsContinuation,
        response: DecisionResponse,
        checkForMore: CheckForMore
    ): ExecutionResult {
        val announcement = continuation.announcement
        if (response is CancelDecisionResponse) return abandon(state, announcement, checkForMore)
        if (response !is TargetsResponse) {
            return ExecutionResult.error(state, "Expected targets response for opponent's-choice target selection")
        }
        // DecisionValidators already checked the picks against the offered targets and counts;
        // re-assert the total so a malformed response can't produce a wrong target mapping.
        val picks = response.selectedTargets.entries
            .sortedBy { it.key }
            .flatMap { (_, ids) -> ids.map { entityIdToChosenTarget(state, it) } }
        val theirs = announcement.requirements.filter(ControllingOpponentTargets::isOpponentChosen)
        val requirement = theirs[announcement.previousChoices.size]
        if (picks.size != requirement.count) {
            return ExecutionResult.error(state, "Wrong number of targets chosen for opponent's choice")
        }
        val choices = announcement.previousChoices + listOf(picks)
        // Only a "they control" requirement needs its decider for subsequent legality checks.
        val controlling = if (requirement.chooser == TargetChooser.ControllingOpponent) {
            continuation.deciderId
        } else announcement.controllingOpponent
        if (choices.size < theirs.size) {
            return opponentTargets.askNext(state, announcement.copy(previousChoices = choices, controllingOpponent = controlling))
        }
        val deciderId = controlling ?: continuation.deciderId
        val targets = OpponentChosenTargets.merge(announcement, choices.flatten())
        return when (val action = announcement.action) {
            is ActivateAbility -> abilityHandler.execute(
                state,
                action.copy(targets = targets, opponentTargetsChosen = true, opponentTargetChooserId = deciderId)
            )
            is CastSpell -> {
                // The merged list holds a fixed count per requirement, so its split is unambiguous;
                // the caster's own counts no longer describe it.
                val chosen = action.copy(
                    targets = targets, targetGroupCounts = null, opponentTargetChooserId = deciderId
                )
                fun cast(spell: CastSpell) = services.castSpellHandler.execute(state.withPriority(action.playerId), spell)
                val asPaid = cast(chosen)
                // Lands picked before the opponent's target was known may not cover what it adds to
                // the cost; mana is only made once the total is known (CR 601.2f-g), so pay again
                // from everything the caster has.
                val result = if (asPaid.error != null && action.paymentStrategy is PaymentStrategy.Explicit) {
                    cast(chosen.copy(paymentStrategy = PaymentStrategy.AutoPay))
                } else asPaid
                when {
                    // The opponent's pick can make the spell cost more than its caster can pay
                    // (Terror of the Peaks): the cast is illegal and the game returns to the moment
                    // before it was proposed (CR 601.2, 734.1).
                    result.error != null -> abandon(state, announcement, checkForMore)
                    // A cast made while an effect resolves hands control back to that effect.
                    result.outcome is Outcome.Done -> checkForMore(result.state, result.events)
                    else -> result
                }
            }
            else -> ExecutionResult.error(state, "Only a spell or activated ability has targets an opponent chooses")
        }
    }

    /**
     * Nothing was paid yet, so dropping the announcement just returns priority to its player; a cast
     * made while an effect resolves is cleaned up by the [com.wingedsheep.engine.core.FinishFreeCastContinuation] beneath it.
     */
    private fun abandon(state: GameState, announcement: OpponentTargetAnnouncement, checkForMore: CheckForMore): ExecutionResult {
        val restored = state.withPriority(announcement.action.playerId)
        return if (announcement.action is CastSpell) checkForMore(restored, emptyList()) else ExecutionResult.success(restored)
    }
}
