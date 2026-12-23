package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.all.cards.DiseasedVermin
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class DiseasedVerminScenarioTest : FunSpec({
    fun driver() = GameTestDriver().apply {
        registerCards(TestCards.all)
        registerCard(DiseasedVermin)
        initMirrorMatch(Deck.of("Mountain" to 40), startingPlayer = 0)
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    test("an opponent damaged last turn remains eligible for the upkeep trigger") {
        val d = driver()
        val me = d.player1
        val them = d.player2
        val vermin = d.putCreatureOnBattlefield(me, "Diseased Vermin")
        d.removeSummoningSickness(vermin)
        d.passPriorityUntil(Step.DECLARE_ATTACKERS)
        d.declareAttackers(me, listOf(vermin), them).error shouldBe null
        d.passPriorityUntil(Step.DECLARE_BLOCKERS)
        d.declareNoBlockers(them).error shouldBe null
        d.passPriorityUntil(Step.UPKEEP, me)
        d.getLifeTotal(them) shouldBe 19
        d.state.getEntity(vermin)!!.get<CountersComponent>()!!.getCount(CounterType.INFECTION) shouldBe 1
        if (d.pendingDecision is ChooseTargetsDecision) d.submitTargetSelection(me, listOf(them))
        d.stackSize shouldBe 1
        d.bothPass()
        d.getLifeTotal(them) shouldBe 18
    }

    test("without prior damage there is no eligible opponent") {
        val d = driver()
        d.putCreatureOnBattlefield(d.player1, "Diseased Vermin")
        d.passPriorityUntil(Step.UPKEEP, d.player1)
        d.stackSize shouldBe 0
        d.pendingDecision shouldBe null
    }
})
