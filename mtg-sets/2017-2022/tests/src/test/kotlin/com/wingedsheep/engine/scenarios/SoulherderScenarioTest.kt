package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class SoulherderScenarioTest : FunSpec({
    test("exiling an opposing creature puts a counter on Soulherder") {
        val d = GameTestDriver()
        d.registerCards(TestCards.all)
        d.initMirrorMatch(Deck.of("Plains" to 40))
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val p = d.activePlayer!!
        val opp = d.getOpponent(p)
        val herder = d.putCreatureOnBattlefield(p, "Soulherder")
        val bear = d.putCreatureOnBattlefield(opp, "Grizzly Bears")
        d.giveMana(p, Color.WHITE)
        d.castSpell(p, d.putCardInHand(p, "Swords to Plowshares"), listOf(bear)).error shouldBe null
        d.bothPass()
        d.assertStackSize(1)
        d.bothPass()
        d.state.projectedState.getPower(herder) shouldBe 2
    }
})
