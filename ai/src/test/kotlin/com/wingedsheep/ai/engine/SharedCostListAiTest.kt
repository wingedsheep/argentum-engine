package com.wingedsheep.ai.engine

import com.wingedsheep.ai.engine.knowledge.IntentCatalog
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.Outcome
import com.wingedsheep.engine.state.components.player.MayCastCreaturesFromGraveyardWithForageComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.blb.cards.OsteomancerAdept
import com.wingedsheep.mtg.sets.definitions.sos.cards.SoaringStoneglider
import com.wingedsheep.mtg.sets.definitions.stx.cards.BayouGroff
import com.wingedsheep.mtg.sets.definitions.thb.cards.UnderworldBreach
import com.wingedsheep.mtg.sets.tokens.PredefinedTokens
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.shouldBe

/**
 * Two costs of one cast can fill the same payment list — escape's exile beside Soaring Stoneglider's
 * "exile two cards", a forage Food beside Bayou Groff's "sacrifice a creature". The AI fills each
 * picker of the offer in turn, adding its picks to the list rather than replacing the last picker's,
 * and never naming one object twice; the cast then goes through.
 */
class SharedCostListAiTest : FunSpec({

    fun driver() = GameTestDriver().apply {
        registerCards(TestCards.all + listOf(UnderworldBreach, SoaringStoneglider, BayouGroff, OsteomancerAdept, PredefinedTokens.Food))
        initMirrorMatch(Deck.of("Plains" to 40), skipMulligans = true, startingPlayer = 0)
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    test("the AI pays both of an escaping Stoneglider's exile costs, five different cards") {
        val d = driver()
        d.putPermanentOnBattlefield(d.player1, "Underworld Breach")
        val cards = List(5) { d.putCardInGraveyard(d.player1, "Plains") }
        val glider = d.putCardInGraveyard(d.player1, "Soaring Stoneglider")
        d.giveMana(d.player1, Color.WHITE, 3)

        val offer = d.legalActions(d.player1)
            .single { (it.action as? CastSpell)?.cardId == glider && it.affordable && it.manaCostString == "{2}{W}" }
        val paid = SelectionCostPayment.withPlainCosts(d.state, offer, offer.action, IntentCatalog.of(d.cardRegistry)) as CastSpell

        paid.additionalCostPayment!!.exiledCards shouldContainExactlyInAnyOrder cards
        val result = d.submit(paid)
        withClue("cast failed: ${result.error}") { result.outcome shouldBe Outcome.Done }
    }

    test("the AI gives a foraged Bayou Groff's sacrifice half a creature and forage its Food") {
        val d = driver()
        val food = d.putPermanentOnBattlefield(d.player1, "Food")
        val bears = d.putCreatureOnBattlefield(d.player1, "Grizzly Bears")
        val groff = d.putCardInGraveyard(d.player1, "Bayou Groff")
        d.addComponent(d.player1, MayCastCreaturesFromGraveyardWithForageComponent())
        d.giveMana(d.player1, Color.GREEN, 2)

        val offer = d.legalActions(d.player1)
            .single { (it.action as? CastSpell)?.cardId == groff && it.affordable && it.manaCostString == "{1}{G}" }
        val paid = SelectionCostPayment.withPlainCosts(d.state, offer, offer.action, IntentCatalog.of(d.cardRegistry)) as CastSpell

        paid.additionalCostPayment!!.sacrificedPermanents shouldContainExactlyInAnyOrder listOf(bears, food)
        val result = d.submit(paid)
        withClue("cast failed: ${result.error}") { result.outcome shouldBe Outcome.Done }
    }
})
