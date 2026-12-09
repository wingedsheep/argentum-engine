package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Hearthfire Hobgoblin (EVE #141) — {R/W}{R/W}{R/W} Creature — Goblin Soldier 2/2.
 *
 *   Double strike
 */
class HearthfireHobgoblinScenarioTest : ScenarioTestBase() {

    init {
        test("unblocked, it deals its 2 damage twice") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withCardOnBattlefield(1, "Hearthfire Hobgoblin")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Hearthfire Hobgoblin" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.END_COMBAT)

            game.getLifeTotal(2) shouldBe 16
        }

        test("it kills a 2/2 blocker in the first-strike step and takes no damage back") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withCardOnBattlefield(1, "Hearthfire Hobgoblin")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Hearthfire Hobgoblin" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareBlockers(mapOf("Grizzly Bears" to listOf("Hearthfire Hobgoblin"))).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.END_COMBAT)

            game.isInGraveyard(2, "Grizzly Bears") shouldBe true
            withClue("the Bears died before regular damage, so the Hobgoblin survives") {
                game.isOnBattlefield("Hearthfire Hobgoblin") shouldBe true
            }
        }
    }
}
