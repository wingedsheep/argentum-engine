package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CardsSelectedResponse
import com.wingedsheep.engine.core.DecisionSubmittedEvent
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.core.VoteCastEvent
import com.wingedsheep.engine.core.VotingFinishedEvent
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class TrapTheTrespassersScenarioTest : ScenarioTestBase() {

    init {
        test("votes stay secret until reveal and both votes for one creature add stun counters") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Trap the Trespassers")
                .withLandsOnBattlefield(1, "Island", 3)
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Hill Giant")
                .withCardOnBattlefield(2, "Walking Corpse")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Trap the Trespassers").error shouldBe null
            game.resolveStack()

            val vote = game.getPendingDecision() as SelectCardsDecision
            val giantId = game.findPermanent("Hill Giant")!!
            vote.options.toSet() shouldBe setOf(giantId, game.findPermanent("Walking Corpse")!!)
            val first = game.submitDecision(CardsSelectedResponse(vote.id, listOf(giantId)))
            first.error shouldBe null
            first.events.filterIsInstance<VoteCastEvent>().size shouldBe 0
            first.events.filterIsInstance<DecisionSubmittedEvent>().all { it.description == null } shouldBe true

            val second = game.getPendingDecision() as SelectCardsDecision
            second.previouslyChosenPermanents shouldBe emptyList()
            second.prompt shouldBe vote.prompt
            val result = game.submitDecision(CardsSelectedResponse(second.id, listOf(giantId)))
            result.events.filterIsInstance<VoteCastEvent>().size shouldBe 2
            result.events.filterIsInstance<VotingFinishedEvent>().size shouldBe 1
            val giant = game.state.getEntity(game.findPermanent("Hill Giant")!!)!!
            giant.get<CountersComponent>()!!.getCount(CounterType.STUN) shouldBe 2
            giant.has<TappedComponent>() shouldBe true
            game.state.getEntity(game.findPermanent("Walking Corpse")!!)!!.has<TappedComponent>() shouldBe false
        }
    }
}
