package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.mh2.cards.PrismaticEnding
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.shouldBe

class PrismaticEndingScenarioTest : FunSpec({

    fun driver(): GameTestDriver = GameTestDriver().apply {
        registerCards(TestCards.all + PrismaticEnding)
        initMirrorMatch(deck = Deck.of("Plains" to 60), startingLife = 20)
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    fun resolve(d: GameTestDriver) {
        var safety = 0
        while (safety++ < 20 && d.state.pendingDecision == null && d.state.stack.isNotEmpty()) d.bothPass()
    }

    test("two colors spent exiles a mana value 2 permanent") {
        val d = driver()
        val me = d.activePlayer!!
        val opp = d.getOpponent(me)
        val bears = d.putCreatureOnBattlefield(opp, "Grizzly Bears")

        val ending = d.putCardInHand(me, "Prismatic Ending")
        d.giveMana(me, Color.WHITE, 1)
        d.giveMana(me, Color.BLUE, 1)
        d.castXSpell(me, ending, xValue = 1, targets = listOf(bears)).error shouldBe null
        resolve(d)

        d.state.getZone(opp, Zone.EXILE) shouldContain bears
    }

    test("one color spent leaves a mana value 2 permanent alone, though it was a legal target") {
        val d = driver()
        val me = d.activePlayer!!
        val opp = d.getOpponent(me)
        val bears = d.putCreatureOnBattlefield(opp, "Grizzly Bears")

        val ending = d.putCardInHand(me, "Prismatic Ending")
        d.giveMana(me, Color.WHITE, 2)
        d.castXSpell(me, ending, xValue = 1, targets = listOf(bears)).error shouldBe null
        resolve(d)

        d.state.getBattlefield() shouldContain bears
        d.state.getZone(opp, Zone.EXILE) shouldNotContain bears
    }
})
