package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

/**
 * Unmake (EVE #96) — {W/B}{W/B}{W/B} Instant.
 *
 *   Exile target creature.
 */
class UnmakeScenarioTest : ScenarioTestBase() {

    init {
        test("exiles the target creature") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withCardInHand(1, "Unmake")
                .withCardOnBattlefield(2, "Centaur Courser")
                .withLandsOnBattlefield(1, "Plains", 1)
                .withLandsOnBattlefield(1, "Swamp", 2)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Unmake", game.findPermanent("Centaur Courser")!!).error shouldBe null
            game.resolveStack()

            game.isOnBattlefield("Centaur Courser") shouldBe false
            game.isInExile(2, "Centaur Courser") shouldBe true
            game.isInGraveyard(2, "Centaur Courser") shouldBe false
        }
    }
}
