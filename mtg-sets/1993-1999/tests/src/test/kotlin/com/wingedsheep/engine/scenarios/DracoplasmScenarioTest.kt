package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class DracoplasmScenarioTest : ScenarioTestBase() {
    init {
        test("locks in power and toughness independently before the chosen creatures leave") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(1, "Ornithopter")
                .withCardOnBattlefield(1, "Hill Giant")
                .withCardInHand(1, "Dracoplasm")
                .withLandsOnBattlefield(1, "Island", 1)
                .withLandsOnBattlefield(1, "Mountain", 1)
                .build()
            game.castSpell(1, "Dracoplasm").error shouldBe null
            game.resolveStack()
            game.selectCards(listOf(game.findPermanent("Grizzly Bears")!!, game.findPermanent("Ornithopter")!!)).error shouldBe null
            game.resolveStack()
            val dracoplasm = game.findPermanent("Dracoplasm")!!
            game.state.projectedState.getPower(dracoplasm) shouldBe 2
            game.state.projectedState.getToughness(dracoplasm) shouldBe 4
            game.isOnBattlefield("Hill Giant") shouldBe true
        }
    }
}
