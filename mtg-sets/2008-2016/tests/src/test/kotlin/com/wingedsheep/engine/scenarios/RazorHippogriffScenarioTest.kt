package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Razor Hippogriff (SOM #17) — {3}{W}{W} Creature — Hippogriff 3/3.
 *
 *   Flying
 *   When this creature enters, return target artifact card from your graveyard to your hand.
 *   You gain life equal to that card's mana value.
 */
class RazorHippogriffScenarioTest : ScenarioTestBase() {

    init {
        context("Razor Hippogriff") {
            test("returns an artifact card and gains life equal to its mana value") {
                val game = scenario()
                    .withPlayers("Player", "Opponent")
                    .withCardInHand(1, "Razor Hippogriff")
                    .withCardInGraveyard(1, "Myr Battlesphere")
                    .withLandsOnBattlefield(1, "Plains", 5)
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val battlesphere = game.state.getGraveyard(game.player1Id).single()
                game.castSpell(1, "Razor Hippogriff").error shouldBe null
                game.resolveStack()
                game.selectTargets(listOf(battlesphere)).error shouldBe null
                game.resolveStack()

                withClue("Myr Battlesphere returned to hand") { game.isInHand(1, "Myr Battlesphere") shouldBe true }
                withClue("gained 7 life (Battlesphere's mana value)") {
                    game.getLifeTotal(1) shouldBe 27
                }
            }
        }
    }
}
