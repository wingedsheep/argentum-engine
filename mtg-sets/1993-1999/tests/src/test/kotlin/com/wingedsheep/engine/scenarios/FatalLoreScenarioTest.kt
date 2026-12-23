package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.ChooseNumberDecision
import com.wingedsheep.engine.core.ChooseOptionDecision
import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.core.NumberChosenResponse
import com.wingedsheep.engine.core.OptionChosenResponse
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.all.cards.FatalLore
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class FatalLoreScenarioTest : FunSpec({
    fun driver() = GameTestDriver().apply {
        registerCards(TestCards.all)
        registerCard(FatalLore)
        initMirrorMatch(Deck.of("Mountain" to 40), startingPlayer = 0)
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    test("the opponent selects destruction before the caster chooses creatures") {
        val d = driver()
        val me = d.player1
        val them = d.player2
        val spell = d.putCardInHand(me, "Fatal Lore")
        repeat(4) { d.putLandOnBattlefield(me, "Swamp") }
        d.putCreatureOnBattlefield(me, "Grizzly Bears")
        val bears = d.putCreatureOnBattlefield(them, "Grizzly Bears")
        val handSize = d.getHandSize(them)
        d.submit(CastSpell(me, spell)).error shouldBe null
        val mode = d.pendingDecision as ChooseOptionDecision
        mode.playerId shouldBe them
        d.submitDecision(them, OptionChosenResponse(mode.id, 1)).error shouldBe null
        val selection = d.pendingDecision as ChooseTargetsDecision
        selection.playerId shouldBe me
        selection.legalTargets[0] shouldBe listOf(bears)
        d.submitTargetSelection(me, listOf(bears)).error shouldBe null
        d.bothPass()
        d.getGraveyard(them).contains(bears) shouldBe true
        val draw = d.pendingDecision as ChooseNumberDecision
        draw.playerId shouldBe them
        d.submitDecision(them, NumberChosenResponse(draw.id, 2)).error shouldBe null
        d.getHandSize(them) shouldBe handSize + 2
    }
})
