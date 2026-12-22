package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class VampirismScenarioTest : ScenarioTestBase() {

    init {
        test("both stat modifiers exclude the enchanted creature from the other creatures") {
            val game = scenario()
                .withPlayers()
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(1, "Hill Giant")
                .withCardOnBattlefield(2, "Craw Wurm")
                .withLandsOnBattlefield(1, "Swamp", 2)
                .withCardInHand(1, "Vampirism")
                .withCardInLibrary(1, "Island")
                .build()

            val bears = game.findPermanent("Grizzly Bears")!!
            game.castSpell(1, "Vampirism", bears).error shouldBe null
            game.resolveStack()
            val projected = game.state.projectedState
            projected.getPower(bears) shouldBe 3
            projected.getPower(game.findPermanent("Hill Giant")!!) shouldBe 2
            projected.getPower(game.findPermanent("Craw Wurm")!!) shouldBe 6
            game.isInHand(1, "Island") shouldBe false

            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.resolveStack()
            game.isInHand(1, "Island") shouldBe true
        }
    }
}
