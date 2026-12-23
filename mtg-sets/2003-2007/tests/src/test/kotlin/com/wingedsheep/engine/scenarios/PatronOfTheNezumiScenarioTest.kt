package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class PatronOfTheNezumiScenarioTest : ScenarioTestBase() {
    init {
        test("offering subtracts both black symbols and permits combat timing") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Relentless Rats")
                .withCardInHand(1, "Patron of the Nezumi")
                .withLandsOnBattlefield(1, "Forest", 4)
                .build()
            game.passUntilPhase(Phase.COMBAT, Step.BEGIN_COMBAT)
            game.castSpellWithEmerge(1, "Patron of the Nezumi", "Relentless Rats").error shouldBe null
            game.resolveStack()
            game.isInGraveyard(1, "Relentless Rats") shouldBe true
            game.isOnBattlefield("Patron of the Nezumi") shouldBe true
        }
    }
}
