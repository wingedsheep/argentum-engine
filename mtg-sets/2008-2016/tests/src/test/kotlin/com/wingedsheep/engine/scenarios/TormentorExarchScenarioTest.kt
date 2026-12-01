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
 * Tormentor Exarch (NPH #97) — {3}{R} Creature — Phyrexian Cleric, 2/2.
 *
 *   When this creature enters, choose one —
 *   • Target creature gets +2/+0 until end of turn.
 *   • Target creature gets -0/-2 until end of turn.
 */
class TormentorExarchScenarioTest : ScenarioTestBase() {
    init {
        context("Tormentor Exarch") {
            fun castAndChoose(modePrefix: String): Pair<ScenarioTestBase.TestGame, com.wingedsheep.sdk.model.EntityId> {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardInHand(1, "Tormentor Exarch")
                    .withCardOnBattlefield(2, "Grizzly Bears")
                    .withLandsOnBattlefield(1, "Mountain", 4)
                    .withActivePlayer(1)
                    .withPriorityPlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()
                val bears = game.findPermanent("Grizzly Bears")!!

                game.castSpell(1, "Tormentor Exarch").error shouldBe null
                game.resolveStack()

                val decision = game.getPendingDecision().shouldBeInstanceOf<ChooseOptionDecision>()
                val index = decision.options.indexOfFirst { it.startsWith(modePrefix) }
                check(index >= 0) { "$modePrefix not offered; options=${decision.options}" }
                game.submitDecision(OptionChosenResponse(decision.id, index)).error shouldBe null

                val targets = game.getPendingDecision().shouldBeInstanceOf<ChooseTargetsDecision>()
                game.submitDecision(TargetsResponse(targets.id, mapOf(0 to listOf(bears)))).error shouldBe null
                game.resolveStack()
                return game to bears
            }

            test("first mode: target creature gets +2/+0") {
                val (game, bears) = castAndChoose("Target creature gets +2/+0")
                game.state.projectedState.getPower(bears) shouldBe 4
                game.state.projectedState.getToughness(bears) shouldBe 2
            }

            test("second mode: -0/-2 kills a 2/2") {
                val (game, _) = castAndChoose("Target creature gets -0/-2")
                game.isInGraveyard(2, "Grizzly Bears") shouldBe true
            }
        }
    }
}
