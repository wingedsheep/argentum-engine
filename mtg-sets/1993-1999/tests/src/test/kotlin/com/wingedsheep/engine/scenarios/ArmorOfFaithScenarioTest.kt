package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class ArmorOfFaithScenarioTest : ScenarioTestBase() {
    init {
        test("temporary toughness stacks with the static bonus") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardAttachedTo(1, "Armor of Faith", "Grizzly Bears")
                .withLandsOnBattlefield(1, "Plains", 1)
                .build()

            val ability = cardRegistry.getCard("Armor of Faith")!!.script.activatedAbilities.single()
            game.execute(ActivateAbility(
                game.player1Id, game.findPermanent("Armor of Faith")!!, ability.id
            )).error shouldBe null
            game.resolveStack()
            val bear = game.findPermanent("Grizzly Bears")!!
            game.state.projectedState.getToughness(bear) shouldBe 4
            game.state.projectedState.getPower(bear) shouldBe 3
        }
    }
}
