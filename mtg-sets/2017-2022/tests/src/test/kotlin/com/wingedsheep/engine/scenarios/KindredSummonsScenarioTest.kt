package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseOptionDecision
import com.wingedsheep.engine.core.OptionChosenResponse
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class KindredSummonsScenarioTest : ScenarioTestBase() {
    init {
        test("choose a type and reveal through nonmatching cards up to the matching count") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(1, "Llanowar Elves")
                .withCardInHand(1, "Kindred Summons")
                .withLandsOnBattlefield(1, "Forest", 7)
                .withCardInLibrary(1, "Llanowar Elves")
                .withCardInLibrary(1, "Grizzly Bears")
                .build()
            game.castSpell(1, "Kindred Summons").error shouldBe null
            game.resolveStack()

            val choice = game.state.pendingDecision as ChooseOptionDecision
            val index = choice.options.indexOfFirst { it.equals("Bear", ignoreCase = true) }
            game.submitDecision(OptionChosenResponse(choice.id, index)).error shouldBe null
            game.resolveStack()

            game.findPermanents("Grizzly Bears").size shouldBe 2
            game.librarySize(1) shouldBe 1
        }
    }
}
