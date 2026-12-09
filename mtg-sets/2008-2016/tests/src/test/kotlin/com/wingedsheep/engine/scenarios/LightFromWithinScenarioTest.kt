package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

/**
 * Light from Within (EVE #10) — {2}{W}{W} Enchantment.
 *
 *   Chroma — Each creature you control gets +1/+1 for each white mana symbol in its mana cost.
 */
class LightFromWithinScenarioTest : ScenarioTestBase() {

    init {
        test("each creature you control is pumped by its own white pips, hybrid included") {
            val game = scenario()
                .withPlayers("Player1", "Player2")
                .withCardOnBattlefield(1, "Light from Within")
                .withCardOnBattlefield(1, "Serra Angel")          // {3}{W}{W}: +2/+2
                .withCardOnBattlefield(1, "Gwyllion Hedge-Mage")  // {2}{W/B}: +1/+1
                .withCardOnBattlefield(1, "Grizzly Bears")        // {1}{G}: +0/+0
                .withCardOnBattlefield(2, "Serra Angel")          // opponent's: unaffected
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val projected = game.state.projectedState
            val angels = game.findAllPermanents("Serra Angel")
            val myAngel = angels.single { projected.getController(it) == game.player1Id }
            val theirAngel = angels.single { projected.getController(it) == game.player2Id }

            projected.getPower(myAngel) shouldBe 6
            projected.getToughness(myAngel) shouldBe 6

            val mage = game.findPermanent("Gwyllion Hedge-Mage")!!
            projected.getPower(mage) shouldBe 3
            projected.getToughness(mage) shouldBe 3

            val bears = game.findPermanent("Grizzly Bears")!!
            projected.getPower(bears) shouldBe 2
            projected.getToughness(bears) shouldBe 2

            projected.getPower(theirAngel) shouldBe 4
            projected.getToughness(theirAngel) shouldBe 4
        }
    }
}
