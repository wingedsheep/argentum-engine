package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseOptionDecision
import com.wingedsheep.engine.core.OptionChosenResponse
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Etherwrought Page (Alara Reborn #108) — {1}{W}{U}{B} Artifact.
 *
 * "At the beginning of your upkeep, choose one — You gain 2 life; Surveil 1; Each opponent
 * loses 1 life."
 */
class EtherwroughtPageScenarioTest : ScenarioTestBase() {

    private fun upkeepGame(): TestGame {
        var builder = scenario()
            .withPlayers("Player1", "Player2")
            .withCardOnBattlefield(1, "Etherwrought Page")
            .withActivePlayer(1)
            .inPhase(Phase.BEGINNING, Step.UNTAP)
        repeat(5) { builder = builder.withCardInLibrary(1, "Swamp") }
        repeat(5) { builder = builder.withCardInLibrary(2, "Swamp") }
        val game = builder.build()
        game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
        game.resolveStack()
        return game
    }

    private fun TestGame.chooseMode(description: String) {
        val decision = getPendingDecision().shouldBeInstanceOf<ChooseOptionDecision>()
        decision.options shouldContain description
        submitDecision(OptionChosenResponse(decision.id, decision.options.indexOf(description))).error shouldBe null
        if (state.stack.isNotEmpty()) resolveStack()
    }

    init {
        test("upkeep: choosing 'each opponent loses 1 life' drains the opponent") {
            val game = upkeepGame()
            game.chooseMode("Each opponent loses 1 life")

            game.getLifeTotal(2) shouldBe 19
            game.getLifeTotal(1) shouldBe 20
        }

        test("upkeep: choosing 'you gain 2 life' gains 2") {
            val game = upkeepGame()
            game.chooseMode("You gain 2 life")

            game.getLifeTotal(1) shouldBe 22
            game.getLifeTotal(2) shouldBe 20
        }
    }
}
