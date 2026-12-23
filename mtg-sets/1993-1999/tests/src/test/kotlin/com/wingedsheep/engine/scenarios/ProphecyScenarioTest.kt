package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class ProphecyScenarioTest : ScenarioTestBase() {
    init {
        for (top in listOf("Mountain", "Grizzly Bears")) {
            test("revealing $top checks their card, then draws for us next upkeep") {
                val game = scenario().withPlayers()
                    .withCardInHand(1, "Prophecy")
                    .withCardOnBattlefield(1, "Plains")
                    .withCardInLibrary(1, "Forest")
                    .withCardInLibrary(2, top)
                    .build()
                game.castSpellTargetingPlayer(1, "Prophecy", 2).error shouldBe null
                game.resolveStack()
                game.getLifeTotal(1) shouldBe (if (top == "Mountain") 21 else 20)
                game.handSize(1) shouldBe 0
                game.librarySize(2) shouldBe 1
                game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
                game.resolveStack()
                game.isInHand(1, "Forest") shouldBe true
                game.handSize(2) shouldBe 0
            }
        }
    }
}
