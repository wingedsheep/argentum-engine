package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class CorpseDanceScenarioTest : ScenarioTestBase() {
    init {
        test("returns only the top creature card and exiles it at the end step") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Corpse Dance")
                .withLandsOnBattlefield(1, "Swamp", 3)
                .withCardInGraveyard(1, "Grizzly Bears")
                .withCardInGraveyard(1, "Hill Giant")
                .withCardInGraveyard(1, "Swamp")
                .build()
            game.castSpell(1, "Corpse Dance").error shouldBe null
            game.resolveStack()
            game.isInGraveyard(1, "Grizzly Bears") shouldBe true
            game.isInGraveyard(1, "Swamp") shouldBe true
            game.state.projectedState.hasKeyword(game.findPermanent("Hill Giant")!!, Keyword.HASTE) shouldBe true
            game.passUntilPhase(Phase.ENDING, Step.END)
            game.resolveStack()
            game.isInExile(1, "Hill Giant") shouldBe true
        }
    }
}
