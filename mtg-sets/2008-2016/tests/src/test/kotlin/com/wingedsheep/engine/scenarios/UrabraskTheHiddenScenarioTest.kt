package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.nph.cards.UrabraskTheHidden
import com.wingedsheep.mtg.sets.definitions.tmp.cards.LivingDeath
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * Urabrask the Hidden (NPH) — {3}{R}{R} Legendary Creature — Phyrexian Praetor 4/4
 *
 * "Creatures you control have haste.
 *  Creatures your opponents control enter tapped."
 */
class UrabraskTheHiddenScenarioTest : FunSpec({

    fun driver(startingPlayer: Int = 0): GameTestDriver {
        val d = GameTestDriver()
        d.registerCards(TestCards.all)
        d.registerCard(UrabraskTheHidden)
        d.registerCard(LivingDeath)
        d.initMirrorMatch(deck = Deck.of("Mountain" to 30), startingPlayer = startingPlayer, skipMulligans = true)
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        return d
    }

    test("creatures you control have haste, including Urabrask; an opponent's don't") {
        val d = driver()
        val me = d.activePlayer!!
        val opp = d.getOpponent(me)
        val urabrask = d.putPermanentOnBattlefield(me, "Urabrask the Hidden")
        val bears = d.putPermanentOnBattlefield(me, "Grizzly Bears")
        val theirs = d.putPermanentOnBattlefield(opp, "Grizzly Bears")

        val projected = d.state.projectedState
        projected.hasKeyword(urabrask, Keyword.HASTE) shouldBe true
        projected.hasKeyword(bears, Keyword.HASTE) shouldBe true
        projected.hasKeyword(theirs, Keyword.HASTE) shouldBe false
    }

    test("a creature an opponent casts enters tapped; your own enters untapped") {
        val d = driver(startingPlayer = 1)
        val caster = d.activePlayer!!
        val urabraskController = d.getOpponent(caster)
        d.putPermanentOnBattlefield(urabraskController, "Urabrask the Hidden")

        d.giveMana(caster, Color.GREEN, 2)
        d.castSpell(caster, d.putCardInHand(caster, "Grizzly Bears")).error shouldBe null
        d.bothPass()

        d.isTapped(d.findPermanent(caster, "Grizzly Bears")!!) shouldBe true
    }

    test("a creature an opponent controls entering at the same time as Urabrask isn't tapped") {
        val d = driver()
        val me = d.activePlayer!!
        val opp = d.getOpponent(me)
        d.putCardInGraveyard(me, "Urabrask the Hidden")
        d.putCardInGraveyard(opp, "Grizzly Bears")

        d.giveMana(me, Color.BLACK, 5)
        d.castSpell(me, d.putCardInHand(me, "Living Death")).error shouldBe null
        d.bothPass()

        d.isTapped(d.findPermanent(opp, "Grizzly Bears")!!) shouldBe false
        d.isTapped(d.findPermanent(me, "Urabrask the Hidden")!!) shouldBe false
    }
})
