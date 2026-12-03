package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Mirran Crusader (MBS #14) — {1}{W}{W} Creature — Human Knight, 2/2.
 *
 * "Double strike, protection from black and from green"
 */
class MirranCrusaderScenarioTest : ScenarioTestBase() {

    init {
        context("Mirran Crusader") {
            test("green creatures can't block it; unblocked, it deals damage twice") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardOnBattlefield(1, "Mirran Crusader", summoningSickness = false)
                    .withCardOnBattlefield(2, "Grizzly Bears")
                    .withActivePlayer(1)
                    .inPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
                    .build()

                game.declareAttackers(mapOf("Mirran Crusader" to 2)).error shouldBe null
                game.advanceToPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
                withClue("protection from green forbids the Bears' block") {
                    game.declareBlockers(mapOf("Grizzly Bears" to listOf("Mirran Crusader"))).error shouldNotBe null
                }
                game.declareNoBlockers().error shouldBe null
                game.passUntilPhase(Phase.POSTCOMBAT_MAIN, Step.POSTCOMBAT_MAIN)

                withClue("double strike: 2 first-strike + 2 regular damage") {
                    game.getLifeTotal(2) shouldBe 16
                }
            }

            test("can't be targeted by black spells") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardOnBattlefield(1, "Mirran Crusader")
                    .withCardInHand(2, "Doom Blade")
                    .withLandsOnBattlefield(2, "Swamp", 2)
                    .withActivePlayer(2)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val crusader = game.findPermanent("Mirran Crusader")!!
                withClue("protection from black makes it an illegal Doom Blade target") {
                    game.castSpell(2, "Doom Blade", crusader).error shouldNotBe null
                }
            }
        }
    }
}
