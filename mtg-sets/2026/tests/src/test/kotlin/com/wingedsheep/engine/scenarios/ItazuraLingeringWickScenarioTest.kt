package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class ItazuraLingeringWickScenarioTest : ScenarioTestBase() {

    init {
        test("the winning opponent takes the bid as damage and can decline the spell before the controller picks") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(2, "Itazura, Lingering Wick")
                .withCardInLibrary(2, "Mountain")
                .withCardInLibrary(2, "Mountain")
                .withCardInLibrary(2, "Grizzly Bears")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.resolveStack()
            game.chooseNumber(4).error shouldBe null
            game.resolveStack()
            game.getLifeTotal(1) shouldBe 16
            val spell = game.getPendingDecision() as SelectCardsDecision
            spell.playerId shouldBe game.player1Id
            val bear = spell.options.single()
            game.skipSelection().error shouldBe null
            game.resolveStack()

            val pick = game.getPendingDecision() as SelectCardsDecision
            pick.playerId shouldBe game.player2Id
            pick.options.size shouldBe 3
            game.selectCards(listOf(bear)).error shouldBe null
            game.resolveStack()
            game.isInHand(2, "Grizzly Bears") shouldBe true
        }
    }
}
