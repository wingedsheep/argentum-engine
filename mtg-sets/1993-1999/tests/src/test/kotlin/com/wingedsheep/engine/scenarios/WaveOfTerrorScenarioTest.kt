package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class WaveOfTerrorScenarioTest : ScenarioTestBase() {
    init {
        test("after upkeep the draw trigger destroys only creatures with matching mana value") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Wave of Terror")
                .withCardOnBattlefield(2, "Llanowar Elves")
                .withCardOnBattlefield(2, "Mountain")
                .withCardInLibrary(2, "Swamp")
                .build()
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.resolveStack()

            game.answerYesNo(true).error shouldBe null
            game.resolveStack()
            game.passUntilPhase(Phase.BEGINNING, Step.DRAW)
            game.resolveStack()
            game.isOnBattlefield("Grizzly Bears") shouldBe true
            game.isInGraveyard(2, "Llanowar Elves") shouldBe true
        }
    }
}
