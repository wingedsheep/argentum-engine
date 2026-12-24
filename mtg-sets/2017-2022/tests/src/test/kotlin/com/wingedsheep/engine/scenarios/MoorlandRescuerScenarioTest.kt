package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import io.kotest.matchers.shouldBe

class MoorlandRescuerScenarioTest : ScenarioTestBase() {
    init {
        test("the cap uses last known power and the Rescuer cannot return itself") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Moorland Rescuer")
                .withCardInGraveyard(1, "Hill Giant")
                .withCardInGraveyard(1, "Grizzly Bears")
                .withCardInGraveyard(1, "Craw Wurm")
                .withCardInHand(1, "Murder")
                .withLandsOnBattlefield(1, "Swamp", 3)
                .build()
            val rescuer = game.findPermanent("Moorland Rescuer")!!
            game.state = game.state.updateEntity(rescuer) {
                it.with(CountersComponent(mapOf(CounterType.PLUS_ONE_PLUS_ONE to 1)))
            }
            game.castSpell(1, "Murder", rescuer).error shouldBe null
            game.resolveStack()
            val decision = game.getPendingDecision() as SelectCardsDecision
            decision.maxTotalPower shouldBe 5
            decision.options.contains(rescuer) shouldBe false
            game.selectCards(listOf(
                game.findCardsInGraveyard(1, "Hill Giant").single(),
                game.findCardsInGraveyard(1, "Grizzly Bears").single()
            )).error shouldBe null
            game.resolveStack()
            game.isInExile(1, "Moorland Rescuer") shouldBe true
            game.isOnBattlefield("Hill Giant") shouldBe true
            game.isOnBattlefield("Grizzly Bears") shouldBe true
            game.isInGraveyard(1, "Craw Wurm") shouldBe true
        }
    }
}
