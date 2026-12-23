package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class WalkingWallScenarioTest : ScenarioTestBase() {
    init {
        test("the activated Wall can attack for three without losing defender") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Walking Wall")
                .withLandsOnBattlefield(1, "Mountain", 3)
                .build()
            game.execute(ActivateAbility(
                game.player1Id, game.findPermanent("Walking Wall")!!,
                cardRegistry.getCard("Walking Wall")!!.activatedAbilities[0].id
            )).error shouldBe null
            game.resolveStack()

            val wall = game.findPermanent("Walking Wall")!!
            game.state.projectedState.hasKeyword(wall, Keyword.DEFENDER) shouldBe true
            game.state.projectedState.getPower(wall) shouldBe 3
            game.state.projectedState.getToughness(wall) shouldBe 5
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Walking Wall" to 2)).error shouldBe null
        }
    }
}
