package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class DesertWarfareScenarioTest : ScenarioTestBase() {

    init {
        test("five Deserts each produce a hasty Sand Warrior") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Desert Warfare")
                .withLandsOnBattlefield(1, "Desert", 5)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            val tokens = game.findPermanents("Sand Warrior Token")
            tokens.size shouldBe 5
            game.state.projectedState.hasKeyword(tokens.first(), Keyword.HASTE) shouldBe true
        }
    }
}
