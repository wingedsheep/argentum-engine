package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.nph.cards.GethsVerdict
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * Geth's Verdict — the targeted player sacrifices a creature of their choice and loses 1 life,
 * whether or not anything was sacrificed.
 */
class GethsVerdictScenarioTest : FunSpec({

    fun driver() = GameTestDriver().apply {
        registerCards(TestCards.all + GethsVerdict)
        initMirrorMatch(deck = Deck.of("Swamp" to 40))
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    fun GameTestDriver.castVerdict(caster: EntityId, target: EntityId) {
        val verdict = putCardInHand(caster, "Geth's Verdict")
        giveMana(caster, Color.BLACK, 2)
        castSpell(caster, verdict, listOf(target)).error shouldBe null
        bothPass()
    }

    test("the targeted player chooses which creature to sacrifice, then loses 1 life") {
        val d = driver()
        val me = d.activePlayer!!
        val opp = d.getOpponent(me)
        val kept = d.putCreatureOnBattlefield(opp, "Grizzly Bears")
        val sacrificed = d.putCreatureOnBattlefield(opp, "Grizzly Bears")
        val mine = d.putCreatureOnBattlefield(me, "Grizzly Bears")

        d.castVerdict(me, opp)
        d.submitCardSelection(opp, listOf(sacrificed)).error shouldBe null

        d.getCreatures(opp) shouldBe listOf(kept)
        d.getCreatures(me) shouldBe listOf(mine)
        d.getLifeTotal(opp) shouldBe 19
        d.getLifeTotal(me) shouldBe 20
    }

    test("a player with no creatures still loses 1 life") {
        val d = driver()
        val me = d.activePlayer!!
        val opp = d.getOpponent(me)

        d.castVerdict(me, opp)

        d.getLifeTotal(opp) shouldBe 19
        d.getLifeTotal(me) shouldBe 20
    }

    test("it can target its caster") {
        val d = driver()
        val me = d.activePlayer!!
        val opp = d.getOpponent(me)
        d.putCreatureOnBattlefield(me, "Grizzly Bears")
        d.putCreatureOnBattlefield(opp, "Grizzly Bears")

        d.castVerdict(me, me)

        d.getCreatures(me).size shouldBe 0
        d.getCreatures(opp).size shouldBe 1
        d.getLifeTotal(me) shouldBe 19
        d.getLifeTotal(opp) shouldBe 20
    }
})
