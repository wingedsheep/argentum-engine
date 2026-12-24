package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import io.kotest.matchers.shouldBe

class MairsilThePretenderScenarioTest : ScenarioTestBase() {
    init {
        test("cards from hand and graveyard are eligible for the same cage counter choice") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Mairsil, the Pretender")
                .withCardInHand(1, "Grizzly Bears")
                .withLandsOnBattlefield(1, "Island", 2)
                .withLandsOnBattlefield(1, "Swamp", 1)
                .withLandsOnBattlefield(1, "Mountain", 1)
                .withCardInGraveyard(1, "Llanowar Elves")
                .build()
            val creature = game.findCardsInGraveyard(1, "Llanowar Elves").single()
            game.castSpell(1, "Mairsil, the Pretender").error shouldBe null
            game.resolveStack()
            val pick = game.state.pendingDecision as SelectCardsDecision
            pick.options.toSet() shouldBe setOf(creature, game.findCardsInHand(1, "Grizzly Bears").single())
            game.selectCards(listOf(creature)).error shouldBe null
            game.resolveStack()
            game.isInExile(1, "Llanowar Elves") shouldBe true
            game.state.getEntity(creature)!!.get<CountersComponent>()!!.getCount(CounterType.CAGE) shouldBe 1
        }
    }
}
