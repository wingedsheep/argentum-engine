package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class GeometricNexusScenarioTest : ScenarioTestBase() {
    init {
        test("counters removed as a cost are remembered after payment") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Geometric Nexus")
                .withCardInHand(1, "Lightning Bolt")
                .withLandsOnBattlefield(1, "Mountain", 7)
                .build()
            game.castSpellTargetingPlayer(1, "Lightning Bolt", 2).error shouldBe null
            game.resolveStack()
            game.execute(ActivateAbility(
                game.player1Id, game.findPermanent("Geometric Nexus")!!,
                cardRegistry.getCard("Geometric Nexus")!!.activatedAbilities[0].id
            )).error shouldBe null
            game.resolveStack()

            game.state.projectedState.getPower(game.findPermanent("Fractal Token")!!) shouldBe 1
        }
    }
}
