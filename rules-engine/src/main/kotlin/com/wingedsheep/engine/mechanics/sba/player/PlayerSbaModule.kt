package com.wingedsheep.engine.mechanics.sba.player

import com.wingedsheep.engine.core.ExecutionResult
import com.wingedsheep.engine.handlers.effects.ZoneTransitionService
import com.wingedsheep.engine.mechanics.sba.StateBasedActionCheck
import com.wingedsheep.engine.mechanics.sba.StateBasedActionModule

class PlayerSbaModule(
    private val zones: ZoneTransitionService,
    private val decisionHandler: com.wingedsheep.engine.handlers.DecisionHandler,
    /** See [PlayerLeavesGameProcessor.process]. */
    private val finishAbandonedResolution: (com.wingedsheep.engine.state.GameState) -> ExecutionResult,
    /** See [PlayerLeavesGameProcessor.process]. */
    private val passOnEntryChoice:
        (com.wingedsheep.engine.state.GameState, com.wingedsheep.sdk.model.EntityId) -> ExecutionResult?,
) : StateBasedActionModule {
    override fun checks(): List<StateBasedActionCheck> = listOf(
        DepartedControllerCheck(zones),
        StartYourEnginesCheck(),
        AscendCitysBlessingCheck(),
        StoriedEnduringStoryCheck(),
        DungeonCompletionCheck(),
        com.wingedsheep.engine.mechanics.variants.VariantCompletionCheck(zones),
        PlayerLifeLossCheck(predicateEvaluator = zones.predicateEvaluator),
        EmptyLibraryDrawLossCheck(predicateEvaluator = zones.predicateEvaluator),
        CommanderDamageLossCheck(predicateEvaluator = zones.predicateEvaluator),
        PoisonLossCheck(predicateEvaluator = zones.predicateEvaluator),
        GameLossSourceChoiceCheck(zones, decisionHandler),
        TeamLossPropagationCheck(predicateEvaluator = zones.predicateEvaluator),
        PlayerLeavesGameCheck(zones, finishAbandonedResolution, passOnEntryChoice)
    )
}
