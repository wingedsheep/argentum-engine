package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.OrderTriggersDecision
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.core.TriggerOrderResponse
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class ObNixilisTheAscendedScenarioTest : ScenarioTestBase() {

    init {
        test("only destroyed opposing creatures count for life and the end step Angel") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Ob Nixilis, the Ascended")
                .withLandsOnBattlefield(1, "Plains", 7)
                .withCardOnBattlefield(2, "Hill Giant")
                .withCardOnBattlefield(2, "Grizzly Bears", tapped = true)
                .withCardOnBattlefield(1, "Savannah Lions", tapped = true)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Ob Nixilis, the Ascended").error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()

            game.isInGraveyard(2, "Grizzly Bears") shouldBe true
            game.isOnBattlefield("Hill Giant") shouldBe true
            game.isOnBattlefield("Savannah Lions") shouldBe true
            game.getLifeTotal(1) shouldBe 21
            game.passUntilPhase(Phase.ENDING, Step.END)
            val order = game.state.pendingDecision
            if (order is OrderTriggersDecision) {
                game.submitDecision(TriggerOrderResponse(order.id, order.triggers.indices.toList())).error shouldBe null
            }
            game.resolveStack()

            val angel = game.findPermanents("Angel Token").single()
            game.state.projectedState.getPower(angel) shouldBe 4
            game.state.projectedState.hasKeyword(angel, Keyword.FLYING) shouldBe true
        }
    }
}
