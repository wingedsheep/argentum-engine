package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import io.kotest.matchers.shouldBe

class LazotepQuarryScenarioTest : ScenarioTestBase() {

    init {
        test("the Desert activation produces a black Zombie with fixed stats") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Lazotep Quarry")
                .withLandsOnBattlefield(1, "Forest", 4)
                .withCardInGraveyard(1, "Grizzly Bears")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val victim = game.findCardsInGraveyard(1, "Grizzly Bears").single()
            val land = game.findPermanent("Lazotep Quarry")!!
            val copy = cardRegistry.getCard("Lazotep Quarry")!!.script.activatedAbilities.last()
            game.execute(ActivateAbility(
                game.player1Id, land, copy.id,
                xValue = 2,
                targets = listOf(ChosenTarget.Card(victim, game.player1Id, Zone.GRAVEYARD)),
                costPayment = AdditionalCostPayment(sacrificedPermanents = listOf(land)),
            )).error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            game.isInExile(1, "Grizzly Bears") shouldBe true
            val permanent = game.findPermanent("Grizzly Bears")!!
            game.state.projectedState.getPower(permanent) shouldBe 4
            game.state.projectedState.getToughness(permanent) shouldBe 4
            game.state.projectedState.hasSubtype(permanent, "Zombie") shouldBe true
        }
    }
}
