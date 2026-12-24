package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class MinionOfTheWastesScenarioTest : ScenarioTestBase() {
    init {
        test("power and toughness are fixed by the life paid on entry") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Minion of the Wastes")
                .withLandsOnBattlefield(1, "Swamp", 6)
                .build()
            game.castSpell(1, "Minion of the Wastes").error shouldBe null
            game.resolveStack()
            game.chooseNumber(7).error shouldBe null
            game.resolveStack()
            game.getLifeTotal(1) shouldBe 13
            val minion = game.findPermanent("Minion of the Wastes")!!
            game.state.projectedState.getPower(minion) shouldBe 7
            game.state.projectedState.getToughness(minion) shouldBe 7
        }
    }
}
