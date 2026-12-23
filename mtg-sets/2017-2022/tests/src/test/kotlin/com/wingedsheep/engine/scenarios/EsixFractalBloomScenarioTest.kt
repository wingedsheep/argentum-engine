package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class EsixFractalBloomScenarioTest : ScenarioTestBase() {
    init {
        test("one choice replaces the entire batch and a later batch is untouched") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Esix, Fractal Bloom")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardInHand(1, "Raise the Alarm")
                .withCardInHand(1, "Raise the Alarm")
                .withLandsOnBattlefield(1, "Plains", 4)
                .build()
            val creature = game.findPermanent("Grizzly Bears")!!
            game.castSpell(1, "Raise the Alarm").error shouldBe null
            game.resolveStack()
            game.selectCards(listOf(creature)).error shouldBe null
            game.resolveStack()
            game.findAllPermanents("Grizzly Bears").size shouldBe 3
            game.castSpell(1, "Raise the Alarm").error shouldBe null
            game.resolveStack()
            game.findAllPermanents("Soldier Token").size shouldBe 2
        }

        test("declining the first offer uses the turn's opportunity") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Esix, Fractal Bloom")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardInHand(1, "Raise the Alarm")
                .withCardInHand(1, "Raise the Alarm")
                .withLandsOnBattlefield(1, "Plains", 4)
                .build()
            game.castSpell(1, "Raise the Alarm").error shouldBe null
            game.resolveStack()
            game.selectCards(emptyList()).error shouldBe null
            game.resolveStack()
            game.castSpell(1, "Raise the Alarm").error shouldBe null
            game.resolveStack()
            game.findAllPermanents("Soldier Token").size shouldBe 4
        }
    }
}
