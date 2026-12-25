package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class IndelicateHealerScenarioTest : ScenarioTestBase() {

    init {
        test("the healer entering grants lifelink only to the creatures you control") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Indelicate Healer")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Hill Giant")
                .withLandsOnBattlefield(1, "Plains", 3)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Indelicate Healer").error shouldBe null
            game.resolveStack()
            val board = game.state.projectedState
            board.hasKeyword(game.findPermanent("Grizzly Bears")!!, Keyword.LIFELINK) shouldBe true
            board.hasKeyword(game.findPermanent("Indelicate Healer")!!, Keyword.LIFELINK) shouldBe true
            board.hasKeyword(game.findPermanent("Hill Giant")!!, Keyword.LIFELINK) shouldBe false
        }
    }
}
