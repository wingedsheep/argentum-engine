package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class EnduringRenewalScenarioTest : ScenarioTestBase() {
    init {
        test("returns a dead creature but sends a revealed creature draw to the graveyard") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Enduring Renewal")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardInLibrary(1, "Hill Giant")
                .withLandsOnBattlefield(1, "Mountain", 1)
                .withCardInHand(1, "Lightning Bolt")
                .withTurnNumber(3)
                .inPhase(Phase.BEGINNING, Step.UPKEEP)
                .build()

            game.castSpell(1, "Lightning Bolt", game.findPermanent("Grizzly Bears")!!).error shouldBe null
            game.resolveStack()
            game.isInHand(1, "Grizzly Bears") shouldBe true
            game.passUntilPhase(Phase.BEGINNING, Step.DRAW)
            game.isInGraveyard(1, "Hill Giant") shouldBe true
            game.isInHand(1, "Hill Giant") shouldBe false
        }
    }
}
