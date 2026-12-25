package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import io.kotest.matchers.shouldBe

class SynthesisPodScenarioTest : ScenarioTestBase() {

    init {
        test("count the exiled spell’s announced X when finding the card costing one more") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Synthesis Pod")
                .withCardInHand(1, "Endless One")
                .withLandsOnBattlefield(1, "Island", 5)
                .withCardInLibrary(2, "Hill Giant")
                .withCardInLibrary(2, "Forest")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castXSpell(1, "Endless One", xValue = 3).error shouldBe null
            val spell = game.state.stack.single()
            val pod = game.findPermanent("Synthesis Pod")!!
            val ability = cardRegistry.getCard("Synthesis Pod")!!.script.activatedAbilities.single()
            game.execute(ActivateAbility(
                game.player1Id, pod, ability.id,
                targets = listOf(ChosenTarget.Player(game.player2Id)),
                costPayment = AdditionalCostPayment(exiledCards = listOf(spell))
            )).error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            game.isInExile(1, "Endless One") shouldBe true
            game.isInExile(2, "Hill Giant") shouldBe true
            val giant = game.state.getExile(game.player2Id).single()
            game.selectCards(listOf(giant)).error shouldBe null
            game.resolveStack()
            game.state.projectedState.getController(game.findPermanent("Hill Giant")!!) shouldBe game.player1Id
        }
    }
}
