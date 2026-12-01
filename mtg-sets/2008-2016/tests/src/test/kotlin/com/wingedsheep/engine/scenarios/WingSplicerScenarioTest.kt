package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Wing Splicer (NPH #50) — {3}{U} Creature — Phyrexian Human Artificer, 1/1.
 *
 *   When this creature enters, create a 3/3 colorless Phyrexian Golem artifact creature token.
 *   Golem creatures you control have flying.
 */
class WingSplicerScenarioTest : ScenarioTestBase() {
    init {
        context("Wing Splicer") {
            test("creates a 3/3 Golem with flying; the Splicer and an opponent's Golem don't fly") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardInHand(1, "Wing Splicer")
                    .withCardOnBattlefield(2, "Cobalt Golem")
                    .withLandsOnBattlefield(1, "Island", 4)
                    .withActivePlayer(1)
                    .withPriorityPlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                game.castSpell(1, "Wing Splicer").error shouldBe null
                game.resolveStack()

                val golem = game.findPermanents("Phyrexian Golem Token").single()
                val projected = game.state.projectedState
                projected.getPower(golem) shouldBe 3
                projected.getToughness(golem) shouldBe 3
                projected.hasType(golem, "ARTIFACT") shouldBe true
                projected.hasKeyword(golem, Keyword.FLYING) shouldBe true
                projected.hasKeyword(game.findPermanent("Wing Splicer")!!, Keyword.FLYING) shouldBe false
                projected.hasKeyword(game.findPermanent("Cobalt Golem")!!, Keyword.FLYING) shouldBe false
            }
        }
    }
}
