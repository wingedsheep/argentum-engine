package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import io.kotest.matchers.shouldBe

class AltarOfTheWretchedScenarioTest : ScenarioTestBase() {

    init {
        test("the back face adds the material powers and inherits their keywords") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Altar of the Wretched")
                .withLandsOnBattlefield(1, "Swamp", 4)
                .withCardInGraveyard(1, "Serra Angel")
                .withCardInGraveyard(1, "Grizzly Bears")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val source = game.findPermanent("Altar of the Wretched")!!
            val craft = cardRegistry.getCard("Altar of the Wretched")!!.script.activatedAbilities[0]
            val materials = listOf("Serra Angel", "Grizzly Bears").map {
                game.findCardsInGraveyard(1, it).single()
            }
            game.execute(ActivateAbility(
                game.player1Id, source, craft.id,
                costPayment = AdditionalCostPayment(exiledCards = materials)
            )).error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()

            game.state.projectedState.getPower(source) shouldBe 6
            game.state.projectedState.getToughness(source) shouldBe 6
            game.state.projectedState.hasKeyword(source, Keyword.FLYING) shouldBe true
            game.state.projectedState.hasKeyword(source, Keyword.VIGILANCE) shouldBe true
        }
    }
}
