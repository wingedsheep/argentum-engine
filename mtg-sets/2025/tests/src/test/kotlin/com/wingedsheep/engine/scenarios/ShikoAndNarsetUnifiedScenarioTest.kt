package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.tdc.cards.ShikoAndNarsetUnified
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class ShikoAndNarsetUnifiedScenarioTest : FunSpec({
    fun game() = GameTestDriver().apply {
        registerCards(TestCards.all + ShikoAndNarsetUnified)
        initMirrorMatch(deck = Deck.of("Forest" to 40))
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    test("a second spell targeting a player is copied and can be redirected") {
        val d = game()
        val me = d.player1
        val opp = d.player2
        d.putCreatureOnBattlefield(me, ShikoAndNarsetUnified.name)
        d.giveMana(me, Color.GREEN, 2)
        d.castSpell(me, d.putCardInHand(me, "Grizzly Bears")).error shouldBe null
        d.bothPass()

        d.giveMana(me, Color.RED, 1)
        d.castSpell(me, d.putCardInHand(me, "Lightning Bolt"), listOf(opp)).error shouldBe null
        val before = d.getHandSize(me)
        d.bothPass()
        d.submitTargetSelection(me, listOf(me)).error shouldBe null
        d.bothPass()
        d.bothPass()
        d.getLifeTotal(me) shouldBe 17
        d.getLifeTotal(opp) shouldBe 17
        d.getHandSize(me) shouldBe before
    }

    test("a spell targeting a card in a graveyard draws instead") {
        val d = game()
        val me = d.player1
        d.putCreatureOnBattlefield(me, ShikoAndNarsetUnified.name)
        d.giveMana(me, Color.GREEN, 2)
        d.castSpell(me, d.putCardInHand(me, "Grizzly Bears")).error shouldBe null
        d.bothPass()

        val card = d.putCardInGraveyard(me, "Grizzly Bears")
        d.giveMana(me, Color.BLACK, 1)
        d.castSpellWithTargets(me, d.putCardInHand(me, "Raise Dead"),
            listOf(ChosenTarget.Card(card, me, Zone.GRAVEYARD))).error shouldBe null
        val before = d.getHandSize(me)
        d.bothPass()
        d.getHandSize(me) shouldBe before + 1
        d.stackSize shouldBe 1
        d.pendingDecision shouldBe null
    }
})
