package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class SnowHoundScenarioTest : ScenarioTestBase() {
    init {
        test("returns itself and a green creature") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Snow Hound")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(1, "Plains")
                .build()

            val ability = cardRegistry.getCard("Snow Hound")!!.script.activatedAbilities.single()
            game.execute(ActivateAbility(
                game.player1Id, game.findPermanent("Snow Hound")!!, ability.id,
                targets = listOf(ChosenTarget.Permanent(game.findPermanent("Grizzly Bears")!!))
            )).error shouldBe null
            game.resolveStack()
            game.isInHand(1, "Grizzly Bears") shouldBe true
            game.isInHand(1, "Snow Hound") shouldBe true
        }
    }
}
