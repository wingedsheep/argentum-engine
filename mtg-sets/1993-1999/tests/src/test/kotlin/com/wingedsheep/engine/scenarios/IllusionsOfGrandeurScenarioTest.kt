package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.player.ManaPoolComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class IllusionsOfGrandeurScenarioTest : ScenarioTestBase() {
    init {
        test("Illusions grants life on entry and takes it back on leaving") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Illusions of Grandeur")
                .withCardInHand(1, "Disenchant")
                .withLandsOnBattlefield(1, "Island", 4)
                .build()
            game.castSpell(1, "Illusions of Grandeur").error shouldBe null
            game.resolveStack()
            game.getLifeTotal(1) shouldBe 40
            game.state = game.state.updateEntity(game.player1Id) { it.with(ManaPoolComponent(white = 2)) }
            game.castSpell(1, "Disenchant", game.findPermanent("Illusions of Grandeur")!!).error shouldBe null
            game.resolveStack()
            game.getLifeTotal(1) shouldBe 20
            game.getLifeTotal(2) shouldBe 20
        }
    }
}
