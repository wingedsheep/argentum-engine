package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class KarmicGuideScenarioTest : ScenarioTestBase() {
    init {
        test("its enters trigger returns the selected creature card") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Karmic Guide")
                .withLandsOnBattlefield(1, "Plains", 5)
                .withCardInGraveyard(1, "Serra Angel")
                .withCardInGraveyard(1, "Grizzly Bears")
                .build()
            game.castSpell(1, "Karmic Guide").error shouldBe null
            game.resolveStack()

            game.selectTargets(game.findCardsInGraveyard(1, "Serra Angel")).error shouldBe null
            game.resolveStack()
            game.isOnBattlefield("Serra Angel") shouldBe true
            game.isInGraveyard(1, "Grizzly Bears") shouldBe true
        }
    }
}
