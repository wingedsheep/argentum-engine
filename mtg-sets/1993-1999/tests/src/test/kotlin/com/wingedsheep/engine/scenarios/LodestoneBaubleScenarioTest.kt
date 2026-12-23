package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.OrderedResponse
import com.wingedsheep.engine.core.ReorderLibraryDecision
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import io.kotest.matchers.shouldBe

class LodestoneBaubleScenarioTest : ScenarioTestBase() {

    private fun TestGame.activate(index: Int = 0, targets: List<ChosenTarget> = emptyList(), x: Int? = null) =
        execute(ActivateAbility(
            player1Id, findPermanent("Lodestone Bauble")!!,
            cardRegistry.getCard("Lodestone Bauble")!!.script.activatedAbilities[index].id,
            targets, xValue = x
        ))

    init {
        test("zero targets still lets the activating player choose who draws") {
            val game = scenario().withPlayers().withCardOnBattlefield(1, "Lodestone Bauble")
                .withCardOnBattlefield(1, "Island")
                .withCardInLibrary(1, "Forest").withCardInLibrary(2, "Mountain").build()
            game.activate().error shouldBe null
            game.resolveStack().mapNotNull { it.error } shouldBe emptyList()
            game.answerYesNo(true).error shouldBe null
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.resolveStack().mapNotNull { it.error } shouldBe emptyList()
            game.state.pendingDecision?.prompt shouldBe null
            game.isInHand(1, "Forest") shouldBe true
        }

        test("an opponent's basic goes on their library and they draw it next upkeep") {
            val game = scenario().withPlayers().withCardOnBattlefield(1, "Lodestone Bauble")
                .withCardOnBattlefield(1, "Island")
                .withCardInGraveyard(2, "Mountain").withCardInLibrary(2, "Forest").build()
            val land = game.findCardsInGraveyard(2, "Mountain").single()
            game.activate(targets = listOf(ChosenTarget.Card(land, game.player2Id, Zone.GRAVEYARD))).error shouldBe null
            game.resolveStack().mapNotNull { it.error } shouldBe emptyList()
            val order = game.getPendingDecision() as ReorderLibraryDecision
            order.playerId shouldBe game.player1Id
            game.submitDecision(OrderedResponse(order.id, listOf(land))).error shouldBe null
            game.state.getLibrary(game.player2Id).first() shouldBe land
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.resolveStack().mapNotNull { it.error } shouldBe emptyList()
            game.state.pendingDecision?.prompt shouldBe null
            game.isInHand(2, "Mountain") shouldBe true
        }
    }
}
