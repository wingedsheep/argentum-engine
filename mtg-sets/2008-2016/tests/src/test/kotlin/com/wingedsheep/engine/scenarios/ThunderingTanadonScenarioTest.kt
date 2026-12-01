package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Thundering Tanadon (NPH #122) — {4}{G/P}{G/P} Artifact Creature — Phyrexian Beast, 5/4.
 *
 *   ({G/P} can be paid with either {G} or 2 life.)
 *   Trample
 */
class ThunderingTanadonScenarioTest : ScenarioTestBase() {
    init {
        context("Thundering Tanadon") {
            test("casts for its mana cost as a 5/4 with trample") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardInHand(1, "Thundering Tanadon")
                    .withLandsOnBattlefield(1, "Forest", 6)
                    .withActivePlayer(1)
                    .withPriorityPlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val cast = game.castSpell(1, "Thundering Tanadon")
                withClue("cast should succeed: ${cast.error}") { cast.error shouldBe null }
                game.resolveStack()

                val creature = game.findPermanent("Thundering Tanadon")!!
                val projected = game.state.projectedState
                projected.getPower(creature) shouldBe 5
                projected.getToughness(creature) shouldBe 4
                projected.hasKeyword(creature, Keyword.TRAMPLE) shouldBe true
            }
        }
    }
}
