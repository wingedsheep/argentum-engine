package com.wingedsheep.engine.mechanics

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.legalactions.LegalAction
import com.wingedsheep.engine.state.components.player.ManaPoolComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.ddj.cards.GoblinElectromancer
import com.wingedsheep.mtg.sets.definitions.m13.cards.Omniscience
import com.wingedsheep.mtg.sets.definitions.mid.cards.EatenAlive
import com.wingedsheep.mtg.sets.definitions.mid.cards.LierDiscipleOfTheDrowned
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.shouldBe

/**
 * The mana half of an either/or additional cost ("sacrifice a creature or pay {3}{B}", Eaten Alive)
 * is an additional cost: it is part of the total cost the reductions apply to (CR 601.2f), and a
 * cast "without paying its mana cost" waives only the mana cost, so it still owes that mana.
 */
class EitherOrCostTotalTest : FunSpec({

    fun driver() = GameTestDriver().apply {
        registerCards(TestCards.all + listOf(EatenAlive, GoblinElectromancer, Omniscience, LierDiscipleOfTheDrowned))
        initMirrorMatch(deck = Deck.of("Swamp" to 40), skipMulligans = true, startingPlayer = 0)
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    fun GameTestDriver.casts(card: EntityId): List<LegalAction> =
        legalActions(player1).filter { (it.action as? CastSpell)?.cardId == card && it.affordable }

    fun GameTestDriver.prices(card: EntityId) = casts(card).map { it.additionalCostInfo?.costType to it.manaCostString }

    fun GameTestDriver.manaLeft(): Int =
        state.getEntity(player1)?.get<ManaPoolComponent>()?.total ?: 0

    fun GameTestDriver.castOffer(offer: LegalAction, victim: EntityId, payment: AdditionalCostPayment? = null) =
        (offer.action as CastSpell).copy(targets = listOf(ChosenTarget.Permanent(victim)), additionalCostPayment = payment)

    // -- Reductions apply to the mana half -----------------------------------------------------

    test("Goblin Electromancer takes {1} off the mana Eaten Alive pays instead of a sacrifice") {
        val d = driver()
        val victim = d.putCreatureOnBattlefield(d.player2, "Grizzly Bears")
        d.putCreatureOnBattlefield(d.player1, "Goblin Electromancer")
        val spell = d.putCardInHand(d.player1, "Eaten Alive")
        d.giveMana(d.player1, Color.BLACK, 3)
        // The Electromancer itself can be sacrificed; the mana half needs {2}{B}{B}.
        d.prices(spell) shouldBe listOf("SacrificePermanent" to "{B}")

        d.giveMana(d.player1, Color.BLACK, 1)
        d.prices(spell) shouldContainExactlyInAnyOrder listOf(null to "{2}{B}{B}", "SacrificePermanent" to "{B}")
        val pay = d.casts(spell).single { it.additionalCostInfo == null }
        d.submitSuccess(d.castOffer(pay, victim))
        d.manaLeft() shouldBe 0
        d.bothPass()
        d.getExile(d.player2) shouldContain victim
    }

    test("the reduction lands on the mana half of a flashback cast too") {
        val d = driver()
        val victim = d.putCreatureOnBattlefield(d.player2, "Grizzly Bears")
        d.putCreatureOnBattlefield(d.player1, "Goblin Electromancer")
        d.putCreatureOnBattlefield(d.player1, "Lier, Disciple of the Drowned")
        val spell = d.putCardInGraveyard(d.player1, "Eaten Alive")
        d.giveMana(d.player1, Color.BLACK, 4)

        val pay = d.casts(spell).single { it.additionalCostInfo == null }
        pay.manaCostString shouldBe "{2}{B}{B}"
        d.submitSuccess(d.castOffer(pay, victim))
        d.manaLeft() shouldBe 0
    }

    // -- A free cast still owes the mana half --------------------------------------------------

    test("Omniscience offers Eaten Alive free with a sacrifice, or for {3}{B} without one") {
        val d = driver()
        val victim = d.putCreatureOnBattlefield(d.player2, "Grizzly Bears")
        val fodder = d.putCreatureOnBattlefield(d.player1, "Grizzly Bears")
        d.putPermanentOnBattlefield(d.player1, "Omniscience")
        val spell = d.putCardInHand(d.player1, "Eaten Alive")

        // No mana: only the sacrifice half can be cast free.
        val free = d.casts(spell).single()
        free.description shouldBe "Cast Eaten Alive (Free, Sacrifice)"
        free.manaCostString shouldBe "{0}"
        free.additionalCostInfo!!.validSacrificeTargets shouldBe listOf(fodder)
        d.submitExpectFailure(d.castOffer(free, victim))
        d.submitSuccess(d.castOffer(free, victim, AdditionalCostPayment(sacrificedPermanents = listOf(fodder))))
        d.bothPass()
        d.getExile(d.player2) shouldContain victim
        d.getGraveyard(d.player1) shouldContain fodder
    }

    test("a free Eaten Alive without a sacrifice pays {3}{B}") {
        val d = driver()
        val victim = d.putCreatureOnBattlefield(d.player2, "Grizzly Bears")
        d.putPermanentOnBattlefield(d.player1, "Omniscience")
        val spell = d.putCardInHand(d.player1, "Eaten Alive")
        d.giveMana(d.player1, Color.BLACK, 3)
        d.casts(spell).filter { (it.action as CastSpell).useWithoutPayingManaCost } shouldBe emptyList()

        d.giveMana(d.player1, Color.BLACK, 1)
        val free = d.casts(spell).single { (it.action as CastSpell).useWithoutPayingManaCost }
        free.manaCostString shouldBe "{3}{B}"
        d.submitSuccess(d.castOffer(free, victim))
        d.manaLeft() shouldBe 0
        d.bothPass()
        d.getExile(d.player2) shouldContain victim
    }
})
