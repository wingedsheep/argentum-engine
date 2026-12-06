package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

/**
 * Ondu Cleric (ZEN #30) — {1}{W} 1/1 Ally. "Whenever this creature or another Ally you control enters, you may gain life equal to the number of Allies you control."
 */
class OnduClericScenarioTest : ScenarioTestBase() {
    init {
        test("its own arrival gains life equal to the Allies you control") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardInHand(1, "Ondu Cleric")
                .withLandsOnBattlefield(1, "Plains", 2)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            game.castSpell(1, "Ondu Cleric").error shouldBe null
            game.resolveStack()
            game.answerYesNo(true).error shouldBe null
            if (game.state.stack.isNotEmpty()) game.resolveStack()

            game.getLifeTotal(1) shouldBe 21
        }

        test("declining gains nothing") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardInHand(1, "Ondu Cleric")
                .withLandsOnBattlefield(1, "Plains", 2)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            game.castSpell(1, "Ondu Cleric").error shouldBe null
            game.resolveStack()
            game.answerYesNo(false).error shouldBe null
            if (game.state.stack.isNotEmpty()) game.resolveStack()

            game.getLifeTotal(1) shouldBe 20
        }
    }
}
