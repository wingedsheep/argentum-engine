package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class HelmOfObedienceScenarioTest : ScenarioTestBase() {

    private fun TestGame.activate(index: Int = 0, targets: List<ChosenTarget> = emptyList(), x: Int? = null) =
        execute(ActivateAbility(
            player1Id, findPermanent("Helm of Obedience")!!,
            cardRegistry.getCard("Helm of Obedience")!!.script.activatedAbilities[index].id,
            targets, xValue = x
        ))

    init {
        test("stop on the first creature and put it under the activating player's control") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Helm of Obedience").withLandsOnBattlefield(1, "Island", 4)
                .withCardInLibrary(2, "Forest").withCardInLibrary(2, "Hill Giant")
                .withCardInLibrary(2, "Plains").build()
            game.activate(targets = listOf(ChosenTarget.Player(game.player2Id)), x = 3).error shouldBe null
            game.resolveStack()
            game.librarySize(2) shouldBe 1
            game.isInGraveyard(1, "Helm of Obedience") shouldBe true
            game.isInGraveyard(2, "Forest") shouldBe true
            game.state.getBattlefield(game.player1Id).contains(game.findPermanent("Hill Giant")) shouldBe true
        }

        test("X counts arrivals in the graveyard and stops before the next creature") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Helm of Obedience").withLandsOnBattlefield(1, "Island", 2)
                .withCardInLibrary(2, "Forest").withCardInLibrary(2, "Plains")
                .withCardInLibrary(2, "Hill Giant").build()
            game.activate(targets = listOf(ChosenTarget.Player(game.player2Id)), x = 2).error shouldBe null
            game.resolveStack()
            game.librarySize(2) shouldBe 1
            game.graveyardSize(2) shouldBe 2
            game.isOnBattlefield("Helm of Obedience") shouldBe true
        }

        test("an exile replacement can empty the library without reaching X") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Helm of Obedience").withCardOnBattlefield(1, "Leyline of the Void")
                .withCardOnBattlefield(1, "Island")
                .withCardInLibrary(2, "Forest").withCardInLibrary(2, "Hill Giant")
                .withCardInLibrary(2, "Plains").build()
            game.activate(targets = listOf(ChosenTarget.Player(game.player2Id)), x = 1).error shouldBe null
            game.resolveStack()
            game.librarySize(2) shouldBe 0
            game.isInExile(2, "Hill Giant") shouldBe true
            game.graveyardSize(2) shouldBe 0
            game.isOnBattlefield("Helm of Obedience") shouldBe true
        }
    }
}
