package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.OrderTriggersDecision
import com.wingedsheep.engine.core.Outcome
import com.wingedsheep.engine.core.TriggerOrderResponse
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Scenario tests for Magnetic Mine (MBS #113) — {4} Artifact.
 *
 *   Whenever another artifact is put into a graveyard from the battlefield, this artifact deals
 *   2 damage to that artifact's controller.
 *
 * The damage goes to the dead artifact's controller, read after it has left the battlefield, and
 * Mine sees artifacts that die alongside it (leaves-the-battlefield triggers look back) but not
 * itself.
 */
class MagneticMineScenarioTest : ScenarioTestBase() {

    init {
        context("Magnetic Mine") {

            test("an opponent's artifact dying deals 2 damage to that opponent, not to you") {
                val game = scenario()
                    .withPlayers("P1", "P2")
                    .withCardOnBattlefield(1, "Magnetic Mine")
                    .withCardInHand(1, "Shatter")
                    .withLandsOnBattlefield(1, "Mountain", 2)
                    .withCardOnBattlefield(2, "Bottle Gnomes")
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val p1Life = game.getLifeTotal(1)
                val p2Life = game.getLifeTotal(2)
                val gnomes = game.findPermanent("Bottle Gnomes")!!

                game.castSpell(1, "Shatter", gnomes).outcome shouldBe Outcome.Done
                game.resolveStack()

                withClue("The artifact's controller takes 2") {
                    game.getLifeTotal(2) shouldBe p2Life - 2
                }
                withClue("Mine's controller is untouched") {
                    game.getLifeTotal(1) shouldBe p1Life
                }
            }

            test("dying alongside other artifacts, Mine damages each one's controller but not for itself") {
                val game = scenario()
                    .withPlayers("P1", "P2")
                    .withCardOnBattlefield(1, "Magnetic Mine")
                    .withCardOnBattlefield(1, "Bottle Gnomes")
                    .withCardOnBattlefield(2, "Bottle Gnomes")
                    .withCardInHand(1, "Shatterstorm")
                    .withLandsOnBattlefield(1, "Mountain", 4)
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val p1Life = game.getLifeTotal(1)
                val p2Life = game.getLifeTotal(2)

                game.castSpell(1, "Shatterstorm").outcome shouldBe Outcome.Done
                var guard = 0
                do {
                    game.resolveStack()
                    val decision = game.state.pendingDecision
                    if (decision is OrderTriggersDecision) {
                        game.submitDecision(TriggerOrderResponse(decision.id, decision.triggers.indices.toList()))
                    }
                } while ((game.state.stack.isNotEmpty() || game.hasPendingDecision()) && guard++ < 10)

                withClue("Every artifact, Mine included, is in a graveyard") {
                    game.isInGraveyard(1, "Magnetic Mine") shouldBe true
                    game.isInGraveyard(1, "Bottle Gnomes") shouldBe true
                    game.isInGraveyard(2, "Bottle Gnomes") shouldBe true
                }
                withClue("Each Gnomes hurts its own controller once; Mine's own death adds nothing") {
                    game.getLifeTotal(1) shouldBe p1Life - 2
                    game.getLifeTotal(2) shouldBe p2Life - 2
                }
            }
        }
    }
}
