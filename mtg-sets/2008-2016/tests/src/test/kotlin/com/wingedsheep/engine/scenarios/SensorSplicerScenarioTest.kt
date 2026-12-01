package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Sensor Splicer (NPH #22) — {4}{W} Creature — Phyrexian Artificer, 1/1.
 *
 *   When this creature enters, create a 3/3 colorless Phyrexian Golem artifact creature token.
 *   Golem creatures you control have vigilance.
 */
class SensorSplicerScenarioTest : ScenarioTestBase() {
    init {
        context("Sensor Splicer") {
            test("creates a 3/3 Golem with vigilance; the Splicer and an opponent's Golem don't get it") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardInHand(1, "Sensor Splicer")
                    .withCardOnBattlefield(2, "Cobalt Golem")
                    .withLandsOnBattlefield(1, "Plains", 5)
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val cast = game.castSpell(1, "Sensor Splicer")
                withClue("cast should succeed: ${cast.error}") { cast.error shouldBe null }
                game.resolveStack()

                val golem = game.findPermanents("Phyrexian Golem Token").single()
                val projected = game.state.projectedState
                projected.getPower(golem) shouldBe 3
                projected.getToughness(golem) shouldBe 3
                projected.hasType(golem, "ARTIFACT") shouldBe true
                projected.hasKeyword(golem, Keyword.VIGILANCE) shouldBe true
                projected.hasKeyword(game.findPermanent("Sensor Splicer")!!, Keyword.VIGILANCE) shouldBe false
                projected.hasKeyword(game.findPermanent("Cobalt Golem")!!, Keyword.VIGILANCE) shouldBe false
            }
        }
    }
}
