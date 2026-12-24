package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.scripting.ChoiceSlot
import io.kotest.matchers.shouldBe

class HughFirstOfManyScenarioTest : ScenarioTestBase() {

    init {
        test("paying the granted colored replicate cost creates a permanent copy") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Hugh, First of Many")
                .withCardInHand(1, "Sol Ring")
                .withLandsOnBattlefield(1, "Island", 4)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val card = game.findCardsInHand(1, "Sol Ring").single()
            game.execute(CastSpell(
                game.player1Id, card,
                declaredCostSlot = ChoiceSlot.REPLICATED, declaredCostTimes = 1
            )).error shouldBe null
            game.resolveStack()
            game.findPermanents("Sol Ring").size shouldBe 2
        }

        test("four Plains cannot pay the blue part of replicate") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Hugh, First of Many")
                .withCardInHand(1, "Sol Ring")
                .withLandsOnBattlefield(1, "Plains", 4)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val card = game.findCardsInHand(1, "Sol Ring").single()
            val result = game.execute(CastSpell(
                game.player1Id, card,
                declaredCostSlot = ChoiceSlot.REPLICATED, declaredCostTimes = 1
            ))
            (result.error != null) shouldBe true
            game.findPermanents("Sol Ring").size shouldBe 0
        }
    }
}
