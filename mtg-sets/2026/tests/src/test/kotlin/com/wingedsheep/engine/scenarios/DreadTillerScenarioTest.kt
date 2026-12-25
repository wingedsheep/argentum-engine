package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class DreadTillerScenarioTest : ScenarioTestBase() {

    init {
        test("a death with a minus counter lets you put a graveyard land onto the battlefield tapped") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Dread Tiller")
                .withCardInHand(1, "Lightning Bolt")
                .withLandsOnBattlefield(1, "Mountain", 1)
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardInGraveyard(1, "Forest")
                .withCardInHand(1, "Island")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val subject = game.findPermanent("Grizzly Bears")!!
            game.state = game.state.updateEntity(subject) {
                it.with(CountersComponent(mapOf(CounterType.MINUS_ONE_MINUS_ONE to 1)))
            }
            game.castSpell(1, "Lightning Bolt", subject).error shouldBe null
            game.resolveStack()
            val forest = game.findCardsInGraveyard(1, "Forest").single()
            val island = game.findCardsInHand(1, "Island").single()
            (game.state.pendingDecision as SelectCardsDecision).options.toSet() shouldBe setOf(forest, island)
            game.selectCards(listOf(forest)).error shouldBe null
            game.resolveStack()
            game.isOnBattlefield("Forest") shouldBe true
            game.state.getEntity(forest)!!.has<TappedComponent>() shouldBe true
        }
    }
}
