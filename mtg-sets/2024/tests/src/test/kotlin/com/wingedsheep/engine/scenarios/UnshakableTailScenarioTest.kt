package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class UnshakableTailScenarioTest : ScenarioTestBase() {

    init {
        test("surveilling a creature card into the graveyard investigates") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Unshakable Tail")
                .withLandsOnBattlefield(1, "Swamp", 3)
                .withCardInLibrary(1, "Hill Giant")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Unshakable Tail").error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()

            val choices = game.getPendingDecision() as SelectCardsDecision
            game.selectCards(choices.options).error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            game.findPermanents("Clue").size shouldBe 1
        }
    }
}
