package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import io.kotest.matchers.shouldBe

class RebbecArchitectOfAscensionScenarioTest : ScenarioTestBase() {
    init {
        test("protection tracks the mana values of artifacts that are still under your control") {
            val game = scenario()
                .withPlayers()
                .withCardOnBattlefield(1, "Rebbec, Architect of Ascension")
                .withCardOnBattlefield(1, "Sol Ring")
                .withCardOnBattlefield(1, "Bonesplitter")
                .withCardOnBattlefield(1, "Ornithopter")
                .withCardOnBattlefield(2, "Fellwar Stone")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val thopter = game.findPermanent("Ornithopter")!!
            val ring = game.findPermanent("Sol Ring")!!
            fun protectedFrom(value: Int) = game.state.projectedState.hasKeyword(thopter, "PROTECTION_FROM_MANAVALUE_EQ_$value")
            protectedFrom(0) shouldBe true
            protectedFrom(1) shouldBe true
            protectedFrom(2) shouldBe false
            // Two one-mana artifacts give the same protection. It lasts until both leave.
            val axe = game.findPermanent("Bonesplitter")!!
            game.state = zones.moveToZone(game.state, axe, Zone.HAND).state
            protectedFrom(0) shouldBe true
            protectedFrom(1) shouldBe true
            protectedFrom(2) shouldBe false
            game.state = zones.moveToZone(game.state, ring, Zone.HAND).state
            protectedFrom(1) shouldBe false
            protectedFrom(0) shouldBe true
        }
    }
}
