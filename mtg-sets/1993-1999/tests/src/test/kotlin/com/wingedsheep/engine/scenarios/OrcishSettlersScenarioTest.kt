package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

class OrcishSettlersScenarioTest : ScenarioTestBase() {
    init {
        test("X of two requires five mana and destroys both targeted lands") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Orcish Settlers")
                .withCardOnBattlefield(2, "Forest")
                .withCardOnBattlefield(2, "Island")
                .withLandsOnBattlefield(1, "Mountain", 5)
                .build()
            val lands = listOf("Forest", "Island").map { ChosenTarget.Permanent(game.findPermanent(it)!!) }
            val action = ActivateAbility(
                game.player1Id, game.findPermanent("Orcish Settlers")!!, cardRegistry.getCard("Orcish Settlers")!!.activatedAbilities.single().id,
                lands, xValue = 2
            )
            game.execute(action.copy(targets = emptyList())).error shouldNotBe null
            game.execute(action.copy(targets = lands.take(1))).error shouldNotBe null
            game.execute(action).error shouldBe null
            game.resolveStack()
            game.isInGraveyard(1, "Orcish Settlers") shouldBe true
            game.isInGraveyard(2, "Forest") shouldBe true
            game.isInGraveyard(2, "Island") shouldBe true
        }
    }
}
