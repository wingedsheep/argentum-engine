package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class ChitteringDispatcherScenarioTest : ScenarioTestBase() {

    init {
        test("leaving the battlefield makes a Spawn even when bounced") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Chittering Dispatcher")
                .withCardInHand(1, "Unsummon")
                .withLandsOnBattlefield(1, "Island", 1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Unsummon", game.findPermanent("Chittering Dispatcher")!!).error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            game.isInHand(1, "Chittering Dispatcher") shouldBe true
            val permanent = game.findPermanent("Eldrazi Spawn Token")!!
            game.state.projectedState.getPower(permanent) shouldBe 0
            game.state.projectedState.getToughness(permanent) shouldBe 1
        }
    }
}
