package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class PlanetaryAnnihilationScenarioTest : ScenarioTestBase() {
    init {
        test("after the land choice, a player with fewer than six keeps all lands and creatures take damage") {
            val game = scenario()
                .withPlayers("Alice", "Bob")
                .withCardInHand(1, "Planetary Annihilation")
                .withLandsOnBattlefield(1, "Mountain", 7)
                .withLandsOnBattlefield(2, "Island", 2)
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Planetary Annihilation").error shouldBe null
            game.resolveStack()
            game.isOnBattlefield("Grizzly Bears") shouldBe true
            val kept = game.findPermanents("Mountain").take(6)
            game.selectCards(kept).error shouldBe null
            game.resolveStack()

            game.hasPendingDecision() shouldBe false
            game.findPermanents("Mountain").toSet() shouldBe kept.toSet()
            game.findPermanents("Island").size shouldBe 2
            game.isOnBattlefield("Grizzly Bears") shouldBe false
        }
    }
}
