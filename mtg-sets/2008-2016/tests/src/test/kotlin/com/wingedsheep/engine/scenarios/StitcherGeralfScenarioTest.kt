package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class StitcherGeralfScenarioTest : ScenarioTestBase() {
    init {
        test("Geralf may select cards from different graveyards and sums only those he exiles") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Stitcher Geralf")
                .withLandsOnBattlefield(1, "Island", 3)
                .withCardInLibrary(1, "Hill Giant")
                .withCardInLibrary(1, "Forest")
                .withCardInLibrary(1, "Llanowar Elves")
                .withCardInLibrary(2, "Grizzly Bears")
                .withCardInLibrary(2, "Forest")
                .withCardInLibrary(2, "Forest")
                .build()
            game.execute(ActivateAbility(
                game.player1Id, game.findPermanent("Stitcher Geralf")!!,
                cardRegistry.getCard("Stitcher Geralf")!!.activatedAbilities[0].id
            )).error shouldBe null
            game.resolveStack()

            val chosen = game.findCardsInGraveyard(1, "Hill Giant") + game.findCardsInGraveyard(2, "Grizzly Bears")
            chosen.size shouldBe 2
            game.selectCards(chosen).error shouldBe null
            game.resolveStack()
            game.isInExile(1, "Hill Giant") shouldBe true
            game.isInExile(2, "Grizzly Bears") shouldBe true
            val zombie = game.findAllPermanents("Zombie Token").single()
            game.state.projectedState.getPower(zombie) shouldBe 5
            game.state.projectedState.getToughness(zombie) shouldBe 5
        }
    }
}
