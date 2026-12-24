package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class GluttonousHellkiteScenarioTest : ScenarioTestBase() {

    init {
        test("each player sacrifices and both sacrifices increase the entering creature") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Gluttonous Hellkite")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Hill Giant")
                .withLandsOnBattlefield(1, "Forest", 1)
                .withLandsOnBattlefield(1, "Mountain", 3)
                .withLandsOnBattlefield(1, "Swamp", 1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castXSpell(1, "Gluttonous Hellkite", 1).error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            repeat(2) {
                val choice = game.getPendingDecision() as? SelectCardsDecision
                if (choice != null) {
                    game.selectCards(choice.options.take(1)).error shouldBe null
                    game.resolveStack()
                }
            }
            game.isInGraveyard(1, "Grizzly Bears") shouldBe true
            game.isInGraveyard(2, "Hill Giant") shouldBe true
            val permanent = game.findPermanent("Gluttonous Hellkite")!!
            game.state.projectedState.getPower(permanent) shouldBe 7
            game.state.projectedState.getToughness(permanent) shouldBe 7
        }
    }
}
