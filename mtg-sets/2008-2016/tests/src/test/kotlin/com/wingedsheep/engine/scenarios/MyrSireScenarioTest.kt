package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Myr Sire (MBS #116) — {2} Artifact Creature — Phyrexian Myr, 1/1.
 *
 * "When this creature dies, create a 1/1 colorless Phyrexian Myr artifact creature token."
 */
class MyrSireScenarioTest : ScenarioTestBase() {

    init {
        context("Myr Sire") {
            test("dying leaves a 1/1 Phyrexian Myr artifact creature token") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardOnBattlefield(1, "Myr Sire")
                    .withCardInHand(2, "Lightning Bolt")
                    .withLandsOnBattlefield(2, "Mountain", 1)
                    .withActivePlayer(2)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val sire = game.findPermanent("Myr Sire")!!
                game.castSpell(2, "Lightning Bolt", sire).error shouldBe null
                game.resolveStack()

                game.isInGraveyard(1, "Myr Sire") shouldBe true
                val tokens = game.findPermanents("Phyrexian Myr Token")
                withClue("one Phyrexian Myr token under Myr Sire's controller") { tokens.size shouldBe 1 }
                val token = tokens.single()
                val projected = game.state.projectedState
                withClue("it's a colorless 1/1 Phyrexian Myr artifact creature") {
                    projected.getPower(token) shouldBe 1
                    projected.getToughness(token) shouldBe 1
                    projected.hasType(token, "ARTIFACT") shouldBe true
                    projected.hasSubtype(token, "Phyrexian") shouldBe true
                    projected.hasSubtype(token, "Myr") shouldBe true
                    projected.getController(token) shouldBe game.player1Id
                }
            }
        }
    }
}
