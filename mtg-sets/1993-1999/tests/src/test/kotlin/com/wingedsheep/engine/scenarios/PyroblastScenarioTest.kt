package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class PyroblastScenarioTest : ScenarioTestBase() {
    init {
        test("the destroy mode can target any permanent but destroys only a blue one") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardOnBattlefield(2, "Merfolk of the Pearl Trident")
                .withCardInHand(1, "Pyroblast")
                .withLandsOnBattlefield(1, "Mountain", 2)
                .withCardInHand(1, "Pyroblast")
                .build()
            for (name in listOf("Grizzly Bears", "Merfolk of the Pearl Trident")) {
                game.execute(CastSpell(
                    game.player1Id, game.findCardsInHand(1, "Pyroblast").first(),
                    listOf(ChosenTarget.Permanent(game.findPermanent(name)!!)), chosenModes = listOf(1)
                )).error shouldBe null
                game.resolveStack()
            }
            game.isOnBattlefield("Grizzly Bears") shouldBe true
            game.isInGraveyard(2, "Merfolk of the Pearl Trident") shouldBe true
        }
    }
}
