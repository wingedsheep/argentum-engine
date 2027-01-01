package com.wingedsheep.ai.engine

import com.wingedsheep.engine.core.AssignDamageDecision
import com.wingedsheep.engine.core.CardsSelectedResponse
import com.wingedsheep.engine.core.ChooseColorDecision
import com.wingedsheep.engine.core.ChooseModeDecision
import com.wingedsheep.engine.core.ChooseNumberDecision
import com.wingedsheep.engine.core.ChooseOptionDecision
import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.core.ColorChosenResponse
import com.wingedsheep.engine.core.DecisionResponse
import com.wingedsheep.engine.core.ModesChosenResponse
import com.wingedsheep.engine.core.NumberChosenResponse
import com.wingedsheep.engine.core.OptionChosenResponse
import com.wingedsheep.engine.core.OrderObjectsDecision
import com.wingedsheep.engine.core.OrderedResponse
import com.wingedsheep.engine.core.PendingDecision
import com.wingedsheep.engine.core.ReorderLibraryDecision
import com.wingedsheep.engine.core.SearchLibraryDecision
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.core.ManaSourcesSelectedResponse
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.core.TargetsResponse
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.core.YesNoResponse

/**
 * Decisions with exactly one legal answer.
 *
 * "Trivial" here means *forced*, not *easy*: a single legal target, a forced card selection, a mode
 * that is the only available one. Answering these needs no strategy and no simulation, so both the
 * strategic path ([GameSimulator], on the way to a quiet state) and the rollout path
 * ([com.wingedsheep.ai.engine.rollout.FastDecisionResponder], inside a playout) start here and only
 * fall through to their own policy when the choice is real.
 *
 * This helper is deliberately conservative. Defaults, solver suggestions, and decisions whose
 * uniqueness depends on state stay with the caller's policy; surfacing a forced decision is cheaper
 * than silently making a strategic choice here.
 *
 * It is also the one definition of "forced" for human seats: the game server answers a decision
 * this returns a response for on the player's behalf (`ForcedDecisionAutoAnswer`), so the engine can
 * always ask — whether a question exists must never depend on hidden cards (#3340) — without
 * making people click through questions that have only one answer.
 */
object TrivialDecisions {

    /** The forced response to [decision], or null when the choice is a real one. */
    fun responseFor(decision: PendingDecision): DecisionResponse? = when (decision) {
        // A single requirement has one mandatory target, with no cancellation or state-dependent
        // cap. Cross-requirement distinctness is not represented on ChooseTargetsDecision, so a
        // multi-requirement response cannot be proved unique here.
        is ChooseTargetsDecision -> {
            val allForced = !decision.canCancel &&
                decision.targetRequirements.size <= 1 &&
                decision.targetRequirements.all { req ->
                    val targets = decision.legalTargets[req.index] ?: emptyList()
                    targets.size == 1 &&
                        req.minTargets == 1 &&
                        req.maxTargets == 1 &&
                        req.totalCap == null
                }
            if (allForced) {
                TargetsResponse(
                    decisionId = decision.id,
                    selectedTargets = decision.targetRequirements.associate { req ->
                        req.index to decision.legalTargets[req.index]!!
                    }
                )
            } else null
        }

        // Without [SelectCardsDecision.selectionLimits] a selection names each option at most once
        // (the validator refuses a repeat), so selecting every option when exactly that many are
        // required is the only answer: a search over hidden cards that finds exactly the two
        // cards it must take is asked (#3340), and answered here. Allocations that may repeat an
        // option carry selectionLimits and stay policy-owned, as does an [SelectCardsDecision.ordered]
        // selection, whose order is the choice.
        //
        // Nothing to pick from with nothing required ("you may reveal a Dragon card" and there is
        // none, a search that finds nothing) has the empty selection as its only answer, however
        // high the maximum: no response can name an option that isn't there.
        is SelectCardsDecision -> {
            val hasStateDependentConstraints = decision.onePerCardType ||
                decision.onePerColor ||
                decision.onePerCardName ||
                decision.onePerBasicLandType ||
                decision.onePerPower ||
                decision.onePerManaValue ||
                decision.maxTotalManaValue != null ||
                decision.minTotalManaValue != null ||
                decision.maxTotalPower != null ||
                decision.minTotalPower != null ||
                decision.minDistinctCardTypes != null ||
                // Groups constrain only when no single group holds every option.
                decision.selectionGroups?.none { g -> decision.options.all { it in g } } == true ||
                decision.conditionalMinimums.isNotEmpty() || decision.selectionLimits != null
            if (decision.options.isEmpty() && decision.minSelections <= 0 &&
                decision.selectionLimits == null && decision.conditionalMinimums.isEmpty()
            ) {
                CardsSelectedResponse(decision.id, emptyList())
            } else if ((decision.options.size <= 1 || !decision.ordered) &&
                decision.options.distinct().size == decision.options.size &&
                !hasStateDependentConstraints &&
                decision.minSelections == decision.options.size &&
                decision.maxSelections == decision.options.size
            ) {
                CardsSelectedResponse(decision.id, decision.options)
            } else null
        }

        // A search with no matching card can only fail to find (CR 701.23b).
        is SearchLibraryDecision -> {
            if (decision.options.isEmpty() && decision.minSelections <= 0) {
                CardsSelectedResponse(decision.id, emptyList())
            } else null
        }

        // A default assignment is an initial policy choice, not proof that no other distribution is
        // legal. The rollout responder may still confirm it as its own heuristic.
        is AssignDamageDecision -> null

        // autoPaySuggestion is one solver-selected payment. Manual source choices, mana abilities
        // with side effects, and (when offered) declining remain strategy-owned.
        // Nothing can pay the cost: refusing is the only answer (#3340).
        is SelectManaSourcesDecision ->
            if (!decision.payAvailable && decision.canDecline) ManaSourcesSelectedResponse(decision.id, declined = true)
            else null

        // Single option with no separate cancel response.
        is ChooseOptionDecision -> {
            if (!decision.canCancel && decision.options.size == 1) {
                OptionChosenResponse(decision.id, 0)
            } else null
        }

        // Single color
        is ChooseColorDecision -> {
            if (decision.availableColors.size == 1) {
                ColorChosenResponse(decision.id, decision.availableColors.first())
            } else null
        }

        // Exact one-mode contract. A broader maximum is left conservative because the current
        // response contract does not independently describe repeatability.
        is ChooseModeDecision -> {
            val available = decision.modes.filter { it.available }
            if (available.size == 1 && decision.minModes == 1 && decision.maxModes == 1) {
                ModesChosenResponse(decision.id, listOf(available.first().index))
            } else null
        }

        // Number with single valid value
        is ChooseNumberDecision -> {
            if (decision.minValue == decision.maxValue) {
                NumberChosenResponse(decision.id, decision.minValue)
            } else null
        }

        // Single object ordering
        is OrderObjectsDecision -> {
            if (decision.objects.size <= 1) {
                OrderedResponse(decision.id, decision.objects)
            } else null
        }

        // Library reordering with single card
        is ReorderLibraryDecision -> {
            if (decision.cards.size <= 1) {
                OrderedResponse(decision.id, decision.cards)
            } else null
        }

        // "You may discard a creature card" with none in hand: asked anyway (#3340), but "no" is
        // the only legal answer.
        is YesNoDecision -> if (!decision.yesAvailable) YesNoResponse(decision.id, false) else null

        else -> null
    }
}
