package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import io.kotest.matchers.shouldBe

class AnyaMercilessAngelScenarioTest : ScenarioTestBase() {
    init {
        test("less than half the starting life total enables both effects") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Anya, Merciless Angel")
                .withLifeTotal(2, 9)
                .build()
            val angel = game.findPermanent("Anya, Merciless Angel")!!
            game.state.projectedState.getPower(angel) shouldBe 7
            game.state.projectedState.hasKeyword(angel, Keyword.INDESTRUCTIBLE) shouldBe true
        }

        test("exactly half does not grant a bonus") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Anya, Merciless Angel")
                .withLifeTotal(2, 10)
                .build()
            val angel = game.findPermanent("Anya, Merciless Angel")!!
            game.state.projectedState.getPower(angel) shouldBe 4
            game.state.projectedState.hasKeyword(angel, Keyword.INDESTRUCTIBLE) shouldBe false
        }
    }
}
