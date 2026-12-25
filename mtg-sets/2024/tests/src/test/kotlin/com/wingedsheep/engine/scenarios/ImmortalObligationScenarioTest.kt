package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class ImmortalObligationScenarioTest : ScenarioTestBase() {

    init {
        test("the card returns to the opposing player under a duty counter") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Immortal Obligation")
                .withLandsOnBattlefield(1, "Plains", 2)
                .withCardInGraveyard(2, "Hill Giant")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpellTargetingGraveyardCard(1, "Immortal Obligation", 2, "Hill Giant").error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            val giant = game.findPermanent("Hill Giant")!!
            game.state.projectedState.getController(giant) shouldBe game.player2Id
            game.state.getEntity(giant)!!.get<CountersComponent>()!!.getCount(CounterType.DUTY) shouldBe 1
        }
    }
}
