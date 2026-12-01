package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Slash Panther (NPH #96) — {4}{R/P} Artifact Creature — Phyrexian Cat, 4/2.
 *
 *   ({R/P} can be paid with either {R} or 2 life.)
 *   Haste
 */
class SlashPantherScenarioTest : ScenarioTestBase() {
    init {
        context("Slash Panther") {
            test("casts for its mana cost as a 4/2 with haste") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardInHand(1, "Slash Panther")
                    .withLandsOnBattlefield(1, "Mountain", 5)
                    .withActivePlayer(1)
                    .withPriorityPlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val cast = game.castSpell(1, "Slash Panther")
                withClue("cast should succeed: ${cast.error}") { cast.error shouldBe null }
                game.resolveStack()

                val creature = game.findPermanent("Slash Panther")!!
                val projected = game.state.projectedState
                projected.getPower(creature) shouldBe 4
                projected.getToughness(creature) shouldBe 2
                projected.hasKeyword(creature, Keyword.HASTE) shouldBe true
            }
        }
    }
}
