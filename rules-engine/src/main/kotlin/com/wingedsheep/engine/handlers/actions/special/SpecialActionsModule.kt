package com.wingedsheep.engine.handlers.actions.special

import com.wingedsheep.engine.core.EngineServices
import com.wingedsheep.engine.handlers.actions.ActionHandler
import com.wingedsheep.engine.handlers.actions.ActionHandlerModule

/**
 * Module providing handlers for special actions.
 *
 * Special actions include:
 * - Concede: Player gives up
 * - TakePlayerAction: Using a permission an effect gave the player
 *
 * Modal spell mode selection and target selection go through [SubmitDecision] with the
 * appropriate [DecisionResponse] subtype (`OptionChosenResponse`, `TargetsResponse`) — see
 * `handlers/actions/decision/SubmitDecisionHandler.kt`. There is no separate action type for them.
 */
class SpecialActionsModule(
    private val services: EngineServices
) : ActionHandlerModule {
    override fun handlers(): List<ActionHandler<*>> = listOf(
        ConcedeHandler(services.sbaChecker, services.predicateEvaluator),
        TakePlayerActionHandler(services)
    )
}
