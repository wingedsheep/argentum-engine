package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class GrinningTotemScenarioTest : ScenarioTestBase() {
    init {
        test("a card still exiled at the next upkeep goes to the searched opponent's graveyard") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Grinning Totem")
                .withLandsOnBattlefield(1, "Island", 2)
                .withCardInLibrary(1, "Forest")
                .withCardInLibrary(2, "Ornithopter")
                .withCardInLibrary(2, "Mountain")
                .build()
            val card = game.findCardsInLibrary(2, "Ornithopter").single()
            game.execute(ActivateAbility(
                game.player1Id,
                game.findPermanent("Grinning Totem")!!,
                cardRegistry.getCard("Grinning Totem")!!.script.activatedAbilities.single().id,
                targets = listOf(ChosenTarget.Player(game.player2Id))
            )).error shouldBe null
            game.resolveStack()
            game.getPendingDecision()!!.playerId shouldBe game.player1Id
            game.selectCards(listOf(card)).error shouldBe null
            game.resolveStack()
            game.isInExile(2, "Ornithopter") shouldBe true
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.state.mayPlayPermissions.isNotEmpty() shouldBe true
            game.passUntilPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.state.mayPlayPermissions.isEmpty() shouldBe true
            game.resolveStack()
            game.isInGraveyard(2, "Ornithopter") shouldBe true
        }
    }
}
