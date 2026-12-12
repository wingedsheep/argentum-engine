package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

/** Gift of Granite — Flash makes the toughness boost a combat trick. */
class GiftOfGraniteScenarioTest : ScenarioTestBase() {

    init {
        test("cast on the opponent's turn, it gives +0/+2") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardInHand(1, "Gift of Granite")
                .withLandsOnBattlefield(1, "Plains", 1)
                .withActivePlayer(2)
                .withPriorityPlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val bears = game.findPermanent("Grizzly Bears")!!
            game.castSpell(1, "Gift of Granite", bears).error shouldBe null
            game.resolveStack()
            game.state.projectedState.getPower(bears) shouldBe 2
            game.state.projectedState.getToughness(bears) shouldBe 4
        }
    }
}
