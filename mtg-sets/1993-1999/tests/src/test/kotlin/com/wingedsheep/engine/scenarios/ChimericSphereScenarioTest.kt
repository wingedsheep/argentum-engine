package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import io.kotest.matchers.shouldBe

class ChimericSphereScenarioTest : ScenarioTestBase() {
    init {
        test("the ground mode removes flying after using the flying mode") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Chimeric Sphere")
                .withLandsOnBattlefield(1, "Forest", 4)
                .build()
            game.execute(ActivateAbility(
                game.player1Id, game.findPermanent("Chimeric Sphere")!!,
                cardRegistry.getCard("Chimeric Sphere")!!.activatedAbilities[0].id
            )).error shouldBe null
            game.resolveStack()
            val sphere = game.findPermanent("Chimeric Sphere")!!
            game.state.projectedState.hasKeyword(sphere, Keyword.FLYING) shouldBe true
            game.execute(ActivateAbility(
                game.player1Id, game.findPermanent("Chimeric Sphere")!!,
                cardRegistry.getCard("Chimeric Sphere")!!.activatedAbilities[1].id
            )).error shouldBe null
            game.resolveStack()
            game.state.projectedState.hasKeyword(sphere, Keyword.FLYING) shouldBe false
            game.state.projectedState.getPower(sphere) shouldBe 3
        }
    }
}
