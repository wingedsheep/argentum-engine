package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class HonorablePassageScenarioTest : ScenarioTestBase() {
    init {
        for ((name, land, life) in listOf(
            Triple("Lightning Bolt", "Mountain", 17),
            Triple("Psionic Blast", "Island", 18)
        )) {
            test("protects another player's creature from $name and retaliates only for red damage") {
                val game = scenario().withPlayers()
                    .withCardOnBattlefield(1, "Grizzly Bears")
                    .withCardInHand(1, name)
                    .withLandsOnBattlefield(1, land, if (name == "Lightning Bolt") 1 else 3)
                    .withCardInHand(2, "Honorable Passage")
                    .withLandsOnBattlefield(2, "Plains", 2)
                    .build()
                val bears = game.findPermanent("Grizzly Bears")!!
                game.castSpell(1, name, bears).error shouldBe null
                val source = game.state.stack.single()
                game.passPriority()
                game.castSpell(2, "Honorable Passage", bears).error shouldBe null
                game.resolveStack()
                game.selectCards(listOf(source)).error shouldBe null
                game.resolveStack()
                game.isOnBattlefield("Grizzly Bears") shouldBe true
                game.getLifeTotal(1) shouldBe life
                game.getLifeTotal(2) shouldBe 20
            }
        }
    }
}
