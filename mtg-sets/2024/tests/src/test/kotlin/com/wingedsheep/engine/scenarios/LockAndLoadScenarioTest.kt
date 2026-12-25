package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class LockAndLoadScenarioTest : ScenarioTestBase() {
    init {
        test("Lock and Load counts earlier instants but excludes itself") {
            val game = scenario()
                .withPlayers("Alice", "Bob")
                .withCardInHand(1, "Lock and Load")
                .withCardInHand(1, "Lightning Bolt")
                .withLandsOnBattlefield(1, "Island", 3)
                .withLandsOnBattlefield(1, "Mountain", 1)
                .withCardInLibrary(1, "Forest")
                .withCardInLibrary(1, "Forest")
                .withCardInLibrary(1, "Forest")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpellTargetingPlayer(1, "Lightning Bolt", 2).error shouldBe null
            game.resolveStack()
            game.castSpell(1, "Lock and Load").error shouldBe null
            game.resolveStack()

            game.handSize(1) shouldBe 2
            game.librarySize(1) shouldBe 1
        }
    }
}
