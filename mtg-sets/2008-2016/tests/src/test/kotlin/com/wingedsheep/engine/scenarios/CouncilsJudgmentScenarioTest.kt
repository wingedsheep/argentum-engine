package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CardsSelectedResponse
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain

class CouncilsJudgmentScenarioTest : ScenarioTestBase() {
    init {
        test("players vote by picking permanents, see earlier picks, and a tie exiles both") {
            val game = scenario()
                .withPlayers()
                .withLandsOnBattlefield(1, "Plains", 3)
                .withCardInHand(1, "Council's Judgment")
                .withCardOnBattlefield(1, "Hill Giant")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardOnBattlefield(2, "Serra Angel")
                .withLandsOnBattlefield(2, "Forest", 1)
                .build()
            val (first, second) = game.findPermanents("Grizzly Bears")
            val angel = game.findPermanent("Serra Angel")!!

            game.castSpell(1, "Council's Judgment").error shouldBe null
            game.getClientState(1).cards.getValue(game.state.stack.last()).stackText!! shouldContain
                "each player votes for a nonland permanent you don't control"
            game.resolveStack()

            val mine = game.getPendingDecision() as SelectCardsDecision
            mine.options.toSet() shouldBe setOf(first, second, angel)
            mine.useTargetingUI shouldBe true
            mine.previouslyChosenPermanents shouldBe emptyList()
            game.submitDecision(CardsSelectedResponse(mine.id, listOf(second))).error shouldBe null

            val theirs = game.getPendingDecision() as SelectCardsDecision
            theirs.previouslyChosenPermanents shouldBe listOf(second)
            theirs.prompt shouldContain "votes so far: Grizzly Bears ("
            game.submitDecision(CardsSelectedResponse(theirs.id, listOf(angel))).error shouldBe null

            game.findPermanents("Grizzly Bears") shouldBe listOf(first)
            game.findPermanent("Serra Angel") shouldBe null
        }
    }
}
