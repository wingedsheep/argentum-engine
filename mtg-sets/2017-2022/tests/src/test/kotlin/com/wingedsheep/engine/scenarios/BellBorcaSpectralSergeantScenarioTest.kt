package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import io.kotest.matchers.shouldBe

class BellBorcaSpectralSergeantScenarioTest : ScenarioTestBase() {
    init {
        test("takes the greatest exile value observed by this incarnation even after the card returns") {
            val game = scenario()
                .withPlayers()
                .withCardOnBattlefield(1, "Bell Borca, Spectral Sergeant")
                .withCardOnBattlefield(2, "Hill Giant")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val bell = game.findPermanent("Bell Borca, Spectral Sergeant")!!
            val giant = game.findPermanent("Hill Giant")!!
            val bears = game.findPermanent("Grizzly Bears")!!
            game.state.projectedState.getPower(bell) shouldBe 0
            game.state = zones.moveToZone(game.state, giant, Zone.EXILE).state
            game.state.projectedState.getPower(bell) shouldBe 4
            game.state = zones.moveToZone(game.state, giant, Zone.HAND).state
            game.state = zones.moveToZone(game.state, bears, Zone.EXILE).state
            game.state.projectedState.getPower(bell) shouldBe 4
            game.state = zones.moveToZone(game.state, bell, Zone.EXILE).state
            game.state = zones.moveToZone(game.state, bell, Zone.BATTLEFIELD).state
            game.state.projectedState.getPower(bell) shouldBe 0
        }
    }
}
