package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class DesolationScenarioTest : ScenarioTestBase() {

    init {
        test("the player who auto-paid with a Plains sacrifices it and takes damage") {
            val game = scenario()
                .withPlayers()
                .withCardOnBattlefield(2, "Desolation")
                .withLandsOnBattlefield(1, "Plains", 1)
                .withLandsOnBattlefield(2, "Forest", 1)
                .withCardInHand(1, "Savannah Lions")
                .build()

            game.castSpell(1, "Savannah Lions").error shouldBe null
            game.resolveStack()
            game.passUntilPhase(Phase.ENDING, Step.END)
            game.resolveStack()
            if (game.hasPendingDecision()) {
                game.selectCards(listOf(game.findPermanent("Plains")!!)).error shouldBe null
                game.resolveStack()
            }

            game.isInGraveyard(1, "Plains") shouldBe true
            game.isOnBattlefield("Forest") shouldBe true
            game.getLifeTotal(1) shouldBe 18
            game.getLifeTotal(2) shouldBe 20
        }

        test("lands tapped to cast Desolation count but sacrificing a Swamp deals no damage") {
            val game = scenario()
                .withPlayers()
                .withLandsOnBattlefield(1, "Swamp", 3)
                .withCardInHand(1, "Desolation")
                .build()

            game.castSpell(1, "Desolation").error shouldBe null
            game.resolveStack()
            game.passUntilPhase(Phase.ENDING, Step.END)
            game.resolveStack()
            game.selectCards(listOf(game.findPermanents("Swamp").first())).error shouldBe null
            game.resolveStack()

            game.findPermanents("Swamp").size shouldBe 2
            game.getLifeTotal(1) shouldBe 20
        }
    }
}
