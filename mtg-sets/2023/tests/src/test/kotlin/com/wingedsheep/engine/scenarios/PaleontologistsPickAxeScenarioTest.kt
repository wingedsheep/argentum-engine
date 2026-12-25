package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import io.kotest.matchers.shouldBe

class PaleontologistsPickAxeScenarioTest : ScenarioTestBase() {

    init {
        test("the attached creature copies the exiled creature before priority") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Paleontologist's Pick-Axe")
                .withLandsOnBattlefield(1, "Forest", 5)
                .withCardInGraveyard(1, "Serra Angel")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val source = game.findPermanent("Paleontologist's Pick-Axe")!!
            val craft = cardRegistry.getCard("Paleontologist's Pick-Axe")!!.script.activatedAbilities[1]
            val materials = listOf("Serra Angel").map {
                game.findCardsInGraveyard(1, it).single()
            }
            game.execute(ActivateAbility(
                game.player1Id, source, craft.id,
                costPayment = AdditionalCostPayment(exiledCards = materials)
            )).error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()

            val bears = game.findPermanent("Grizzly Bears")!!
            if (game.getPendingDecision() is ChooseTargetsDecision) game.selectTargets(listOf(bears)).error shouldBe null
            game.resolveStack()
            if (game.getPendingDecision() is SelectCardsDecision) {
                game.selectCards(materials).error shouldBe null
                game.resolveStack()
            }
            game.state.projectedState.getPower(bears) shouldBe 4
            game.state.projectedState.hasKeyword(bears, Keyword.FLYING) shouldBe true
        }
    }
}
