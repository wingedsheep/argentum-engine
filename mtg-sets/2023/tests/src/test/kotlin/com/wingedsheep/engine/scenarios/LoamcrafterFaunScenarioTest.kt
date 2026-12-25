package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class LoamcrafterFaunScenarioTest : ScenarioTestBase() {

    init {
        test("discarding land puts a separate targeted ability on the stack") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Loamcrafter Faun")
                .withCardInHand(1, "Forest")
                .withCardInGraveyard(1, "Grizzly Bears")
                .withCardInGraveyard(1, "Mind Stone")
                .withLandsOnBattlefield(1, "Forest", 3)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Loamcrafter Faun").error shouldBe null
            game.resolveStack()
            game.selectCards(game.findCardsInHand(1, "Forest")).error shouldBe null
            game.isInGraveyard(1, "Forest") shouldBe true
            game.selectTargets(game.findCardsInGraveyard(1, "Grizzly Bears")).error shouldBe null
            game.state.stack.size shouldBe 1
            game.resolveStack()
            game.isInHand(1, "Grizzly Bears") shouldBe true
            game.isInGraveyard(1, "Mind Stone") shouldBe true
        }
    }
}
