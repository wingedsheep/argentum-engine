package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class GrindstoneScenarioTest : ScenarioTestBase() {
    init {
        test("a shared color repeats the mill and two colorless cards stop it") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Grindstone")
                .withLandsOnBattlefield(1, "Forest", 3)
                .withCardInLibrary(2, "Grizzly Bears")
                .withCardInLibrary(2, "Giant Growth")
                .withCardInLibrary(2, "Forest")
                .withCardInLibrary(2, "Island")
                .withCardInLibrary(2, "Swamp")
                .build()
            game.execute(ActivateAbility(
                game.player1Id, game.findPermanent("Grindstone")!!,
                cardRegistry.getCard("Grindstone")!!.activatedAbilities[0].id,
                listOf(ChosenTarget.Player(game.player2Id))
            )).error shouldBe null
            game.resolveStack()
            game.state.getGraveyard(game.player2Id).size shouldBe 4
            game.state.getLibrary(game.player2Id).size shouldBe 1
        }
    }
}
