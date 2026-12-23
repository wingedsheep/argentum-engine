package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Keyword
import io.kotest.matchers.shouldBe

class LightningBlowScenarioTest : ScenarioTestBase() {
    init {
        test("draw waits for the next player’s upkeep") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Lightning Blow")
                .withLandsOnBattlefield(1, "Plains", 3)
                .withCardInLibrary(1, "Swamp")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .build()

            game.castSpell(1, "Lightning Blow", game.findPermanent("Grizzly Bears")!!).error shouldBe null
            game.resolveStack()
            game.state.projectedState.hasKeyword(game.findPermanent("Grizzly Bears")!!, Keyword.FIRST_STRIKE) shouldBe true
            game.isInHand(1, "Swamp") shouldBe false
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.resolveStack()
            game.isInHand(1, "Swamp") shouldBe true
        }
    }
}
