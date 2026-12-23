package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.ReorderLibraryDecision
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.all.cards.Misinformation
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class MisinformationScenarioTest : FunSpec({
    fun driver() = GameTestDriver().apply {
        registerCards(TestCards.all)
        registerCard(Misinformation)
        initMirrorMatch(Deck.of("Mountain" to 40), startingPlayer = 0)
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    test("the caster orders cards on the opponent's library") {
        val d = driver()
        val me = d.player1
        val them = d.player2
        d.putLandOnBattlefield(me, "Swamp")
        val spell = d.putCardInHand(me, "Misinformation")
        val first = d.putCardInGraveyard(them, "Grizzly Bears")
        val second = d.putCardInGraveyard(them, "Lightning Bolt")
        val targets = listOf(first, second).map { ChosenTarget.Card(it, them, Zone.GRAVEYARD) }
        d.submit(CastSpell(me, spell, targets = targets)).error shouldBe null
        d.bothPass()
        (d.pendingDecision as ReorderLibraryDecision).playerId shouldBe me
        d.submitOrderedResponse(me, listOf(second, first)).error shouldBe null
        d.state.getLibrary(them).take(2) shouldBe listOf(second, first)
    }
})
