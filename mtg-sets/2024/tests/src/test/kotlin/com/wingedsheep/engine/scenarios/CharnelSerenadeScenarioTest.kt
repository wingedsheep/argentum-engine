package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class CharnelSerenadeScenarioTest : ScenarioTestBase() {

    init {
        test("an empty library still permits reanimation with finality and the spell suspends itself") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Charnel Serenade")
                .withLandsOnBattlefield(1, "Swamp", 6)
                .withCardInGraveyard(1, "Grizzly Bears")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Charnel Serenade").error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()

            if (game.getPendingDecision() is SelectCardsDecision) {
                game.selectCards(game.findCardsInGraveyard(1, "Grizzly Bears")).error shouldBe null
            }
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            val creature = game.findPermanent("Grizzly Bears")!!
            game.state.getEntity(creature)!!.get<CountersComponent>()!!.getCount(CounterType.FINALITY) shouldBe 1
            game.isInExile(1, "Charnel Serenade") shouldBe true
        }
    }
}
