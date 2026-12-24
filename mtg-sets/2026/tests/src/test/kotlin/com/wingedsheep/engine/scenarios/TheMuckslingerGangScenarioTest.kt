package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class TheMuckslingerGangScenarioTest : ScenarioTestBase() {

    init {
        test("bonus follows owned creature cards outside combat and outside play") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "The Muckslinger Gang")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardInHand(1, "Hill Giant")
                .withCardOnBattlefield(2, "Savannah Lions")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val bears = game.findPermanent("Grizzly Bears")!!
            val hillGiant = game.findCardsInHand(1, "Hill Giant").single()
            game.state.projectedState.getPower(bears) shouldBe 5
            game.state.projectedState.getPower(hillGiant) shouldBe 6
            game.state.projectedState.getPower(game.findPermanent("Savannah Lions")!!) shouldBe 2
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Grizzly Bears" to 2)).error shouldBe null
            game.state.projectedState.getPower(bears) shouldBe 2
            game.state.projectedState.getToughness(hillGiant) shouldBe 6
        }
    }
}
