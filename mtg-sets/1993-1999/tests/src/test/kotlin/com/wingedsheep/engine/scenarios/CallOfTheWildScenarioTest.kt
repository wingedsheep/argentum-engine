package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class CallOfTheWildScenarioTest : ScenarioTestBase() {
    init {
        test("noncreatures go to the graveyard and creatures enter") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Call of the Wild")
                .withLandsOnBattlefield(1, "Forest", 8)
                .withCardInLibrary(1, "Island")
                .withCardInLibrary(1, "Grizzly Bears")
                .build()
            game.execute(ActivateAbility(
                game.player1Id, game.findPermanent("Call of the Wild")!!,
                cardRegistry.getCard("Call of the Wild")!!.activatedAbilities[0].id
            )).error shouldBe null
            game.resolveStack()
            game.isInGraveyard(1, "Island") shouldBe true
            game.execute(ActivateAbility(
                game.player1Id, game.findPermanent("Call of the Wild")!!,
                cardRegistry.getCard("Call of the Wild")!!.activatedAbilities[0].id
            )).error shouldBe null
            game.resolveStack()
            game.isOnBattlefield("Grizzly Bears") shouldBe true
        }
    }
}
