package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class InfernalDarknessScenarioTest : ScenarioTestBase() {
    init {
        test("a Forest pays the black portion of the first cumulative upkeep along with one life") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Infernal Darkness")
                .withLandsOnBattlefield(1, "Forest", 1)
                .inPhase(Phase.BEGINNING, Step.UNTAP)
                .build()
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.resolveStack()
            game.answerYesNo(true).error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            game.getLifeTotal(1) shouldBe 19
            game.isOnBattlefield("Infernal Darkness") shouldBe true
            game.state.getEntity(game.findPermanent("Forest")!!)!!.has<TappedComponent>() shouldBe true
        }
    }
}
