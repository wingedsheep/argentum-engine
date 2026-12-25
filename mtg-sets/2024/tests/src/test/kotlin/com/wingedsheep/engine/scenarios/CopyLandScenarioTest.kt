package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class CopyLandScenarioTest : ScenarioTestBase() {

    init {
        test("the copied land retains the enchantment type") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Copy Land")
                .withLandsOnBattlefield(1, "Island", 3)
                .withCardOnBattlefield(2, "Forest")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Copy Land").error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            if (game.getPendingDecision() is YesNoDecision) {
                game.answerYesNo(true).error shouldBe null
                if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            }

            game.selectCards(listOf(game.findPermanent("Forest")!!)).error shouldBe null
            game.resolveStack()
            val copy = game.findPermanents("Forest").single { game.state.projectedState.getController(it) == game.player1Id }
            game.state.projectedState.hasType(copy, "LAND") shouldBe true
            game.state.projectedState.hasType(copy, "ENCHANTMENT") shouldBe true
        }
    }
}
