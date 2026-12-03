package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Rot Wolf (MBS #90) — a creature killed by its infect -1/-1 counters still counts as "dealt damage
 * by Rot Wolf this turn", and the ability triggers even when Rot Wolf dies in the same combat
 * (2011-06-01 ruling). The draw is optional.
 */
class RotWolfScenarioTest : ScenarioTestBase() {
    init {
        fun tradeWithBears(): TestGame {
            val game = scenario().withPlayers("P1", "P2")
                .withCardOnBattlefield(1, "Rot Wolf")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardInLibrary(1, "Forest")
                .withCardInLibrary(2, "Forest")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Rot Wolf" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareBlockers(mapOf("Grizzly Bears" to listOf("Rot Wolf"))).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.COMBAT_DAMAGE)
            game.resolveStack()
            return game
        }

        test("trades with a blocker killed by its -1/-1 counters and may draw") {
            val game = tradeWithBears()
            withClue("both creatures died in the trade") {
                game.isInGraveyard(1, "Rot Wolf") shouldBe true
                game.isInGraveyard(2, "Grizzly Bears") shouldBe true
            }
            withClue("the may-draw is offered") { game.hasPendingDecision() shouldBe true }
            val before = game.handSize(1)
            game.answerYesNo(true).error shouldBe null
            game.resolveStack()
            game.handSize(1) shouldBe before + 1
        }

        test("declining the draw leaves the hand unchanged") {
            val game = tradeWithBears()
            game.hasPendingDecision() shouldBe true
            val before = game.handSize(1)
            game.answerYesNo(false).error shouldBe null
            game.resolveStack()
            game.handSize(1) shouldBe before
        }
    }
}
