package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class KingSolomonsFrogsScenarioTest : ScenarioTestBase() {

    init {
        test("a cast Frogs exiles the chosen permanent and rewards its former controller") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "King Solomon's Frogs")
                .withCardOnBattlefield(2, "Hill Giant")
                .withLandsOnBattlefield(1, "Plains", 4)
                .apply { repeat(5) { withCardInLibrary(2, "Island") } }
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val giant = game.findPermanent("Hill Giant")!!
            game.castSpell(1, "King Solomon's Frogs").error shouldBe null
            game.resolveStack()
            if (game.hasPendingDecision()) {
                game.selectTargets(listOf(giant)).error shouldBe null
                game.resolveStack()
            }
            game.isInExile(2, "Hill Giant") shouldBe true
            game.handSize(2) shouldBe 1
            game.handSize(1) shouldBe 0
        }
    }
}
