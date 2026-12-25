package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class GoldwardensGambitScenarioTest : ScenarioTestBase() {

    init {
        test("affinity discounts the spell and each hasty Rebel has its own Equipment choice") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Goldwardens' Gambit")
                .withLandsOnBattlefield(1, "Mountain", 7)
                .withCardOnBattlefield(1, "Bonesplitter")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Goldwardens' Gambit").error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()

            val equipment = game.findPermanent("Bonesplitter")!!
            game.selectTargets(listOf(equipment)).error shouldBe null
            repeat(4) { game.selectTargets(emptyList()).error shouldBe null }
            game.resolveStack()
            val rebels = game.findPermanents("Rebel Token")
            rebels.size shouldBe 5
            rebels.all { game.state.projectedState.hasKeyword(it, Keyword.HASTE) } shouldBe true
            rebels.map { game.state.projectedState.getPower(it) }.filterNotNull().sorted() shouldBe listOf(2, 2, 2, 2, 4)
        }
    }
}
