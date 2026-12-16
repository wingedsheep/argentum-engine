package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Ghostfire (FUT #115) — {2}{R} Instant.
 *
 * "Ghostfire is colorless. Ghostfire deals 3 damage to any target."
 * Ruling (2007-05-01): Ghostfire is colorless in all zones. Its damage comes from a colorless source.
 */
class GhostfireScenarioTest : ScenarioTestBase() {

    init {
        context("Ghostfire") {

            test("is colorless in hand, on the stack and in the graveyard") {
                val game = scenario()
                    .withPlayers("Player", "Opponent")
                    .withCardInHand(1, "Ghostfire")
                    .withLandsOnBattlefield(1, "Mountain", 3)
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val ghostfire = game.findCardsInHand(1, "Ghostfire").single()
                withClue("in hand") { game.state.projectedState.colorsOf(ghostfire) shouldBe emptySet() }

                game.castSpellTargetingPlayer(1, "Ghostfire", 2).error shouldBe null
                withClue("on the stack") { game.state.projectedState.colorsOf(ghostfire) shouldBe emptySet() }

                game.resolveStack()
                game.getLifeTotal(2) shouldBe 17
                val inGraveyard = game.findCardsInGraveyard(1, "Ghostfire").single()
                withClue("in the graveyard") { game.state.projectedState.colorsOf(inGraveyard) shouldBe emptySet() }
            }

            test("can target and damage a creature with protection from red") {
                val game = scenario()
                    .withPlayers("Player", "Opponent")
                    .withCardOnBattlefield(2, "Knights of Thorn")
                    .withCardInHand(1, "Ghostfire")
                    .withCardInHand(1, "Lightning Bolt")
                    .withLandsOnBattlefield(1, "Mountain", 4)
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val knights = game.findPermanent("Knights of Thorn")!!
                withClue("a red spell can't target a protection-from-red creature") {
                    game.castSpell(1, "Lightning Bolt", knights).error shouldNotBe null
                }

                game.castSpell(1, "Ghostfire", knights).error shouldBe null
                game.resolveStack()

                game.findPermanent("Knights of Thorn") shouldBe null
                game.isInGraveyard(2, "Knights of Thorn") shouldBe true
            }
        }
    }
}
