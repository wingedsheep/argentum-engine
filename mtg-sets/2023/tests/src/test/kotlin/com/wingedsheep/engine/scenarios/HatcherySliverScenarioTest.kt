package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.state.components.identity.TokenComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.scripting.ChoiceSlot
import io.kotest.matchers.shouldBe

class HatcherySliverScenarioTest : ScenarioTestBase() {

    init {
        test("a granted replicate payment copies the Sliver permanent spell") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Hatchery Sliver")
                .withCardInHand(1, "Muscle Sliver")
                .withLandsOnBattlefield(1, "Forest", 4)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val sliver = game.findCardsInHand(1, "Muscle Sliver").single()
            game.execute(CastSpell(
                game.player1Id, sliver, declaredCostSlot = ChoiceSlot.REPLICATED, declaredCostTimes = 1
            )).error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            val slivers = game.findPermanents("Muscle Sliver")
            slivers.size shouldBe 2
            slivers.count { game.state.getEntity(it)!!.has<TokenComponent>() } shouldBe 1
        }
    }
}
