package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.tdc.cards.BoneDevourer
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class BoneDevourerScenarioTest : FunSpec({
    fun game() = GameTestDriver().apply {
        registerCards(TestCards.all + BoneDevourer)
        initMirrorMatch(deck = Deck.of("Forest" to 40))
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    test("counts opposing deaths on entry and uses the counters it had when it died") {
        val d = game()
        val me = d.player1
        val opp = d.player2
        val bears = d.putCreatureOnBattlefield(opp, "Grizzly Bears")
        d.giveMana(me, Color.RED, 2)
        d.giveMana(me, Color.BLACK, 4)
        d.castSpell(me, d.putCardInHand(me, "Lightning Bolt"), listOf(bears)).error shouldBe null
        d.bothPass()
        val dragon = d.putCardInHand(me, BoneDevourer.name)
        d.castSpell(me, dragon).error shouldBe null
        d.bothPass()
        d.state.projectedState.getPower(dragon) shouldBe 3
        d.castSpell(me, d.putCardInHand(me, "Lightning Bolt"), listOf(dragon)).error shouldBe null
        d.bothPass()
        val before = d.getHandSize(me)
        d.bothPass()
        d.getHandSize(me) shouldBe before + 1
        d.getLifeTotal(me) shouldBe 19
    }
})
