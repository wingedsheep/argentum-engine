package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseOptionDecision
import com.wingedsheep.engine.core.OptionChosenResponse
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.c13.cards.MysticBarrier
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

class MysticBarrierScenarioTest : FunSpec({
    test("choosing right permits attacks against only the previous seat") {
        val game = GameTestDriver().apply { registerCards(TestCards.all + MysticBarrier) }
        val (you, left, right) = game.initMultiplayer(List(3) { Deck.of("Swamp" to 40) }, startingPlayer = 0)
        game.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val bear = game.putCreatureOnBattlefield(you, "Grizzly Bears")
        game.removeSummoningSickness(bear)
        game.giveMana(you, Color.WHITE, 5)
        game.castSpell(you, game.putCardInHand(you, "Mystic Barrier")).error shouldBe null
        var guard = 0
        while (game.stackSize > 0 && !game.isPaused && guard++ < 20) game.passPriority(game.state.priorityPlayerId!!)
        val choice = game.state.pendingDecision as ChooseOptionDecision
        game.submitDecision(you, OptionChosenResponse(choice.id, 1)).error shouldBe null
        while ((game.stackSize > 0 || game.isPaused) && guard++ < 40) {
            if (game.isPaused) game.autoResolveDecision() else game.passPriority(game.state.priorityPlayerId!!)
        }
        game.passPriorityUntil(Step.DECLARE_ATTACKERS)
        game.declareAttackers(you, listOf(bear), left).error shouldNotBe null
        game.declareAttackers(you, listOf(bear), right).error shouldBe null
    }
})
