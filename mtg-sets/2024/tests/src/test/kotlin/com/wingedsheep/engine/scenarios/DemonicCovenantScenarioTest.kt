package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class DemonicCovenantScenarioTest : ScenarioTestBase() {
    init {
        test("milling Ornithopter and Grizzly Bears keeps the Covenant") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Demonic Covenant")
                .withCardInLibrary(1, "Grizzly Bears")
                .withCardInLibrary(1, "Ornithopter")
                .build()
            game.passUntilPhase(Phase.ENDING, Step.END)
            game.resolveStack()
            game.findPermanents("Demon Token").size shouldBe 1
            game.isOnBattlefield("Demonic Covenant") shouldBe true
        }

        test("milling Hill Giant and Grizzly Bears sacrifices the Covenant") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Demonic Covenant")
                .withCardInLibrary(1, "Grizzly Bears")
                .withCardInLibrary(1, "Hill Giant")
                .build()
            game.passUntilPhase(Phase.ENDING, Step.END)
            game.resolveStack()
            game.findPermanents("Demon Token").size shouldBe 1
            game.isOnBattlefield("Demonic Covenant") shouldBe false
        }
    }
}
