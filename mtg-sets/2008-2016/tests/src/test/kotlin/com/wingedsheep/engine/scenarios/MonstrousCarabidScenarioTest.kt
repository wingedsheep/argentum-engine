package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Monstrous Carabid (Alara Reborn #43) — {3}{B}{R} Creature — Insect 4/4.
 *
 * "This creature attacks each combat if able. Cycling {B/R}"
 */
class MonstrousCarabidScenarioTest : ScenarioTestBase() {
    init {
        test("it must be declared as an attacker when able") {
            val game = scenario()
                .withPlayers("Player1", "Player2")
                .withCardOnBattlefield(1, "Monstrous Carabid")
                .withActivePlayer(1)
                .inPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
                .build()

            game.declareAttackers(emptyMap()).error shouldNotBe null
            game.declareAttackers(mapOf("Monstrous Carabid" to 2)).error shouldBe null
        }

        test("cycling it for the hybrid {B/R} draws a card") {
            val game = scenario()
                .withPlayers("Player1", "Player2")
                .withCardInHand(1, "Monstrous Carabid")
                .withLandsOnBattlefield(1, "Mountain", 1)
                .withCardInLibrary(1, "Swamp")
                .withCardInLibrary(2, "Swamp")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.cycleCard(1, "Monstrous Carabid").error shouldBe null
            game.resolveStack()

            game.isInGraveyard(1, "Monstrous Carabid") shouldBe true
            game.isInHand(1, "Swamp") shouldBe true
        }
    }
}
