package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class DanceWithCalamityScenarioTest : ScenarioTestBase() {

    init {
        test("a player can stop without exiling a card after the shuffle") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Dance with Calamity")
                .withLandsOnBattlefield(1, "Mountain", 8)
                .apply { repeat(10) { withCardInLibrary(1, "Forest") } }
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Dance with Calamity").error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()

            game.answerYesNo(false).error shouldBe null
            game.resolveStack()
            game.librarySize(1) shouldBe 10
            game.isInGraveyard(1, "Dance with Calamity") shouldBe true
        }
    }
}
