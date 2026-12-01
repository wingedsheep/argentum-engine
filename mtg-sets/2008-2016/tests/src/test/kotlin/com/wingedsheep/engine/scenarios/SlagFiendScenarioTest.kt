package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Slag Fiend (NPH #95) — {R} Creature — Phyrexian Construct.
 *
 *   Slag Fiend's power and toughness are each equal to the number of artifact cards in all graveyards.
 */
class SlagFiendScenarioTest : ScenarioTestBase() {
    init {
        context("Slag Fiend") {
            test("counts artifact cards in every graveyard, not other cards") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardOnBattlefield(1, "Slag Fiend")
                    .withCardInGraveyard(1, "Ornithopter")
                    .withCardInGraveyard(2, "Ornithopter")
                    .withCardInGraveyard(2, "Darksteel Relic")
                    .withCardInGraveyard(2, "Grizzly Bears")
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val fiend = game.findPermanent("Slag Fiend")!!
                withClue("three artifact cards across both graveyards; the Bears don't count") {
                    game.state.projectedState.getPower(fiend) shouldBe 3
                    game.state.projectedState.getToughness(fiend) shouldBe 3
                }
            }

            test("is a 0/0 that dies with no artifact cards in graveyards") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardInHand(1, "Slag Fiend")
                    .withLandsOnBattlefield(1, "Mountain", 1)
                    .withActivePlayer(1)
                    .withPriorityPlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                game.castSpell(1, "Slag Fiend").error shouldBe null
                game.resolveStack()
                game.isInGraveyard(1, "Slag Fiend") shouldBe true
            }
        }
    }
}
