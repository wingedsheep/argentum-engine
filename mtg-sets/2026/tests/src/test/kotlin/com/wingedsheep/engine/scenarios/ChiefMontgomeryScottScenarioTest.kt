package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import io.kotest.matchers.shouldBe

class ChiefMontgomeryScottScenarioTest : ScenarioTestBase() {
    init {
        test("three different land names among six lands grant the entry counters for the chosen card type") {
            for (selected in listOf("Starship Enterprise", "Grizzly Bears")) {
                val game = scenario().withPlayers()
                    .withCardOnBattlefield(1, "Chief Montgomery Scott")
                    .withCardInHand(1, "Starship Enterprise")
                    .withCardInHand(1, "Grizzly Bears")
                    .withLandsOnBattlefield(1, "Forest", 3)
                    .withLandsOnBattlefield(1, "Island", 2)
                    .withLandsOnBattlefield(1, "Mountain", 1)
                    .build()

                val source = game.findPermanent("Chief Montgomery Scott")!!
                val ability = cardRegistry.getCard("Chief Montgomery Scott")!!.activatedAbilities.single()
                game.execute(ActivateAbility(game.player1Id, source, ability.id)).error shouldBe null
                game.resolveStack()
                game.selectCards(game.findCardsInHand(1, selected)).error shouldBe null
                game.resolveStack()

                val counters = game.state.getEntity(game.findPermanent(selected)!!)?.get<CountersComponent>()
                val isShip = selected == "Starship Enterprise"
                counters?.getCount(CounterType.CHARGE) shouldBe (if (isShip) 3 else 0)
                counters?.getCount(CounterType.PLUS_ONE_PLUS_ONE) shouldBe (if (isShip) 0 else 3)
                game.handSize(1) shouldBe 1
            }
        }
    }
}
