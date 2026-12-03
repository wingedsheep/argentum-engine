package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Rally the Forces (MBS #73) — {2}{R} Instant.
 *
 * "Attacking creatures get +1/+0 and gain first strike until end of turn."
 */
class RallyTheForcesScenarioTest : ScenarioTestBase() {

    init {
        context("Rally the Forces") {
            test("an attacker gets +1/+0 and first strike and kills its blocker first; non-attackers are untouched") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardOnBattlefield(1, "Grizzly Bears")
                    .withCardOnBattlefield(1, "Centaur Courser")
                    .withCardInHand(1, "Rally the Forces")
                    .withLandsOnBattlefield(1, "Mountain", 3)
                    .withCardOnBattlefield(2, "Hill Giant")
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
                game.declareAttackers(mapOf("Grizzly Bears" to 2)).error shouldBe null

                val cast = game.castSpell(1, "Rally the Forces")
                withClue("cast should succeed: ${cast.error}") { cast.error shouldBe null }
                game.resolveStack()

                game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
                game.declareBlockers(mapOf("Hill Giant" to listOf("Grizzly Bears"))).error shouldBe null

                val bears = game.findPermanent("Grizzly Bears")!!
                val courser = game.findPermanent("Centaur Courser")!!
                val projected = game.state.projectedState
                projected.getPower(bears) shouldBe 3
                projected.getToughness(bears) shouldBe 2
                projected.hasKeyword(bears, Keyword.FIRST_STRIKE) shouldBe true
                withClue("the creature that isn't attacking gets nothing") {
                    projected.getPower(courser) shouldBe 3
                    projected.hasKeyword(courser, Keyword.FIRST_STRIKE) shouldBe false
                }

                game.passUntilPhase(Phase.POSTCOMBAT_MAIN, Step.POSTCOMBAT_MAIN)
                withClue("3 first-strike damage kills the 3/3 before it strikes back") {
                    game.isOnBattlefield("Hill Giant") shouldBe false
                    game.isOnBattlefield("Grizzly Bears") shouldBe true
                }
            }
        }
    }
}
