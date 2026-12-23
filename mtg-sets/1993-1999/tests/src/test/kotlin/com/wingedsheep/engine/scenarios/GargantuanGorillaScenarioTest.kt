package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class GargantuanGorillaScenarioTest : ScenarioTestBase() {
    init {
        test("the upkeep penalty still deals damage after sacrificing the source") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Gargantuan Gorilla")
                .inPhase(Phase.BEGINNING, Step.UNTAP)
                .build()
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.resolveStack()
            game.findPermanent("Gargantuan Gorilla") shouldBe null
            game.getLifeTotal(1) shouldBe 13
        }

        test("a snow Forest pays the upkeep and grants trample") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Gargantuan Gorilla")
                .withCardOnBattlefield(1, "Snow-Covered Forest")
                .inPhase(Phase.BEGINNING, Step.UNTAP)
                .build()
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.resolveStack()
            game.selectCards(listOf(game.findPermanent("Snow-Covered Forest")!!)).error shouldBe null
            game.resolveStack()
            game.findPermanent("Snow-Covered Forest") shouldBe null
            game.state.projectedState.hasKeyword(game.findPermanent("Gargantuan Gorilla")!!, Keyword.TRAMPLE) shouldBe true
            game.getLifeTotal(1) shouldBe 20
        }
    }
}
