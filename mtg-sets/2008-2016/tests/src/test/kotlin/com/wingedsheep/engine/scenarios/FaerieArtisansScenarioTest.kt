package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class FaerieArtisansScenarioTest : ScenarioTestBase() {
    init {
        test("each new copy is an artifact and replaces only the earlier token") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(2, "Faerie Artisans")
                .withCardInHand(1, "Grizzly Bears")
                .withCardInHand(1, "Llanowar Elves")
                .withLandsOnBattlefield(1, "Forest", 3)
                .withCardOnBattlefield(2, "Llanowar Elves", isToken = true)
                .build()
            game.castSpell(1, "Grizzly Bears").error shouldBe null
            game.resolveStack()
            game.findAllPermanents("Grizzly Bears").size shouldBe 2
            game.castSpell(1, "Llanowar Elves").error shouldBe null
            game.resolveStack()
            game.findAllPermanents("Grizzly Bears").size shouldBe 1
            val token = game.findAllPermanents("Llanowar Elves").single { game.state.projectedState.hasType(it, "ARTIFACT") }
            game.state.projectedState.hasType(token, "ARTIFACT") shouldBe true
            game.findAllPermanents("Llanowar Elves").size shouldBe 3
        }
    }
}
