package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.all.cards.OmenOfFire
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class OmenOfFireScenarioTest : FunSpec({
    fun driver() = GameTestDriver().apply {
        registerCards(TestCards.all)
        registerCard(OmenOfFire)
        initMirrorMatch(Deck.of("Mountain" to 40), startingPlayer = 0)
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    test("return Islands first, then each player counts only their own white permanents") {
        val d = driver()
        val me = d.player1
        val them = d.player2
        val spell = d.putCardInHand(me, "Omen of Fire")
        val island = d.putLandOnBattlefield(them, "Island")
        val plains = d.putLandOnBattlefield(me, "Plains")
        val lion = d.putCreatureOnBattlefield(them, "Savannah Lions")
        d.giveMana(me, Color.RED, 5)
        d.submit(CastSpell(me, spell)).error shouldBe null
        d.bothPass()
        while (d.pendingDecision != null) d.autoResolveDecision()
        d.getHand(them).contains(island) shouldBe true
        d.getGraveyard(them).contains(lion) shouldBe true
        d.getPermanents(me).contains(plains) shouldBe true
    }
})
