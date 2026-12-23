package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class ThoughtLashScenarioTest : ScenarioTestBase() {
    init {
        test("declining cumulative upkeep sacrifices first and puts the library exile on the stack") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(2, "Thought Lash")
                .withCardInLibrary(2, "Forest")
                .withCardInLibrary(2, "Mountain")
                .build()
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.resolveStack()
            game.answerYesNo(false).error shouldBe null
            game.isInGraveyard(2, "Thought Lash") shouldBe true
            game.librarySize(2) shouldBe 2
            game.state.stack.size shouldBe 1
            game.resolveStack()
            game.librarySize(2) shouldBe 0
            game.isInExile(2, "Forest") shouldBe true
        }

        test("paying the first upkeep exiles exactly the top card and keeps the enchantment") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(2, "Thought Lash")
                .withCardInLibrary(2, "Forest")
                .withCardInLibrary(2, "Mountain")
                .build()
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.resolveStack()
            game.answerYesNo(true).error shouldBe null
            game.resolveStack()
            game.librarySize(2) shouldBe 1
            game.isOnBattlefield("Thought Lash") shouldBe true
        }
    }
}
