package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Maul Splicer (NPH #114) — {6}{G} Creature — Phyrexian Human Artificer, 1/1.
 *
 *   When this creature enters, create two 3/3 colorless Phyrexian Golem artifact creature tokens.
 *   Golem creatures you control have trample.
 */
class MaulSplicerScenarioTest : ScenarioTestBase() {
    init {
        context("Maul Splicer") {
            test("creates two 3/3 Golems with trample; the Splicer and an opponent's Golem don't trample") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardInHand(1, "Maul Splicer")
                    .withCardOnBattlefield(2, "Cobalt Golem")
                    .withLandsOnBattlefield(1, "Forest", 7)
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val cast = game.castSpell(1, "Maul Splicer")
                withClue("cast should succeed: ${cast.error}") { cast.error shouldBe null }
                game.resolveStack()

                val golems = game.findPermanents("Phyrexian Golem Token")
                withClue("two Phyrexian Golem tokens were created") { golems.size shouldBe 2 }
                val projected = game.state.projectedState
                golems.forEach { golem ->
                    projected.getPower(golem) shouldBe 3
                    projected.getToughness(golem) shouldBe 3
                    projected.hasType(golem, "ARTIFACT") shouldBe true
                    projected.hasKeyword(golem, Keyword.TRAMPLE) shouldBe true
                }
                projected.hasKeyword(game.findPermanent("Maul Splicer")!!, Keyword.TRAMPLE) shouldBe false
                projected.hasKeyword(game.findPermanent("Cobalt Golem")!!, Keyword.TRAMPLE) shouldBe false
            }
        }
    }
}
