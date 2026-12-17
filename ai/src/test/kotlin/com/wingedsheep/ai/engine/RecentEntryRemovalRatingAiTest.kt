package com.wingedsheep.ai.engine

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject
import io.kotest.matchers.doubles.shouldBeLessThan

/**
 * Removal that can only aim at a creature that entered since its caster's last turn ended (Premature
 * Burial, `StatePredicate.EnteredSinceYourLastTurnEnded`) answers what the opponent just played,
 * never a threat already on the board, so the effect heuristic prices it below the same spell
 * without the window.
 */
class RecentEntryRemovalRatingAiTest : ScenarioTestBase() {

    private fun card(name: String) = cardRegistry.getCard(name) ?: error("$name is not registered")

    init {
        test("Premature Burial's heuristic rating sits below the same kill spell without the entry window") {
            val burial = card("Premature Burial")
            val unwindowed = burial.copy(
                name = "Unwindowed Burial",
                script = burial.script.copy(
                    targetRequirements = listOf(TargetObject(filter = TargetFilter.Creature.notColor(Color.BLACK)))
                )
            )
            LimitedCardRater.heuristicRate(burial) shouldBeLessThan LimitedCardRater.heuristicRate(unwindowed)
        }
    }
}
