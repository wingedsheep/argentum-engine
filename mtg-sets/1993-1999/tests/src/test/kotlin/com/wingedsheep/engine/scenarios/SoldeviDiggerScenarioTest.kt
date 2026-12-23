package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class SoldeviDiggerScenarioTest : ScenarioTestBase() {

    private fun TestGame.activate(index: Int = 0, targets: List<ChosenTarget> = emptyList(), x: Int? = null) =
        execute(ActivateAbility(
            player1Id, findPermanent("Soldevi Digger")!!,
            cardRegistry.getCard("Soldevi Digger")!!.script.activatedAbilities[index].id,
            targets, xValue = x
        ))

    init {
        test("only the newest card in the graveyard moves to the bottom of the library") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Soldevi Digger").withLandsOnBattlefield(1, "Swamp", 2)
                .withCardInGraveyard(1, "Plains").withCardInGraveyard(1, "Mountain")
                .withCardInLibrary(1, "Island").build()
            cardRegistry.getCard("Soldevi Digger")!!.readsGraveyardOrder shouldBe true
            game.activate().error shouldBe null
            game.resolveStack()
            game.isInGraveyard(1, "Plains") shouldBe true
            game.state.getLibrary(game.player1Id).last() shouldBe game.findCardsInLibrary(1, "Mountain").single()
        }
    }
}
