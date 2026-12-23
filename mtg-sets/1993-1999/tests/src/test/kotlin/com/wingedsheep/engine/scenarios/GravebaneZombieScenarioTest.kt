package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class GravebaneZombieScenarioTest : ScenarioTestBase() {
    init {
        test("lethal damage puts the Zombie on top of its owner's library") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Mountain")
                .withCardInHand(1, "Lightning Bolt")
                .withCardOnBattlefield(2, "Gravebane Zombie")
                .withCardInLibrary(2, "Swamp")
                .build()
            val zombie = game.findPermanent("Gravebane Zombie")!!
            val library = game.state.getLibrary(game.player2Id)
            game.castSpell(1, "Lightning Bolt", zombie).error shouldBe null
            game.resolveStack()
            game.isInGraveyard(2, "Gravebane Zombie") shouldBe false
            game.state.getLibrary(game.player2Id) shouldBe listOf(zombie) + library
        }
    }
}
