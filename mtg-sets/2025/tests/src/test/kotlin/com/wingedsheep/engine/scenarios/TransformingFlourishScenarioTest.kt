package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.tdc.cards.TransformingFlourish
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class TransformingFlourishScenarioTest : FunSpec({
    fun game() = GameTestDriver().apply {
        registerCards(TestCards.all + TransformingFlourish)
        initMirrorMatch(deck = Deck.of("Forest" to 40))
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    test("declining demonstrate still offers the destroyed creature’s controller the first nonland") {
        val d = game()
        val me = d.player1
        val opp = d.player2
        val victim = d.putCreatureOnBattlefield(opp, "Grizzly Bears")
        val hit = d.putCardOnTopOfLibrary(opp, "Centaur Courser")
        val land = d.putCardOnTopOfLibrary(opp, "Forest")
        d.giveMana(me, Color.RED, 3)
        d.castSpell(me, d.putCardInHand(me, TransformingFlourish.name), listOf(victim)).error shouldBe null
        d.bothPass()
        d.submitYesNo(me, false).error shouldBe null
        d.bothPass()
        d.getGraveyard(opp) shouldBe listOf(victim)
        val decision = d.pendingDecision as SelectCardsDecision
        decision.playerId shouldBe opp
        decision.options shouldBe listOf(hit)
        d.submitCardSelection(opp, listOf(hit)).error shouldBe null
        d.bothPass()
        d.getCreatures(opp) shouldBe listOf(hit)
        d.getExile(opp) shouldBe listOf(land)
    }
})
