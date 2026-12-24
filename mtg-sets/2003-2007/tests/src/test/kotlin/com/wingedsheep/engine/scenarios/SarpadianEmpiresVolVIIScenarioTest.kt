package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.ChooseOptionDecision
import com.wingedsheep.engine.core.OptionChosenResponse
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.TokenComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.tsp.cards.AncientGrudge
import com.wingedsheep.mtg.sets.definitions.tsp.cards.SarpadianEmpiresVolVII
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Sarpadian Empires, Vol. VII (TSP) — {3} Artifact — Book.
 *
 * As this artifact enters, choose white Citizen, blue Camarid, black Thrull, red Goblin, or green
 * Saproling.
 * {3}, {T}: Create a 1/1 creature token of the chosen color and type.
 */
class SarpadianEmpiresVolVIIScenarioTest : FunSpec({

    val options = listOf(
        "white Citizen" to Color.WHITE,
        "blue Camarid" to Color.BLUE,
        "black Thrull" to Color.BLACK,
        "red Goblin" to Color.RED,
        "green Saproling" to Color.GREEN,
    )

    fun setup() = GameTestDriver().apply {
        registerCards(TestCards.all + listOf(SarpadianEmpiresVolVII, AncientGrudge))
        initMirrorMatch(Deck.of("Plains" to 40), skipMulligans = true, startingPlayer = 0)
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    /** Cast the Book, answer its as-enters choice with [label], and return the permanent. */
    fun GameTestDriver.castChoosing(label: String): EntityId {
        val book = putCardInHand(player1, SarpadianEmpiresVolVII.name)
        giveColorlessMana(player1, 3)
        castSpell(player1, book).error shouldBe null
        bothPass()
        val decision = pendingDecision.shouldBeInstanceOf<ChooseOptionDecision>()
        decision.playerId shouldBe player1
        decision.options shouldBe options.map { it.first }
        submitDecision(player1, OptionChosenResponse(decision.id, decision.options.indexOf(label))).error shouldBe null
        return book
    }

    fun GameTestDriver.bookActivations(book: EntityId): List<ActivateAbility> =
        legalActions(player1).map { it.action }.filterIsInstance<ActivateAbility>().filter { it.sourceId == book }

    fun GameTestDriver.tokens(playerId: EntityId): List<EntityId> =
        getPermanents(playerId).filter { state.getEntity(it)?.get<TokenComponent>() != null }

    fun GameTestDriver.assertSingleToken(type: String, color: Color) {
        val token = tokens(player1).single()
        val card = state.getEntity(token)!!.get<CardComponent>()!!
        card.name shouldBe "$type Token"
        card.typeLine.subtypes.map { it.value } shouldBe listOf(type)
        val projected = state.projectedState
        projected.isCreature(token) shouldBe true
        projected.getColors(token) shouldBe setOf(color.name)
        projected.getPower(token) shouldBe 1
        projected.getToughness(token) shouldBe 1
    }

    for ((label, color) in options) {
        test("choosing $label offers one ability, which makes a 1/1 $label") {
            val d = setup()
            val book = d.castChoosing(label)
            d.giveColorlessMana(d.player1, 3)

            d.submit(d.bookActivations(book).single()).error shouldBe null
            d.isTapped(book) shouldBe true
            d.tokens(d.player1).shouldBeEmpty()
            d.bothPass()

            d.assertSingleToken(label.substringAfter(' '), color)
        }
    }

    test("the abilities of the options that weren't chosen can't be activated") {
        val d = setup()
        val book = d.castChoosing("red Goblin")
        d.giveColorlessMana(d.player1, 3)
        val chosen = d.bookActivations(book).single().abilityId

        SarpadianEmpiresVolVII.activatedAbilities.map { it.id }.filter { it != chosen }.forEach { other ->
            d.submitExpectFailure(ActivateAbility(playerId = d.player1, sourceId = book, abilityId = other))
        }
        d.isTapped(book) shouldBe false
    }

    test("the token is still the chosen one when the Book is destroyed in response") {
        val d = setup()
        val book = d.castChoosing("blue Camarid")
        d.giveColorlessMana(d.player1, 3)
        d.submit(d.bookActivations(book).single()).error shouldBe null

        d.passPriority(d.player1).error shouldBe null
        val grudge = d.putCardInHand(d.player2, AncientGrudge.name)
        d.giveMana(d.player2, Color.RED, 2)
        d.castSpell(d.player2, grudge, listOf(book)).error shouldBe null
        d.bothPass()
        (book in d.getGraveyard(d.player1)) shouldBe true
        d.tokens(d.player1).shouldBeEmpty()

        d.bothPass()
        d.assertSingleToken("Camarid", Color.BLUE)
    }
})
