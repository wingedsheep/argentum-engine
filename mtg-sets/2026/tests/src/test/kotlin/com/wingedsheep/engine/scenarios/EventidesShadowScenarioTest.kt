package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class EventidesShadowScenarioTest : ScenarioTestBase() {

    init {
        test("counts only counters actually removed across both sides") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Eventide's Shadow")
                .withLandsOnBattlefield(1, "Swamp", 5)
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Hill Giant")
                .apply { repeat(10) { withCardInLibrary(1, "Forest") } }
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val subject = game.findPermanent("Grizzly Bears")!!
            game.state = game.state.updateEntity(subject) {
                it.with(CountersComponent(mapOf(CounterType.PLUS_ONE_PLUS_ONE to 2)))
            }
            val giant = game.findPermanent("Hill Giant")!!
            game.state = game.state.updateEntity(giant) {
                it.with(CountersComponent(mapOf(CounterType.CHARGE to 2)))
            }
            game.castSpell(1, "Eventide's Shadow").error shouldBe null
            if (game.state.pendingDecision is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            game.chooseNumber(1).error shouldBe null
            game.chooseNumber(1).error shouldBe null
            game.resolveStack()
            game.handSize(1) shouldBe 2
            game.getLifeTotal(1) shouldBe 18
            game.state.projectedState.getPower(subject) shouldBe 3
            game.state.getEntity(giant)!!.get<CountersComponent>()!!.getCount(CounterType.CHARGE) shouldBe 1
        }
    }
}
