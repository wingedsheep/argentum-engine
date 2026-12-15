package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Scenario tests for Aether Membrane — "Defender; reach. Whenever this creature blocks a creature,
 * return that creature to its owner's hand at end of combat."
 *
 * The bounce is delayed: the blocked creature is still around through combat damage and only goes
 * home at end of combat. Per the 2007 ruling it returns only if it's still on the battlefield, so a
 * blocked creature that died in the meantime stays in the graveyard.
 */
class AetherMembraneScenarioTest : ScenarioTestBase() {

    init {
        context("Aether Membrane") {

            test("a blocked flyer returns to its owner's hand at end of combat") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardOnBattlefield(1, "Wind Drake")
                    .withCardOnBattlefield(2, "Aether Membrane")
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
                game.declareAttackers(mapOf("Wind Drake" to 2)).error shouldBe null
                game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
                withClue("reach lets the Wall block a flyer") {
                    game.declareBlockers(mapOf("Aether Membrane" to listOf("Wind Drake"))).error shouldBe null
                }
                game.resolveStack()

                withClue("the bounce waits for end of combat") {
                    game.isOnBattlefield("Wind Drake") shouldBe true
                }

                game.passUntilPhase(Phase.POSTCOMBAT_MAIN, Step.POSTCOMBAT_MAIN)

                withClue("the blocked creature went back to its owner's hand") {
                    game.isOnBattlefield("Wind Drake") shouldBe false
                    game.isInHand(1, "Wind Drake") shouldBe true
                }
                game.isOnBattlefield("Aether Membrane") shouldBe true
            }

            test("a blocked creature that died before end of combat stays in the graveyard") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardOnBattlefield(1, "Grizzly Bears")
                    .withCardInHand(1, "Shock")
                    .withLandsOnBattlefield(1, "Mountain", 1)
                    .withCardOnBattlefield(2, "Aether Membrane")
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
                game.declareAttackers(mapOf("Grizzly Bears" to 2)).error shouldBe null
                game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
                game.declareBlockers(mapOf("Aether Membrane" to listOf("Grizzly Bears"))).error shouldBe null
                game.resolveStack()

                // The delayed trigger is set up; now the Bears die before end of combat.
                game.castSpell(1, "Shock", game.findPermanent("Grizzly Bears")!!).error shouldBe null
                game.resolveStack()
                game.isInGraveyard(1, "Grizzly Bears") shouldBe true

                game.passUntilPhase(Phase.POSTCOMBAT_MAIN, Step.POSTCOMBAT_MAIN)

                withClue("only a creature still on the battlefield is returned") {
                    game.isInGraveyard(1, "Grizzly Bears") shouldBe true
                    game.isInHand(1, "Grizzly Bears") shouldBe false
                }
            }
        }
    }
}
