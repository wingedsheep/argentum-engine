package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseOptionDecision
import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.core.OptionChosenResponse
import com.wingedsheep.engine.core.TargetsResponse
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Inquisitor Exarch (NPH #12) — {W}{W} Creature — Phyrexian Cleric, 2/2.
 *
 *   When this creature enters, choose one —
 *   • You gain 2 life.
 *   • Target opponent loses 2 life.
 */
class InquisitorExarchScenarioTest : ScenarioTestBase() {

    private fun castAndChoose(modePrefix: String): TestGame {
        val game = scenario()
            .withPlayers("Player1", "Player2")
            .withCardInHand(1, "Inquisitor Exarch")
            .withLandsOnBattlefield(1, "Plains", 2)
            .withActivePlayer(1)
            .withPriorityPlayer(1)
            .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            .build()

        val cast = game.castSpell(1, "Inquisitor Exarch")
        withClue("cast should succeed: ${cast.error}") { cast.error shouldBe null }
        game.resolveStack()

        val decision = game.getPendingDecision().shouldBeInstanceOf<ChooseOptionDecision>()
        val index = decision.options.indexOfFirst { it.startsWith(modePrefix) }
        check(index >= 0) { "$modePrefix not offered; options=${decision.options}" }
        game.submitDecision(OptionChosenResponse(decision.id, index)).error shouldBe null

        val targets = game.getPendingDecision()
        if (targets is ChooseTargetsDecision) {
            game.submitDecision(TargetsResponse(targets.id, mapOf(0 to listOf(game.player2Id)))).error shouldBe null
        }
        game.resolveStack()
        return game
    }

    init {
        context("Inquisitor Exarch") {
            test("first mode: you gain 2 life") {
                val game = castAndChoose("You gain 2 life")
                game.getLifeTotal(1) shouldBe 22
                game.getLifeTotal(2) shouldBe 20
            }

            test("second mode: target opponent loses 2 life") {
                val game = castAndChoose("Target opponent loses 2 life")
                game.getLifeTotal(1) shouldBe 20
                game.getLifeTotal(2) shouldBe 18
            }
        }
    }
}
