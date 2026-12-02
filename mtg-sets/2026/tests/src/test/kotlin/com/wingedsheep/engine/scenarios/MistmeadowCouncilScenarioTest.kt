package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.Outcome
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.engine.view.ClientStateTransformer
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * Mistmeadow Council (ECL #183) — {4}{G} Kithkin Advisor
 * "This spell costs {1} less to cast if you control a Kithkin."
 */
class MistmeadowCouncilScenarioTest : FunSpec({

    fun driver() = GameTestDriver().apply {
        registerCards(TestCards.all)
        initMirrorMatch(deck = Deck.of("Forest" to 40), startingLife = 20)
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    for (kithkin in listOf("Goldmeadow Nomad", "Mistmeadow Council", "Figure of Fable", "Changeling Wayfinder")) {
        test("costs {3}{G} while you control $kithkin") {
            val d = driver()
            val p = d.activePlayer!!
            d.putCreatureOnBattlefield(p, kithkin)
            repeat(4) { d.putPermanentOnBattlefield(p, "Forest") }
            val council = d.putCardInHand(p, "Mistmeadow Council")
            val action = d.legalActions(p).single { (it.action as? CastSpell)?.cardId == council }
            action.manaCostString shouldBe "{3}{G}"
            action.affordable shouldBe true
            d.submit(action.action).outcome shouldBe Outcome.Done
        }
    }

    test("costs {4}{G} when only the opponent controls a Kithkin") {
        val d = driver()
        val p = d.activePlayer!!
        d.putCreatureOnBattlefield(d.getOpponent(p), "Goldmeadow Nomad")
        repeat(5) { d.putPermanentOnBattlefield(p, "Forest") }
        val council = d.putCardInHand(p, "Mistmeadow Council")
        d.legalActions(p).single { (it.action as? CastSpell)?.cardId == council }.manaCostString shouldBe "{4}{G}"
    }

    // Issue #4957: no cast is offered with too few lands, and the hand badge showed {4}{G}.
    test("the hand shows the discount before it can be paid, and only with a Kithkin") {
        val d = driver()
        val p = d.activePlayer!!
        val opp = d.getOpponent(p)
        repeat(3) { d.putPermanentOnBattlefield(p, "Forest") }
        val council = d.putCardInHand(p, "Mistmeadow Council")
        fun view(viewer: EntityId) =
            ClientStateTransformer(d.cardRegistry, predicateEvaluator = PredicateEvaluator(cardRegistry = null))
                .transform(d.state, viewer).cards[council]

        view(p)!!.castCost shouldBe null
        d.putCreatureOnBattlefield(p, "Goldmeadow Nomad")
        d.legalActions(p).none { (it.action as? CastSpell)?.cardId == council } shouldBe true
        view(p)!!.castCost shouldBe "{3}{G}"
        view(p)!!.manaCost shouldBe "{4}{G}"
        view(opp) shouldBe null
    }
})
