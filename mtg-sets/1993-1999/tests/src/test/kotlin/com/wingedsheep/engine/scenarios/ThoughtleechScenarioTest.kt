package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class ThoughtleechScenarioTest : ScenarioTestBase() {
    init {
        test("an opponent tapping an Island offers a life") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(2, "Thoughtleech")
                .withLandsOnBattlefield(1, "Island", 1)
                .withCardInHand(1, "Unsummon")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .build()

            game.castSpell(1, "Unsummon", game.findPermanent("Grizzly Bears")!!).error shouldBe null
            game.resolveStack()
            game.answerYesNo(true).error shouldBe null
            game.resolveStack()
            game.getLifeTotal(2) shouldBe 21
        }
    }
}
