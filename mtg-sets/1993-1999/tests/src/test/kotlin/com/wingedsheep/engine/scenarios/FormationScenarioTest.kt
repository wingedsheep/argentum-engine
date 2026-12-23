package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Keyword
import io.kotest.matchers.shouldBe

class FormationScenarioTest : ScenarioTestBase() {
    init {
        test("draw waits for the next player’s upkeep") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Formation")
                .withLandsOnBattlefield(1, "Plains", 3)
                .withCardInLibrary(1, "Swamp")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .build()

            game.castSpell(1, "Formation", game.findPermanent("Grizzly Bears")!!).error shouldBe null
            game.resolveStack()
            game.state.projectedState.hasKeyword(game.findPermanent("Grizzly Bears")!!, Keyword.BANDING) shouldBe true
            game.isInHand(1, "Swamp") shouldBe false
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.resolveStack()
            game.isInHand(1, "Swamp") shouldBe true
        }
    }
}
