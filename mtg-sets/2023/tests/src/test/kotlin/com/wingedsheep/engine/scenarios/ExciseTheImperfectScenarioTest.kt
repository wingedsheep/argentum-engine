package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class ExciseTheImperfectScenarioTest : ScenarioTestBase() {

    init {
        test("the former controller incubates using the exiled permanent’s mana value") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Excise the Imperfect")
                .withLandsOnBattlefield(1, "Plains", 3)
                .withCardOnBattlefield(2, "Hill Giant")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Excise the Imperfect", game.findPermanent("Hill Giant")!!).error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            game.isInExile(2, "Hill Giant") shouldBe true
            val token = game.findPermanent("Incubator")!!
            game.state.projectedState.getController(token) shouldBe game.player2Id
            game.state.getEntity(token)!!.get<CountersComponent>()!!.getCount(CounterType.PLUS_ONE_PLUS_ONE) shouldBe 4
        }
    }
}
