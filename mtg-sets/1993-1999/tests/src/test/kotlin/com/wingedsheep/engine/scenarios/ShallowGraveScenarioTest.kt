package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class ShallowGraveScenarioTest : ScenarioTestBase() {
    init {
        test("finds the top creature under a noncreature, grants haste and exiles it") {
            val game = scenario().withPlayers()
                .withLandsOnBattlefield(1, "Swamp", 2)
                .withCardInHand(1, "Shallow Grave")
                .withCardInGraveyard(1, "Hill Giant")
                .withCardInGraveyard(1, "Grizzly Bears")
                .withCardInGraveyard(1, "Island")
                .build()
            game.castSpell(1, "Shallow Grave").error shouldBe null
            game.resolveStack()
            game.isInGraveyard(1, "Hill Giant") shouldBe true
            game.isInGraveyard(1, "Island") shouldBe true
            val bears = game.findPermanent("Grizzly Bears")!!
            game.state.projectedState.hasKeyword(bears, Keyword.HASTE) shouldBe true
            game.passUntilPhase(Phase.ENDING, Step.END)
            game.resolveStack()
            game.isInExile(1, "Grizzly Bears") shouldBe true
        }
    }
}
