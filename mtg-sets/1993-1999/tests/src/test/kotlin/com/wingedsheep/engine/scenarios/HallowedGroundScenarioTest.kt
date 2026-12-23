package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class HallowedGroundScenarioTest : ScenarioTestBase() {
    init {
        test("returns a nonsnow land") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Hallowed Ground")
                .withCardOnBattlefield(1, "Forest")
                .withLandsOnBattlefield(1, "Plains", 2)
                .build()

            val ability = cardRegistry.getCard("Hallowed Ground")!!.script.activatedAbilities.single()
            game.execute(ActivateAbility(
                game.player1Id, game.findPermanent("Hallowed Ground")!!, ability.id,
                targets = listOf(ChosenTarget.Permanent(game.findPermanent("Forest")!!))
            )).error shouldBe null
            game.resolveStack()
            game.isInHand(1, "Forest") shouldBe true
        }
    }
}
