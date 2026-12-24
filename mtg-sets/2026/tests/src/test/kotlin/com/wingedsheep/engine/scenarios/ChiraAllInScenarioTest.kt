package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class ChiraAllInScenarioTest : ScenarioTestBase() {

    init {
        test("discarding two at random is one event") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Chira, All In")
                .withCardInHand(1, "Hymn to Tourach")
                .withCardInHand(1, "Forest")
                .withCardInHand(1, "Plains")
                .withLandsOnBattlefield(1, "Swamp", 2)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpellTargetingPlayer(1, "Hymn to Tourach", 1).error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()

            game.handSize(1) shouldBe 0
            game.state.projectedState.getPower(game.findPermanent("Chira, All In")!!) shouldBe 4
            val treasure = game.findPermanents("Treasure").single()
            game.state.getEntity(treasure)!!.has<TappedComponent>() shouldBe true
        }
    }
}
