package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.Outcome
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class DazzlingBeautyScenarioTest : FunSpec({
    test("an otherwise unblocked attacker deals no damage and its defender draws next upkeep") {
        val d = GameTestDriver()
        d.registerCards(TestCards.all)
        d.initMirrorMatch(Deck.of("Mountain" to 40))
        val a = d.player1
        val b = d.player2
        val attacker = d.putCreatureOnBattlefield(a, "Hill Giant")
        d.removeSummoningSickness(attacker)
        d.passPriorityUntil(Step.DECLARE_ATTACKERS)
        d.declareAttackers(a, listOf(attacker), b)
        d.bothPass()
        d.declareBlockers(b, emptyMap())
        d.passPriority(a)
        val spell = d.putCardInHand(b, "Dazzling Beauty")
        d.giveMana(b, Color.WHITE, 3)
        d.castSpell(b, spell, listOf(attacker)).outcome shouldBe Outcome.Done
        d.bothPass()
        d.passPriorityUntil(Step.POSTCOMBAT_MAIN)
        d.getLifeTotal(b) shouldBe 20
        val cards = d.getHandSize(b)
        d.passPriorityUntil(Step.UPKEEP)
        d.bothPass()
        d.getHandSize(b) shouldBe cards + 1
    }

    test("blocking one member of a band blocks the whole band") {
        val d = GameTestDriver()
        d.registerCards(TestCards.all)
        d.initMirrorMatch(Deck.of("Mountain" to 40))
        val a = d.player1
        val b = d.player2
        val band = listOf("Benalish Hero", "Hill Giant").map { d.putCreatureOnBattlefield(a, it) }
        band.forEach { d.removeSummoningSickness(it) }
        d.passPriorityUntil(Step.DECLARE_ATTACKERS)
        d.declareAttackingBand(a, band, b).error shouldBe null
        d.bothPass()
        d.declareBlockers(b, emptyMap())
        d.passPriority(a)
        val spell = d.putCardInHand(b, "Dazzling Beauty")
        d.giveMana(b, Color.WHITE, 3)
        d.castSpell(b, spell, listOf(band.first())).outcome shouldBe Outcome.Done
        d.bothPass()
        d.passPriorityUntil(Step.POSTCOMBAT_MAIN)
        d.getLifeTotal(b) shouldBe 20
    }
})
