package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Spined Thopter (NPH #45) — {2}{U/P} Artifact Creature — Phyrexian Thopter, 2/1.
 *
 *   ({U/P} can be paid with either {U} or 2 life.)
 *   Flying
 */
class SpinedThopterScenarioTest : ScenarioTestBase() {
    init {
        context("Spined Thopter") {
            test("casts for its mana cost as a 2/1 with flying") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardInHand(1, "Spined Thopter")
                    .withLandsOnBattlefield(1, "Island", 3)
                    .withActivePlayer(1)
                    .withPriorityPlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val cast = game.castSpell(1, "Spined Thopter")
                withClue("cast should succeed: ${cast.error}") { cast.error shouldBe null }
                game.resolveStack()

                val creature = game.findPermanent("Spined Thopter")!!
                val projected = game.state.projectedState
                projected.getPower(creature) shouldBe 2
                projected.getToughness(creature) shouldBe 1
                projected.hasKeyword(creature, Keyword.FLYING) shouldBe true
            }
        }
    }
}
