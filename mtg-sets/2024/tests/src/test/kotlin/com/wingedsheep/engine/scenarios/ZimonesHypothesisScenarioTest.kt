package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.OptionChosenResponse
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class ZimonesHypothesisScenarioTest : ScenarioTestBase() {
    init {
        test("the optional counter changes which creatures have even power") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Zimone's Hypothesis")
                .withLandsOnBattlefield(1, "Island", 5)
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Ornithopter")
                .build()
            val bear = game.findPermanent("Grizzly Bears")!!
            game.castSpell(1, "Zimone's Hypothesis").error shouldBe null
            game.resolveStack()
            game.selectCards(listOf(bear)).error shouldBe null
            game.resolveStack()
            game.submitDecision(OptionChosenResponse(game.getPendingDecision()!!.id, 1)).error shouldBe null
            game.resolveStack()
            game.state.projectedState.getPower(bear) shouldBe 3
            game.isInHand(2, "Ornithopter") shouldBe true
        }
    }
}
