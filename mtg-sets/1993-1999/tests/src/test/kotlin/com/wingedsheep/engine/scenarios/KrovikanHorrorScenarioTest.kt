package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.all.cards.KrovikanHorror
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class KrovikanHorrorScenarioTest : FunSpec({
    fun driver() = GameTestDriver().apply {
        registerCards(TestCards.all)
        registerCard(KrovikanHorror)
        initMirrorMatch(Deck.of("Mountain" to 40), startingPlayer = 1)
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    test("the creature above must still be there when the end-step trigger resolves") {
        val d = driver()
        val me = d.player1
        val horror = d.putCardInGraveyard(me, "Krovikan Horror")
        val above = d.putCardInGraveyard(me, "Grizzly Bears")
        d.passPriorityUntil(Step.END)
        d.stackSize shouldBe 1
        d.replaceState(d.state.removeFromZone(
            com.wingedsheep.engine.state.ZoneKey(me, Zone.GRAVEYARD), above
        ))
        d.bothPass()
        d.pendingDecision shouldBe null
        d.getGraveyard(me).contains(horror) shouldBe true
    }

    test("a game holding it asks for graveyard order") {
        KrovikanHorror.readsGraveyardOrder shouldBe true
    }

    test("it returns to hand with a creature directly above it") {
        val d = driver()
        val me = d.player1
        val horror = d.putCardInGraveyard(me, "Krovikan Horror")
        d.putCardInGraveyard(me, "Grizzly Bears")
        d.passPriorityUntil(Step.END)
        d.bothPass()
        d.submitYesNo(me, true).error shouldBe null
        d.getHand(me).contains(horror) shouldBe true
    }
})
