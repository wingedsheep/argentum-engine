package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class IridianMaelstromScenarioTest : ScenarioTestBase() {

    init {
        test("an all-color artifact creature survives while a green creature dies") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Iridian Maelstrom")
                .withCardOnBattlefield(1, "Transguild Courier")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withLandsOnBattlefield(1, "Plains", 1)
                .withLandsOnBattlefield(1, "Island", 1)
                .withLandsOnBattlefield(1, "Swamp", 1)
                .withLandsOnBattlefield(1, "Mountain", 1)
                .withLandsOnBattlefield(1, "Forest", 1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Iridian Maelstrom").error shouldBe null
            game.resolveStack()
            game.isOnBattlefield("Transguild Courier") shouldBe true
            game.isInGraveyard(1, "Grizzly Bears") shouldBe true
        }
    }
}
