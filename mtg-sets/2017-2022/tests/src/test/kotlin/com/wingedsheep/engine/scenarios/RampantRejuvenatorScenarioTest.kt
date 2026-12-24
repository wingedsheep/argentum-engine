package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class RampantRejuvenatorScenarioTest : ScenarioTestBase() {

    init {
        test("search limit uses the creature's last power including the Aura") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Rampant Rejuvenator")
                .withCardInHand(1, "Holy Strength")
                .withCardInHand(1, "Murder")
                .withLandsOnBattlefield(1, "Forest", 4)
                .withLandsOnBattlefield(1, "Swamp", 3)
                .withCardOnBattlefield(1, "Plains")
                .withCardInLibrary(1, "Island")
                .withCardInLibrary(1, "Mountain")
                .withCardInLibrary(1, "Swamp")
                .withCardInLibrary(1, "Plains")
                .withCardInLibrary(1, "Grizzly Bears")
                .build()
            game.castSpell(1, "Rampant Rejuvenator").error shouldBe null
            game.resolveStack()
            val plant = game.findPermanent("Rampant Rejuvenator")!!
            game.state.projectedState.getPower(plant) shouldBe 2
            game.castSpell(1, "Holy Strength", plant).error shouldBe null
            game.resolveStack()
            game.castSpell(1, "Murder", plant).error shouldBe null
            game.resolveStack()

            val search = game.getPendingDecision() as SelectCardsDecision
            search.minSelections shouldBe 0
            search.maxSelections shouldBe 3
            search.options.size shouldBe 4
            game.selectCards(game.findCardsInLibrary(1, "Island")).error shouldBe null
            game.resolveStack()
            game.isOnBattlefield("Island") shouldBe true
            game.librarySize(1) shouldBe 4
        }
    }
}
