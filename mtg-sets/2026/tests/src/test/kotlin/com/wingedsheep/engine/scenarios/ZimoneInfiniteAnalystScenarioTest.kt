package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class ZimoneInfiniteAnalystScenarioTest : ScenarioTestBase() {
    init {
        test("A spell cast for X equal to zero still consumes the first X cast") {
            val game = scenario()
                .withPlayers()
                .withCardOnBattlefield(1, "Zimone, Infinite Analyst")
                .withCardInHand(1, "Grizzly Bears")
                .withCardInHand(1, "Ivy Elemental")
                .withCardInHand(1, "Ivy Elemental")
                .withLandsOnBattlefield(1, "Forest", 6)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val zimone = game.findPermanent("Zimone, Infinite Analyst")!!
            val before = game.state.projectedState.getPower(zimone)!!
            game.castSpell(1, "Grizzly Bears").error shouldBe null
            game.resolveStack()
            game.state.projectedState.getPower(zimone) shouldBe before
            game.castXSpell(1, "Ivy Elemental", 0).error shouldBe null
            game.resolveStack()
            game.state.projectedState.getPower(zimone) shouldBe before + 2
            game.castXSpell(1, "Ivy Elemental", 2).error shouldBe null
            game.resolveStack()
            game.state.projectedState.getPower(zimone) shouldBe before + 2
        }
    }
}
