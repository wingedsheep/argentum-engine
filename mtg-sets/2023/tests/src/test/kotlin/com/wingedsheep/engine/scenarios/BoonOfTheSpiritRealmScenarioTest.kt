package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class BoonOfTheSpiritRealmScenarioTest : ScenarioTestBase() {

    init {
        test("blessing counters scale the anthem for creatures on only one side") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Boon of the Spirit Realm")
                .withLandsOnBattlefield(1, "Plains", 8)
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Hill Giant")
                .withCardInHand(1, "Glorious Anthem")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Boon of the Spirit Realm").error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()

            val bears = game.findPermanent("Grizzly Bears")!!
            game.state.projectedState.getPower(bears) shouldBe 3
            game.castSpell(1, "Glorious Anthem").error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            game.state.projectedState.getPower(bears) shouldBe 5
            game.state.projectedState.getPower(game.findPermanent("Hill Giant")!!) shouldBe 3
        }
    }
}
