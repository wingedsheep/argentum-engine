package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class GrandmotherGobyScenarioTest : ScenarioTestBase() {

    init {
        test("a countered Divination makes three Merfolk instead of drawing") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Grandmother Goby")
                .withCardInHand(1, "Divination")
                .withLandsOnBattlefield(1, "Island", 3)
                .apply { repeat(10) { withCardInLibrary(1, "Forest") } }
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Divination").error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()

            game.isInGraveyard(1, "Divination") shouldBe true
            game.findPermanents("Merfolk Token").size shouldBe 3
            game.handSize(1) shouldBe 0
        }
    }
}
