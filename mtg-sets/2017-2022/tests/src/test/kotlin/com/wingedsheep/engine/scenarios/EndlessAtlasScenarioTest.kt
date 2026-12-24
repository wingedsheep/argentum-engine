package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.shouldBe

class EndlessAtlasScenarioTest : ScenarioTestBase() {
    init {
        test("counts the largest group sharing a name, not all lands") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Endless Atlas")
                .withLandsOnBattlefield(1, "Forest", 2)
                .withLandsOnBattlefield(1, "Plains", 1)
                .withCardInLibrary(1, "Grizzly Bears")
                .build()
            game.execute(ActivateAbility(
                game.player1Id, game.findPermanent("Endless Atlas")!!,
                cardRegistry.getCard("Endless Atlas")!!.activatedAbilities[0].id
            )).error shouldNotBe null
        }

        test("three lands of the same name unlock the draw") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Endless Atlas")
                .withLandsOnBattlefield(1, "Forest", 3)
                .withCardInLibrary(1, "Grizzly Bears")
                .build()
            game.execute(ActivateAbility(
                game.player1Id, game.findPermanent("Endless Atlas")!!,
                cardRegistry.getCard("Endless Atlas")!!.activatedAbilities[0].id
            )).error shouldBe null
            game.resolveStack()

            game.findCardsInHand(1, "Grizzly Bears").size shouldBe 1
        }
    }
}
