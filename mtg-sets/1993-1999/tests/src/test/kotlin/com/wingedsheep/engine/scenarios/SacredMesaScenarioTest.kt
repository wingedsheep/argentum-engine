package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class SacredMesaScenarioTest : ScenarioTestBase() {
    init {
        fun upkeepWith(creature: String): TestGame {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Sacred Mesa")
                .withCardOnBattlefield(1, creature)
                .withCardInLibrary(1, "Plains")
                .withCardInLibrary(2, "Plains")
                .withActivePlayer(2)
                .inPhase(Phase.ENDING, Step.END)
                .build()
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.resolveStack()
            return game
        }

        test("a creature that isn't a Pegasus can't pay the upkeep") {
            val game = upkeepWith("Grizzly Bears")
            game.state.pendingDecision shouldBe null
            game.isInGraveyard(1, "Sacred Mesa") shouldBe true
            game.isOnBattlefield("Grizzly Bears") shouldBe true
        }

        test("sacrificing a Pegasus keeps it") {
            val game = upkeepWith("Mesa Pegasus")
            game.selectCards(listOf(game.findPermanent("Mesa Pegasus")!!)).error shouldBe null
            game.resolveStack()
            game.isOnBattlefield("Sacred Mesa") shouldBe true
            game.isInGraveyard(1, "Mesa Pegasus") shouldBe true
        }
    }
}
