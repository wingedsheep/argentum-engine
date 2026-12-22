package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class DinosaurEggScenarioTest : ScenarioTestBase() {
    init {
        test("discover uses the evolved Egg's last toughness, including its counter") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Dinosaur Egg")
                .withCardInHand(1, "Grizzly Bears")
                .withCardInHand(1, "Doom Blade")
                .withLandsOnBattlefield(1, "Forest", 2)
                .withLandsOnBattlefield(1, "Swamp", 2)
                .withCardInLibrary(1, "Serra Angel")
                .withCardInLibrary(1, "Hill Giant")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val egg = game.findPermanent("Dinosaur Egg")!!
            game.castSpell(1, "Grizzly Bears").error shouldBe null
            game.resolveStack()
            game.state.projectedState.getToughness(egg) shouldBe 4
            game.castSpell(1, "Doom Blade", egg).error shouldBe null
            game.resolveStack()
            game.answerYesNo(true).error shouldBe null // Discover 4.
            game.answerYesNo(false).error shouldBe null // Keep the discovered card.
            game.resolveStack()
            game.isInHand(1, "Hill Giant") shouldBe true
            game.findCardsInLibrary(1, "Serra Angel").size shouldBe 1
        }

        test("dying with negative toughness discovers 0") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Dinosaur Egg")
                .withCardInHand(1, "Pull Under")
                .withLandsOnBattlefield(1, "Swamp", 6)
                .withCardInLibrary(1, "Sol Ring")
                .withCardInLibrary(1, "Memnite")
                .withCardInLibrary(1, "Hill Giant")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            game.castSpell(1, "Pull Under", game.findPermanent("Dinosaur Egg")!!).error shouldBe null
            game.resolveStack()
            game.answerYesNo(true).error shouldBe null // Discover 0.
            game.answerYesNo(false).error shouldBe null // Keep the discovered card.
            game.resolveStack()
            game.isInHand(1, "Memnite") shouldBe true
            game.findCardsInLibrary(1, "Sol Ring").size shouldBe 1
            game.findCardsInLibrary(1, "Hill Giant").size shouldBe 1
        }

        test("declining discover leaves the library untouched") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Dinosaur Egg")
                .withCardInHand(1, "Lightning Bolt")
                .withLandsOnBattlefield(1, "Mountain", 1)
                .withCardInLibrary(1, "Sol Ring")
                .build()
            game.castSpell(1, "Lightning Bolt", game.findPermanent("Dinosaur Egg")!!).error shouldBe null
            game.resolveStack()
            game.answerYesNo(false).error shouldBe null
            game.resolveStack()
            game.hasPendingDecision() shouldBe false
            game.findCardsInLibrary(1, "Sol Ring").size shouldBe 1
        }
    }
}
