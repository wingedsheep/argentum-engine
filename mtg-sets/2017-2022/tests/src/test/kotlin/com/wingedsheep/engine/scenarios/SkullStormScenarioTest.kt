package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class SkullStormScenarioTest : ScenarioTestBase() {
    init {
        test("an opponent who sacrifices a creature loses no life") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardInHand(1, "Skull Storm")
                .withLandsOnBattlefield(1, "Swamp", 9)
                .build()
            game.castSpell(1, "Skull Storm").error shouldBe null
            game.resolveStack()
            game.isInGraveyard(2, "Grizzly Bears") shouldBe true
            game.getLifeTotal(2) shouldBe 20
        }

        test("an opponent without a creature loses half their life rounded up") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Skull Storm")
                .withCardInHand(1, "Lightning Bolt")
                .withLandsOnBattlefield(1, "Mountain", 1)
                .withLandsOnBattlefield(1, "Swamp", 9)
                .build()
            game.castSpellTargetingPlayer(1, "Lightning Bolt", 2).error shouldBe null
            game.resolveStack()
            game.castSpell(1, "Skull Storm").error shouldBe null
            game.resolveStack()
            game.getLifeTotal(2) shouldBe 8
        }
    }
}
