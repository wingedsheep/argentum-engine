package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.*
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.afc.cards.Nihiloor
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class NihiloorScenarioTest : FunSpec({
    test("the reflexive trigger is limited to a creature no larger than the one tapped") {
        val game = GameTestDriver()
        game.registerCards(TestCards.all + listOf(Nihiloor))
        game.initMirrorMatch(Deck.of("Island" to 40))
        game.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val player = game.activePlayer!!
        val opponent = game.getOpponent(player)
        val ally = game.putCreatureOnBattlefield(player, "Savannah Lions")
        val small = game.putCreatureOnBattlefield(opponent, "Savannah Lions")
        val big = game.putCreatureOnBattlefield(opponent, "Centaur Courser")
        val source = game.putCardInHand(player, Nihiloor.name)
        game.giveMana(player, Color.WHITE, 3)
        game.giveMana(player, Color.BLUE)
        game.giveMana(player, Color.BLACK)
        game.castSpell(player, source).error shouldBe null
        game.bothPass()
        game.bothPass()
        game.submitCardSelection(player, listOf(ally)).error shouldBe null
        game.isTapped(ally) shouldBe true
        val targets = game.state.pendingDecision as ChooseTargetsDecision
        targets.legalTargets.getValue(0) shouldBe listOf(small)
        game.submitTargetSelection(player, listOf(small)).error shouldBe null
        game.bothPass()
        game.state.projectedState.getController(small) shouldBe player
        game.state.projectedState.getController(big) shouldBe opponent
    }
})
