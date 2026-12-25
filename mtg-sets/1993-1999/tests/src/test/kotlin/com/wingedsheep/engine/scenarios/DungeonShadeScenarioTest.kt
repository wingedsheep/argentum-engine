package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class DungeonShadeScenarioTest : ScenarioTestBase() {
    init {
        test("Each black mana increases both power and toughness") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Dungeon Shade")
                .withLandsOnBattlefield(1, "Swamp", 1)
                .build()
            game.execute(ActivateAbility(
                game.player1Id, game.findPermanent("Dungeon Shade")!!,
                cardRegistry.getCard("Dungeon Shade")!!.activatedAbilities[0].id
            )).error shouldBe null
            game.resolveStack()
            val shade = game.findPermanent("Dungeon Shade")!!
            game.state.projectedState.getPower(shade) shouldBe 2
            game.state.projectedState.getToughness(shade) shouldBe 2
        }
    }
}
