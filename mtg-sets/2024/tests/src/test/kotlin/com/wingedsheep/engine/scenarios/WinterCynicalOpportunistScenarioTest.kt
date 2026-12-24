package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

class WinterCynicalOpportunistScenarioTest : ScenarioTestBase() {
    init {
        test("choosing fewer than four types is rejected before any cards leave the graveyard") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Winter, Cynical Opportunist")
                .withCardInGraveyard(1, "Ornithopter")
                .withCardInGraveyard(1, "Forest")
                .withCardInGraveyard(1, "Shock")
                .build()
            game.passUntilPhase(Phase.ENDING, Step.END)
            game.resolveStack()
            val options = game.getPendingDecision() as SelectCardsDecision
            options.minDistinctCardTypes shouldBe 4
            val bird = game.findCardsInGraveyard(1, "Ornithopter").single()
            game.selectCards(listOf(bird)).error shouldNotBe null
            game.graveyardSize(1) shouldBe 3
            game.selectCards(options.options).error shouldBe null
            game.resolveStack()
            game.selectCards(listOf(bird)).error shouldBe null
            game.resolveStack()
            game.state.getEntity(bird)!!.get<CountersComponent>()!!.getCount(CounterType.FINALITY) shouldBe 1
            game.isInExile(1, "Shock") shouldBe true
            game.isInExile(1, "Forest") shouldBe true
        }
    }
}
