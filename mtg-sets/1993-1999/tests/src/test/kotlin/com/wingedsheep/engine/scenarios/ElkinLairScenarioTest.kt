package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class ElkinLairScenarioTest : ScenarioTestBase() {
    init {
        for (cast in listOf(true, false)) {
            test("the opponent's upkeep card is ${if (cast) "playable" else "moved to the graveyard at end step"}") {
                val game = scenario().withPlayers()
                    .withCardOnBattlefield(1, "Elkin Lair")
                    .withCardInHand(2, "Grizzly Bears")
                    .withLandsOnBattlefield(2, "Forest", 2)
                    .withCardInLibrary(2, "Forest")
                    .build()
                game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
                game.resolveStack()
                game.isInExile(2, "Grizzly Bears") shouldBe true
                game.passUntilPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                if (cast) {
                    game.castSpellFromExile(2, "Grizzly Bears").error shouldBe null
                    game.resolveStack()
                }
                game.passUntilPhase(Phase.ENDING, Step.END)
                game.resolveStack()
                game.isInExile(2, "Grizzly Bears") shouldBe false
                game.isOnBattlefield("Grizzly Bears") shouldBe cast
                game.isInGraveyard(2, "Grizzly Bears") shouldBe !cast
            }
        }
    }
}
