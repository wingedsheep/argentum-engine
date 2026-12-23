package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class AquastrandSpiderScenarioTest : ScenarioTestBase() {
    init {
        test("graft moves a single counter to the entering creature") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Aquastrand Spider")
                .withCardInHand(1, "Grizzly Bears")
                .withLandsOnBattlefield(1, "Forest", 4)
                .build()
            game.castSpell(1, "Aquastrand Spider").error shouldBe null
            game.resolveStack()

            game.castSpell(1, "Grizzly Bears").error shouldBe null
            game.resolveStack()
            game.answerYesNo(true).error shouldBe null
            game.resolveStack()
            game.state.projectedState.getPower(game.findPermanent("Aquastrand Spider")!!) shouldBe 1
            game.state.projectedState.getPower(game.findPermanent("Grizzly Bears")!!) shouldBe 3
        }
    }
}
