package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class AysenCrusaderScenarioTest : ScenarioTestBase() {
    init {
        test("a Soldier Warrior counts once and opposing Soldiers do not count") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Aysen Crusader")
                .withCardOnBattlefield(1, "Sandstone Warrior")
                .withCardOnBattlefield(1, "Deftblade Elite")
                .withCardOnBattlefield(2, "Sandstone Warrior")
                .build()

            val crusader = game.findPermanent("Aysen Crusader")!!
            game.state.projectedState.getPower(crusader) shouldBe 4
            game.state.projectedState.getToughness(crusader) shouldBe 4
        }
    }
}
