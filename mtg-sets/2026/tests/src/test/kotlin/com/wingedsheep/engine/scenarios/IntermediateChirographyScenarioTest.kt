package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class IntermediateChirographyScenarioTest : ScenarioTestBase() {
    init {
        test("The end step remembers a creature that died with a counter") {
            val game = scenario()
                .withPlayers()
                .withCardOnBattlefield(1, "Intermediate Chirography", classLevel = 3)
                .withCardInHand(1, "Ivy Elemental")
                .withCardInHand(1, "Shock")
                .withLandsOnBattlefield(1, "Forest", 2)
                .withLandsOnBattlefield(1, "Mountain", 4)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castXSpell(1, "Ivy Elemental", 1).error shouldBe null
            game.resolveStack()
            game.castSpell(1, "Shock", game.findPermanent("Ivy Elemental")!!).error shouldBe null
            game.resolveStack()
            game.passUntilPhase(Phase.ENDING, Step.END)
            game.resolveStack()
            game.findPermanents("Inkling Token").size shouldBe 1
        }
    }
}
