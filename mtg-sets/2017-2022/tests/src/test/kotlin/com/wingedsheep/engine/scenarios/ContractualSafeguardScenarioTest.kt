package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class ContractualSafeguardScenarioTest : ScenarioTestBase() {

    init {
        test("the main phase shield is available for the choice and goes on every other creature") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Contractual Safeguard")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(1, "Hill Giant")
                .withCardOnBattlefield(2, "Ornithopter")
                .withLandsOnBattlefield(1, "Plains", 3)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val bears = game.findPermanent("Grizzly Bears")!!
            val giant = game.findPermanent("Hill Giant")!!
            game.castSpell(1, "Contractual Safeguard").error shouldBe null
            game.resolveStack()
            game.selectCards(listOf(bears)).error shouldBe null
            if (game.getPendingDecision() is SelectCardsDecision) game.selectCards(listOf(bears)).error shouldBe null
            game.resolveStack()
            game.state.getEntity(bears)?.get<CountersComponent>()?.getCount(CounterType.SHIELD) shouldBe 1
            game.state.getEntity(giant)?.get<CountersComponent>()?.getCount(CounterType.SHIELD) shouldBe 1
            game.state.getEntity(game.findPermanent("Ornithopter")!!)?.get<CountersComponent>() shouldBe null
        }
    }
}
