package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.HandLookedAtEvent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class UrzasBaubleScenarioTest : ScenarioTestBase() {
    init {
        test("one random card is shown privately and the delayed draw survives sacrifice") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Urza's Bauble")
                .withCardInLibrary(1, "Forest")
                .withCardInHand(2, "Island")
                .withCardInHand(2, "Mountain")
                .withCardInHand(2, "Plains")
                .build()
            game.execute(ActivateAbility(
                game.player1Id, game.findPermanent("Urza's Bauble")!!,
                cardRegistry.getCard("Urza's Bauble")!!.script.activatedAbilities.single().id,
                targets = listOf(ChosenTarget.Player(game.player2Id))
            )).error shouldBe null
            val shown = game.resolveStack().flatMap { it.events }.filterIsInstance<HandLookedAtEvent>().single()
            shown.viewingPlayerId shouldBe game.player1Id
            shown.targetPlayerId shouldBe game.player2Id
            game.state.getHand(game.player2Id).contains(shown.cardIds.single()) shouldBe true
            game.handSize(2) shouldBe 3
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.resolveStack()
            game.isInHand(1, "Forest") shouldBe true
        }
    }
}
