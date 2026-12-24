package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class NevThePracticalDeanScenarioTest : ScenarioTestBase() {
    init {
        test("Nev grows by the announced X only once and shares trample with creatures with counters") {
            val game = scenario()
                .withPlayers()
                .withCardOnBattlefield(1, "Nev, the Practical Dean")
                .withCardInHand(1, "Ivy Elemental")
                .withCardInHand(1, "Ivy Elemental")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withLandsOnBattlefield(1, "Forest", 7)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val nev = game.findPermanent("Nev, the Practical Dean")!!
            val before = game.state.projectedState.getPower(nev)!!
            game.castXSpell(1, "Ivy Elemental", 3).error shouldBe null
            game.resolveStack()
            game.state.projectedState.getPower(nev) shouldBe before + 3
            game.state.projectedState.hasKeyword(nev, Keyword.TRAMPLE) shouldBe true
            game.state.projectedState.hasKeyword(game.findPermanent("Ivy Elemental")!!, Keyword.TRAMPLE) shouldBe true
            game.state.projectedState.hasKeyword(game.findPermanent("Grizzly Bears")!!, Keyword.TRAMPLE) shouldBe false
            game.castXSpell(1, "Ivy Elemental", 2).error shouldBe null
            game.resolveStack()
            game.state.projectedState.getPower(nev) shouldBe before + 3
        }
    }
}
