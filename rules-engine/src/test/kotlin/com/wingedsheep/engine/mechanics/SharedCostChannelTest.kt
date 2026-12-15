package com.wingedsheep.engine.mechanics

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.legalactions.LegalAction
import com.wingedsheep.engine.state.components.player.ManaPoolComponent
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
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldContainAll
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.shouldBe

/**
 * Two costs of one cast that fill the same payment list, each paid in full (CR 601.2h): escape's
 * "exile three other cards" beside Soaring Stoneglider's "exile two cards from your graveyard or pay
 * {1}{W}", and Osteomancer Adept's forage beside Bayou Groff's "sacrifice a creature or pay {3}". The
 * list holds both costs' objects; the either/or half is taken only when it holds the half's objects
 * on top of the other cost's, and each cost pays with its own.
 */
class SharedCostChannelTest : FunSpec({

    fun driver() = GameTestDriver().apply {
        registerCards(TestCards.all + listOf(UnderworldBreach, SoaringStoneglider, BayouGroff, OsteomancerAdept, PredefinedTokens.Food))
        initMirrorMatch(deck = Deck.of("Plains" to 40), skipMulligans = true, startingPlayer = 0)
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    fun GameTestDriver.casts(card: EntityId): List<LegalAction> =
        legalActions(player1).filter { (it.action as? CastSpell)?.cardId == card && it.affordable }

    fun GameTestDriver.manaLeft() = state.getEntity(player1)?.get<ManaPoolComponent>()?.total ?: 0

    fun GameTestDriver.offer(card: EntityId, mana: String) =
        casts(card).first { it.manaCostString == mana }.action as CastSpell

    // -- Escape beside an exile-or-pay cost ----------------------------------------------------------

    fun GameTestDriver.escapingGlider(graveyard: Int): Pair<EntityId, List<EntityId>> {
        putPermanentOnBattlefield(player1, "Underworld Breach")
        val cards = List(graveyard) { putCardInGraveyard(player1, "Plains") }
        return putCardInGraveyard(player1, "Soaring Stoneglider") to cards
    }

    test("escaping Stoneglider for its mana half exiles only escape's three cards and pays {1}{W} more") {
        val d = driver()
        val (glider, cards) = d.escapingGlider(5)
        d.giveMana(d.player1, Color.WHITE, 5)
        d.casts(glider).map { it.manaCostString } shouldContainExactlyInAnyOrder listOf("{3}{W}{W}", "{2}{W}")

        d.submitSuccess(d.offer(glider, "{3}{W}{W}").copy(additionalCostPayment = AdditionalCostPayment(exiledCards = cards.take(3))))
        d.getExile(d.player1) shouldContainExactlyInAnyOrder cards.take(3)
        d.getGraveyard(d.player1) shouldContainAll cards.drop(3)
        d.manaLeft() shouldBe 0
        d.state.stack shouldContain glider
    }

    test("escaping Stoneglider for its exile half exiles both costs' cards and pays its mana cost only") {
        val d = driver()
        val (glider, cards) = d.escapingGlider(5)
        d.giveMana(d.player1, Color.WHITE, 5)
        val offer = d.casts(glider).single { it.manaCostString == "{2}{W}" }
        offer.additionalCostInfo!!.alsoRequired.map { it.exileMinCount } shouldBe listOf(3)

        d.submitSuccess((offer.action as CastSpell).copy(additionalCostPayment = AdditionalCostPayment(exiledCards = cards)))
        d.getExile(d.player1) shouldContainExactlyInAnyOrder cards
        d.manaLeft() shouldBe 2
    }

    test("a count that pays neither way, or one card named for both costs, is refused") {
        val d = driver()
        val (glider, cards) = d.escapingGlider(5)
        d.giveMana(d.player1, Color.WHITE, 5)
        val cast = d.offer(glider, "{2}{W}")
        d.submitExpectFailure(cast.copy(additionalCostPayment = AdditionalCostPayment(exiledCards = cards.take(4))))
        d.submitExpectFailure(cast.copy(additionalCostPayment = AdditionalCostPayment(exiledCards = cards.take(4) + cards[0])))
        d.getGraveyard(d.player1) shouldContainAll cards
    }

    // -- Forage beside a sacrifice-or-pay cost ------------------------------------------------------

    fun GameTestDriver.foragingGroff(): Triple<EntityId, EntityId, EntityId> {
        val food = putPermanentOnBattlefield(player1, "Food")
        val bears = putCreatureOnBattlefield(player1, "Grizzly Bears")
        val groff = putCardInGraveyard(player1, "Bayou Groff")
        addComponent(player1, MayCastCreaturesFromGraveyardWithForageComponent())
        return Triple(groff, food, bears)
    }

    test("Bayou Groff foraged with a Food for its mana half sacrifices only the Food") {
        val d = driver()
        val (groff, food, bears) = d.foragingGroff()
        d.giveMana(d.player1, Color.GREEN, 5)

        d.submitSuccess(d.offer(groff, "{4}{G}").copy(additionalCostPayment = AdditionalCostPayment(sacrificedPermanents = listOf(food))))
        d.getGraveyard(d.player1) shouldContain food
        d.state.getBattlefield() shouldContain bears
        d.manaLeft() shouldBe 0
    }

    test("Bayou Groff foraged with a Food for its sacrifice half gives each cost its own permanent, in any order") {
        val d = driver()
        val (groff, food, bears) = d.foragingGroff()
        d.giveMana(d.player1, Color.GREEN, 5)

        d.submitSuccess(d.offer(groff, "{1}{G}").copy(additionalCostPayment = AdditionalCostPayment(sacrificedPermanents = listOf(food, bears))))
        d.getGraveyard(d.player1) shouldContainAll listOf(food, bears)
        d.manaLeft() shouldBe 3
    }

    test("Bayou Groff foraged by exiling three cards still takes the creature for its sacrifice half") {
        val d = driver()
        val (groff, food, bears) = d.foragingGroff()
        val cards = List(3) { d.putCardInGraveyard(d.player1, "Plains") }
        d.giveMana(d.player1, Color.GREEN, 2)

        d.submitSuccess(d.offer(groff, "{1}{G}").copy(
            additionalCostPayment = AdditionalCostPayment(sacrificedPermanents = listOf(bears), exiledCards = cards),
        ))
        d.getExile(d.player1) shouldContainExactlyInAnyOrder cards
        d.getGraveyard(d.player1) shouldContain bears
        d.state.getBattlefield() shouldContain food
    }

    test("a forage cast submitted with no payment choice still forages") {
        val d = driver()
        val food = d.putPermanentOnBattlefield(d.player1, "Food")
        val bears = d.putCardInGraveyard(d.player1, "Grizzly Bears")
        d.addComponent(d.player1, MayCastCreaturesFromGraveyardWithForageComponent())
        d.giveMana(d.player1, Color.GREEN, 2)

        d.submitSuccess(d.offer(bears, "{1}{G}").copy(additionalCostPayment = null))
        d.getGraveyard(d.player1) shouldContain food
        d.state.stack shouldContain bears
    }

    test("forage can't be paid with a creature that isn't a Food") {
        val d = driver()
        val (groff, food, bears) = d.foragingGroff()
        d.giveMana(d.player1, Color.GREEN, 5)

        d.submitExpectFailure(d.offer(groff, "{4}{G}").copy(additionalCostPayment = AdditionalCostPayment(sacrificedPermanents = listOf(bears))))
        d.state.getBattlefield() shouldContainAll listOf(food, bears)
        d.getGraveyard(d.player1) shouldNotContain bears
    }
})
