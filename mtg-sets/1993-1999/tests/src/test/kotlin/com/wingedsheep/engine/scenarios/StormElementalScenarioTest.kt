package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class StormElementalScenarioTest : ScenarioTestBase() {
    init {
        test("the card exiled for the activation controls the boost, even after the library changes") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Storm Elemental")
                .withLandsOnBattlefield(1, "Island", 2)
                .withCardInLibrary(1, "Snow-Covered Forest")
                .withCardInLibrary(1, "Forest")
                .build()
            val source = game.findPermanent("Storm Elemental")!!
            repeat(2) {
                game.execute(ActivateAbility(
                    game.player1Id, source,
                    cardRegistry.getCard("Storm Elemental")!!.script.activatedAbilities[1].id,
                )).error shouldBe null
            }
            game.librarySize(1) shouldBe 0
            game.state.projectedState.getPower(source) shouldBe 3
            game.resolveStack()
            game.state.projectedState.getPower(source) shouldBe 4
        }
    }
}
