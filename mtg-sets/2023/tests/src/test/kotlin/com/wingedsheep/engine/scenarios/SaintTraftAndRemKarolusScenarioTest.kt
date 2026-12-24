package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class SaintTraftAndRemKarolusScenarioTest : ScenarioTestBase() {

    init {
        test("the first tap creates a Human and the next tap makes a flying Spirit") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Saint Traft and Rem Karolus")
                .withCardInHand(1, "Ornamental Courage")
                .withCardInHand(1, "Dispatch")
                .withLandsOnBattlefield(1, "Forest", 1)
                .withLandsOnBattlefield(1, "Plains", 1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Saint Traft and Rem Karolus" to 2)).error shouldBe null

            game.resolveStack()
            game.findPermanents("Human Token").size shouldBe 1
            val source = game.findPermanent("Saint Traft and Rem Karolus")!!
            game.castSpell(1, "Ornamental Courage", source).error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            game.castSpell(1, "Dispatch", source).error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            val spirit = game.findPermanents("Spirit Token").single()
            game.state.projectedState.hasKeyword(spirit, Keyword.FLYING) shouldBe true
        }
    }
}
