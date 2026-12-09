package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

/**
 * Bloodied Ghost (EVE #83) — {1}{W/B}{W/B} Creature — Spirit 3/3.
 *
 *   Flying
 *   This creature enters with a -1/-1 counter on it.
 */
class BloodiedGhostScenarioTest : ScenarioTestBase() {

    init {
        test("enters with a -1/-1 counter as a 2/2 flier") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withLandsOnBattlefield(1, "Plains", 3)
                .withCardInHand(1, "Bloodied Ghost")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Bloodied Ghost").error shouldBe null
            game.resolveStack()

            val ghost = game.findPermanent("Bloodied Ghost")!!
            game.state.getEntity(ghost)?.get<CountersComponent>()
                ?.getCount(CounterType.MINUS_ONE_MINUS_ONE) shouldBe 1
            game.state.projectedState.getPower(ghost) shouldBe 2
            game.state.projectedState.getToughness(ghost) shouldBe 2
            game.state.projectedState.hasKeyword(ghost, Keyword.FLYING) shouldBe true
        }
    }
}
