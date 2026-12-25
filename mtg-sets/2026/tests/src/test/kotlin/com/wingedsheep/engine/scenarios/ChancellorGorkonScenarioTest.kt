package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class ChancellorGorkonScenarioTest : ScenarioTestBase() {
    init {
        test("Gorkon waits until death to exile two creatures") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Chancellor Gorkon")
                .withCardInHand(1, "Lightning Bolt")
                .withLandsOnBattlefield(1, "Plains", 4)
                .withLandsOnBattlefield(1, "Swamp", 1)
                .withLandsOnBattlefield(1, "Mountain", 1)
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardOnBattlefield(2, "Raging Goblin")
                .build()

            game.castSpell(1, "Chancellor Gorkon").error shouldBe null
            game.resolveStack()
            game.hasPendingDecision() shouldBe false

            game.castSpell(1, "Lightning Bolt", game.findPermanent("Chancellor Gorkon")!!).error shouldBe null
            game.resolveStack()
            game.isInGraveyard(1, "Chancellor Gorkon") shouldBe true
            game.selectTargets(listOf(game.findPermanent("Grizzly Bears")!!, game.findPermanent("Raging Goblin")!!)).error shouldBe null
            game.resolveStack()
            game.isInExile(2, "Grizzly Bears") shouldBe true
            game.isInExile(2, "Raging Goblin") shouldBe true
        }
    }
}
