package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

/**
 * Magefire Wings (Alara Reborn #88) — {U}{R} Enchantment — Aura.
 *
 * "Enchant creature. Enchanted creature gets +2/+0 and has flying."
 */
class MagefireWingsScenarioTest : ScenarioTestBase() {
    init {
        test("casting it on a creature gives +2/+0 and flying") {
            val game = scenario()
                .withPlayers("Player1", "Player2")
                .withCardInHand(1, "Magefire Wings")
                .withLandsOnBattlefield(1, "Island", 1)
                .withLandsOnBattlefield(1, "Mountain", 1)
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardInLibrary(1, "Island")
                .withCardInLibrary(2, "Island")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val bears = game.findPermanent("Grizzly Bears")!!

            game.castSpell(1, "Magefire Wings", bears).error shouldBe null
            game.resolveStack()

            game.isOnBattlefield("Magefire Wings") shouldBe true
            game.state.projectedState.getPower(bears) shouldBe 4
            game.state.projectedState.getToughness(bears) shouldBe 2
            game.state.projectedState.hasKeyword(bears, Keyword.FLYING) shouldBe true
        }
    }
}
