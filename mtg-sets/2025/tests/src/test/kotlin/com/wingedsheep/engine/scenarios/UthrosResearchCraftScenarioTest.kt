package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class UthrosResearchCraftScenarioTest : ScenarioTestBase() {
    init {
        test("the artifact cast trigger brings the craft online before that spell resolves") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Uthros Research Craft")
                .withCardInHand(1, "Bonesplitter")
                .withCardInLibrary(1, "Island")
                .withLandsOnBattlefield(1, "Forest", 1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val ship = game.findPermanent("Uthros Research Craft")!!
            game.state = game.state.updateEntity(ship) {
                it.with(CountersComponent(mapOf(CounterType.CHARGE to 11)))
            }
            game.state.projectedState.isCreature(ship) shouldBe false
            game.castSpell(1, "Bonesplitter").error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay()
            game.resolveStack()
            game.isInHand(1, "Island") shouldBe true
            game.state.projectedState.hasKeyword(ship, Keyword.FLYING) shouldBe true
            game.state.projectedState.getPower(ship) shouldBe 2
        }
    }
}
