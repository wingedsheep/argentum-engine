package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Stalker Hag (EVE #129) — {B/G}{B/G}{B/G} Creature — Hag 3/2.
 *
 *   Swampwalk, forestwalk
 */
class StalkerHagScenarioTest : ScenarioTestBase() {

    private fun attackInto(defenderLand: String) = scenario()
        .withPlayers("P1", "P2")
        .withCardOnBattlefield(1, "Stalker Hag")
        .withCardOnBattlefield(2, "Grizzly Bears")
        .withLandsOnBattlefield(2, defenderLand, 1)
        .withActivePlayer(1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        .build()
        .also { game ->
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Stalker Hag" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
        }

    init {
        test("can't be blocked while the defending player controls a Forest") {
            val game = attackInto("Forest")
            withClue("forestwalk") {
                game.declareBlockers(mapOf("Grizzly Bears" to listOf("Stalker Hag"))).error shouldNotBe null
            }
        }

        test("can't be blocked while the defending player controls a Swamp") {
            val game = attackInto("Swamp")
            withClue("swampwalk") {
                game.declareBlockers(mapOf("Grizzly Bears" to listOf("Stalker Hag"))).error shouldNotBe null
            }
        }

        test("can be blocked when the defending player controls neither") {
            val game = attackInto("Plains")
            game.declareBlockers(mapOf("Grizzly Bears" to listOf("Stalker Hag"))).error shouldBe null
        }
    }
}
