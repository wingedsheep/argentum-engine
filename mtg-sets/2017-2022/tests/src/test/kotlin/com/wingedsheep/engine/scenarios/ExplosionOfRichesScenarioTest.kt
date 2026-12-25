package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class ExplosionOfRichesScenarioTest : ScenarioTestBase() {
    init {
        test("a voluntary second draw also deals damage to the original caster’s opponent") {
            val game = scenario()
                .withPlayers()
                .withCardInHand(1, "Explosion of Riches")
                .withCardInLibrary(1, "Island")
                .withCardInLibrary(2, "Swamp")
                .withLandsOnBattlefield(1, "Mountain", 6)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            game.castSpell(1, "Explosion of Riches").error shouldBe null
            game.resolveStack()
            game.answerYesNo(true).error shouldBe null
            game.resolveStack()
            game.isInHand(1, "Island") shouldBe true
            game.isInHand(2, "Swamp") shouldBe true
            game.getLifeTotal(1) shouldBe 20
            game.getLifeTotal(2) shouldBe 10
        }
    }
}
