package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseOptionDecision
import com.wingedsheep.engine.core.OptionChosenResponse
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.c13.cards.OrderOfSuccession
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class OrderOfSuccessionScenarioTest : FunSpec({
    test("choosing right rotates control around a three player table") {
        val game = GameTestDriver().apply { registerCards(TestCards.all + OrderOfSuccession) }
        val (you, left, right) = game.initMultiplayer(List(3) { Deck.of("Swamp" to 40) }, startingPlayer = 0)
        game.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val mine = game.putCreatureOnBattlefield(you, "Grizzly Bears")
        val theirs = game.putCreatureOnBattlefield(left, "Grizzly Bears")
        val other = game.putCreatureOnBattlefield(right, "Grizzly Bears")
        game.giveMana(you, Color.BLUE, 4)
        game.castSpell(you, game.putCardInHand(you, "Order of Succession")).error shouldBe null
        var guard = 0
        while (game.stackSize > 0 && !game.isPaused && guard++ < 20) game.passPriority(game.state.priorityPlayerId!!)
        val choice = game.state.pendingDecision as ChooseOptionDecision
        game.submitDecision(you, OptionChosenResponse(choice.id, 1)).error shouldBe null
        while ((game.stackSize > 0 || game.isPaused) && guard++ < 40) {
            if (game.isPaused) game.autoResolveDecision() else game.passPriority(game.state.priorityPlayerId!!)
        }
        val board = game.state.projectedState
        board.getController(other) shouldBe you
        board.getController(mine) shouldBe left
        board.getController(theirs) shouldBe right
    }
})
