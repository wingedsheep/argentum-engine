package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class BenthicAnomalyScenarioTest : ScenarioTestBase() {

    init {
        test("one opponent provides both the copied creature and the total stats") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Benthic Anomaly")
                .withLandsOnBattlefield(1, "Island", 7)
                .withCardOnBattlefield(2, "Hill Giant")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Benthic Anomaly").error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()

            repeat(2) {
                val choice = game.getPendingDecision() as? SelectCardsDecision
                if (choice != null) {
                    game.selectCards(choice.options.take(1)).error shouldBe null
                    game.resolveStack()
                }
            }
            val copy = game.findPermanents("Hill Giant").single { game.state.projectedState.getController(it) == game.player1Id }
            game.state.projectedState.hasSubtype(copy, "Eldrazi") shouldBe true
            game.state.projectedState.getPower(copy) shouldBe 3
            game.state.projectedState.getToughness(copy) shouldBe 3
        }
    }
}
