package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import io.kotest.matchers.shouldBe

class EmpoweredAutogeneratorScenarioTest : ScenarioTestBase() {
    init {
        test("auto-pay counts the charge counter the activation itself adds") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Empowered Autogenerator")
                .withCardInHand(1, "Llanowar Elves")
                .withCardInHand(1, "Grizzly Bears")
                .build()
            // One charge counter after the activation is one mana: not enough for the Bears.
            game.getLegalActions(1).none { it.description.startsWith("Cast Grizzly Bears") && it.isAffordable } shouldBe true
            game.castSpell(1, "Llanowar Elves").error shouldBe null
            game.resolveStack()
            game.isOnBattlefield("Llanowar Elves") shouldBe true
            game.state.getEntity(game.findPermanent("Empowered Autogenerator")!!)!!
                .get<CountersComponent>()!!.getCount(CounterType.CHARGE) shouldBe 1
        }

        test("with a counter on it already, one tap pays for a two-mana spell") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Empowered Autogenerator")
                .withCardInHand(1, "Savannah Lions")
                .withCardInHand(1, "Watchwolf")
                .withCardInHand(1, "Runeclaw Bear")
                .withLandsOnBattlefield(1, "Forest", 1)
                .build()
            game.state = game.state.updateEntity(game.findPermanent("Empowered Autogenerator")!!) {
                it.with(CountersComponent().withAdded(CounterType.CHARGE, 1))
            }
            game.castSpell(1, "Runeclaw Bear").error shouldBe null
            game.resolveStack()
            game.isOnBattlefield("Runeclaw Bear") shouldBe true
        }
    }
}
