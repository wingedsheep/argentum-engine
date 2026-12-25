package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class SiegfriedFamedSwordsmanScenarioTest : ScenarioTestBase() {
    init {
        test("Count creature cards after milling and double the result") {
            val game = scenario()
                .withPlayers("Alice", "Bob")
                .withCardInHand(1, "Siegfried, Famed Swordsman")
                .withLandsOnBattlefield(1, "Swamp", 4)
                .withCardInGraveyard(1, "Grizzly Bears")
                .withCardInLibrary(1, "Hill Giant")
                .withCardInLibrary(1, "Swamp")
                .withCardInLibrary(1, "Ornithopter")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Siegfried, Famed Swordsman").error shouldBe null
            game.resolveStack()

            game.librarySize(1) shouldBe 0
            game.state.projectedState.getPower(game.findPermanent("Siegfried, Famed Swordsman")!!) shouldBe 8
        }
    }
}
