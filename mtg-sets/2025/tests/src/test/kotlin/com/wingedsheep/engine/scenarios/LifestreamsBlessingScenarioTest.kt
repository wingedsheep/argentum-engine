package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class LifestreamsBlessingScenarioTest : ScenarioTestBase() {
    init {
        test("Drawing uses the greatest power at announcement even after removal") {
            val game = scenario()
                .withPlayers("Alice", "Bob")
                .withCardInHand(1, "Lifestream's Blessing")
                .withLandsOnBattlefield(1, "Forest", 6)
                .withCardOnBattlefield(1, "Hill Giant")
                .withCardInHand(2, "Lightning Bolt")
                .withCardOnBattlefield(2, "Mountain")
                .withCardInLibrary(1, "Island")
                .withCardInLibrary(1, "Island")
                .withCardInLibrary(1, "Island")
                .withCardInLibrary(1, "Island")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val giant = game.findPermanent("Hill Giant")!!
            game.castSpell(1, "Lifestream's Blessing").error shouldBe null
            game.passPriority()
            game.castSpell(2, "Lightning Bolt", giant).error shouldBe null
            game.resolveStack()
            game.isInGraveyard(1, "Hill Giant") shouldBe true
            game.handSize(1) shouldBe 3
            game.getLifeTotal(1) shouldBe 20
        }
    }
}
