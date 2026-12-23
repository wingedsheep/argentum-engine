package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class AbductionScenarioTest : ScenarioTestBase() {
    init {
        test("the Aura untaps and controls a creature but death returns it to its owner") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Abduction")
                .withCardInHand(1, "Lightning Bolt")
                .withLandsOnBattlefield(1, "Island", 4)
                .withLandsOnBattlefield(1, "Mountain", 3)
                .withCardOnBattlefield(2, "Grizzly Bears", tapped = true)
                .build()
            val bear = game.findPermanent("Grizzly Bears")!!
            game.castSpell(1, "Abduction", bear).error shouldBe null
            game.resolveStack()
            game.state.projectedState.getController(bear) shouldBe game.player1Id
            game.state.getEntity(bear)!!.has<TappedComponent>() shouldBe false
            game.castSpell(1, "Lightning Bolt", bear).error shouldBe null
            game.resolveStack()
            game.isInGraveyard(1, "Abduction") shouldBe true
            game.state.projectedState.getController(game.findPermanent("Grizzly Bears")!!) shouldBe game.player2Id
        }
    }
}
