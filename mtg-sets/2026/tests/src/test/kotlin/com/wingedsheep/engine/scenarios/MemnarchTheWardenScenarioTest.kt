package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class MemnarchTheWardenScenarioTest : ScenarioTestBase() {

    init {
        test("the attack draw counts Memnarch itself and another artifact") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Memnarch, the Warden")
                .withCardOnBattlefield(1, "Ornithopter")
                .apply { repeat(10) { withCardInLibrary(1, "Forest") } }
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Memnarch, the Warden" to 2)).error shouldBe null

            game.resolveStack()
            game.handSize(1) shouldBe 2
        }

        test("entering creates two artifact creature tokens") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Memnarch, the Warden")
                .withLandsOnBattlefield(1, "Forest", 10)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Memnarch, the Warden").error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()

            val myr = game.findPermanents("Myr Token")
            myr.size shouldBe 2
            myr.all { game.state.projectedState.hasType(it, "ARTIFACT") } shouldBe true
        }
    }
}
