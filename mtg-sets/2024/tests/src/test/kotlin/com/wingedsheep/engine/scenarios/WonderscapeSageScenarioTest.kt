package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import io.kotest.matchers.shouldBe

class WonderscapeSageScenarioTest : ScenarioTestBase() {

    init {
        test("returning a Gate draws without discarding") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Wonderscape Sage")
                .withCardOnBattlefield(1, "Planar Nexus")
                .apply { repeat(10) { withCardInLibrary(1, "Forest") } }
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val gate = game.findPermanent("Planar Nexus")!!
            val source = game.findPermanent("Wonderscape Sage")!!
            val ability = cardRegistry.getCard("Wonderscape Sage")!!.script.activatedAbilities.first()
            game.execute(ActivateAbility(game.player1Id, source, ability.id, costPayment = AdditionalCostPayment(bouncedPermanents = listOf(gate)))).error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()

            game.isInHand(1, "Planar Nexus") shouldBe true
            game.handSize(1) shouldBe 2
            game.hasPendingDecision() shouldBe false
        }
    }
}
