package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class FieryEncoreScenarioTest : ScenarioTestBase() {
    init {
        test("the discarded card sets the reflexive damage after the replacement draw") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(2, "Hill Giant")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardInHand(1, "Fiery Encore")
                .withCardInHand(1, "Hill Giant")
                .withLandsOnBattlefield(1, "Mountain", 5)
                .withCardInLibrary(1, "Forest")
                .build()
            val target = game.findPermanent("Hill Giant")!!
            game.castSpell(1, "Fiery Encore").error shouldBe null
            game.resolveStack()
            game.isInGraveyard(1, "Hill Giant") shouldBe true
            game.isInHand(1, "Forest") shouldBe true
            (game.getPendingDecision() is ChooseTargetsDecision) shouldBe true
            game.selectTargets(listOf(target)).error shouldBe null
            game.resolveStack()
            game.isInGraveyard(2, "Hill Giant") shouldBe true
            game.isOnBattlefield("Grizzly Bears") shouldBe true
        }

        test("discarding a land draws but never creates a damage trigger") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardInHand(1, "Fiery Encore")
                .withCardInHand(1, "Forest")
                .withLandsOnBattlefield(1, "Mountain", 5)
                .withCardInLibrary(1, "Hill Giant")
                .build()
            game.castSpell(1, "Fiery Encore").error shouldBe null
            game.resolveStack()
            game.isInGraveyard(1, "Forest") shouldBe true
            game.isInHand(1, "Hill Giant") shouldBe true
            game.state.stack.isEmpty() shouldBe true
            game.isOnBattlefield("Grizzly Bears") shouldBe true
        }
    }
}
