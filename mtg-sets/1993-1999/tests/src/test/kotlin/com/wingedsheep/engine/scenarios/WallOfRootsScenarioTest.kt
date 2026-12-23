package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.player.ManaPoolComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

class WallOfRootsScenarioTest : ScenarioTestBase() {
    init {
        test("adding mana puts a -0/-1 counter on the Wall and consumes its activation for the turn") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Wall of Roots", summoningSickness = true)
                .build()
            val wall = game.findPermanent("Wall of Roots")!!
            val addMana = ActivateAbility(game.player1Id, wall, cardRegistry.getCard("Wall of Roots")!!.script.activatedAbilities.single().id)
            game.execute(addMana).error shouldBe null
            game.state.projectedState.getToughness(wall) shouldBe 4
            game.state.getEntity(game.player1Id)!!.get<ManaPoolComponent>()!!.green shouldBe 1
            game.execute(addMana).error shouldNotBe null
        }
    }
}
