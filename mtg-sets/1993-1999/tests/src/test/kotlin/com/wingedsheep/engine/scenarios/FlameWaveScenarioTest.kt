package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.shouldBe

class FlameWaveScenarioTest : ScenarioTestBase() {
    init {
        test("Damage hits the targeted player and only their creatures") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Hill Giant")
                .withCardInHand(1, "Flame Wave")
                .withLandsOnBattlefield(1, "Mountain", 7)
                .build()
            game.castSpellTargetingPlayer(1, "Flame Wave", 2).error shouldBe null
            game.resolveStack()
            game.getLifeTotal(2) shouldBe 16
            game.isInGraveyard(2, "Hill Giant") shouldBe true
            game.findPermanent("Grizzly Bears") shouldNotBe null
        }

        test("Targeting a planeswalker damages its controller’s creatures without hitting the player") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Hill Giant")
                .withCardOnBattlefield(2, "Jace Beleren")
                .withCardInHand(1, "Flame Wave")
                .withLandsOnBattlefield(1, "Mountain", 7)
                .build()
            game.castSpell(1, "Flame Wave", game.findPermanent("Jace Beleren")!!).error shouldBe null
            game.resolveStack()
            game.getLifeTotal(2) shouldBe 20
            game.isInGraveyard(2, "Jace Beleren") shouldBe true
            game.isInGraveyard(2, "Hill Giant") shouldBe true
            game.findPermanent("Grizzly Bears") shouldNotBe null
        }
    }
}
