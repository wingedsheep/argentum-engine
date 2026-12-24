package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.AlternativeCostType
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.ChooseOptionDecision
import com.wingedsheep.engine.core.OptionChosenResponse
import com.wingedsheep.engine.core.PaymentStrategy
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.tsp.cards.MishraArtificerProdigy
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Mishra, Artificer Prodigy (TSP #243) — "Whenever you cast an artifact spell, you may search your
 * graveyard, hand, and/or library for a card with the same name as that spell and put it onto the
 * battlefield. If you search your library this way, shuffle."
 *
 * Besides the search itself: "that spell" keeps the name it was cast with. A spell countered in
 * response still names its card — including one cast as the back face of a modal double-faced card,
 * whose card shows its front face again in the graveyard.
 */
class MishraArtificerProdigyScenarioTest : FunSpec({

    val allZones = "Search your graveyard, hand, and library"
    val graveyardAndHand = "Search your graveyard and hand"

    val relic = card("Test Relic") {
        manaCost = "{1}"
        typeLine = "Artifact"
    }
    val frontFace = card("Test Tinkerer") {
        manaCost = "{U}"
        typeLine = "Creature — Human"
        power = 1
        toughness = 1
    }
    val backFace = card("Test Engine") {
        manaCost = "{2}"
        typeLine = "Artifact"
    }
    // Shares the back face's name, so a search for the spell's name finds it and never the front.
    val loneEngine = card("Test Engine") {
        manaCost = "{2}"
        typeLine = "Artifact"
    }

    fun driver(vararg extra: CardDefinition): GameTestDriver {
        val d = GameTestDriver()
        d.registerCards(TestCards.all + listOf(MishraArtificerProdigy, relic) + extra)
        d.initMirrorMatch(deck = Deck.of("Island" to 40), startingPlayer = 0)
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        d.putCreatureOnBattlefield(d.player1, "Mishra, Artificer Prodigy")
        return d
    }

    fun GameTestDriver.castRelic(): EntityId {
        giveColorlessMana(player1, 1)
        val spell = putCardInHand(player1, "Test Relic")
        castSpell(player1, spell).error shouldBe null
        return spell
    }

    fun GameTestDriver.choose(option: String) {
        val choice = state.pendingDecision.shouldBeInstanceOf<ChooseOptionDecision>()
        submitDecision(player1, OptionChosenResponse(choice.id, choice.options.indexOf(option))).error shouldBe null
    }

    /** The opponent counters [spell] with Mishra's trigger still on the stack. */
    fun GameTestDriver.counterInResponse(spell: EntityId) {
        val opp = getOpponent(player1)
        passPriority(player1)
        giveMana(opp, Color.BLUE, 2)
        castSpellWithTargets(opp, putCardInHand(opp, "Counterspell"), listOf(ChosenTarget.Spell(spell))).error shouldBe null
        bothPass()
        getGraveyard(player1).contains(spell) shouldBe true
    }

    test("searching all three zones offers every same-named card and puts one onto the battlefield") {
        val d = driver()
        val inHand = d.putCardInHand(d.player1, "Test Relic")
        val inGraveyard = d.putCardInGraveyard(d.player1, "Test Relic")
        val inLibrary = d.putCardOnTopOfLibrary(d.player1, "Test Relic")
        d.castRelic()
        d.bothPass()
        d.choose(allZones)

        d.state.pendingDecision.shouldBeInstanceOf<SelectCardsDecision>().options shouldContainExactlyInAnyOrder
            listOf(inHand, inGraveyard, inLibrary)
        d.submitCardSelection(d.player1, listOf(inLibrary)).error shouldBe null

        withClue("it enters while the spell is still on the stack") {
            d.getPermanents(d.player1).contains(inLibrary) shouldBe true
            d.stackSize shouldBe 1
        }
        withClue("put onto the battlefield, not cast: no second trigger") {
            d.bothPass()
            d.stackSize shouldBe 0
        }
    }

    test("leaving the library out neither offers its cards nor shuffles it") {
        val d = driver()
        val inHand = d.putCardInHand(d.player1, "Test Relic")
        d.putCardOnTopOfLibrary(d.player1, "Test Relic")
        val before = d.state.getLibrary(d.player1)
        d.castRelic()
        d.bothPass()
        d.choose(graveyardAndHand)

        d.state.pendingDecision.shouldBeInstanceOf<SelectCardsDecision>().options shouldBe listOf(inHand)
        d.submitCardSelection(d.player1, listOf(inHand)).error shouldBe null
        d.state.getLibrary(d.player1) shouldBe before
    }

    test("a countered spell still names its card, and is itself found in the graveyard") {
        val d = driver()
        val spell = d.castRelic()
        d.counterInResponse(spell)
        d.bothPass()
        d.choose(graveyardAndHand)

        d.submitCardSelection(d.player1, listOf(spell)).error shouldBe null
        d.getPermanents(d.player1).contains(spell) shouldBe true
    }

    test("a countered modal back face is looked for by the name it was cast with") {
        val d = driver(CardDefinition.modalDoubleFacedPermanent(frontFace, backFace))
        val spell = d.putCardInHand(d.player1, "Test Tinkerer")
        d.registerCard(loneEngine)
        val engine = d.putCardInHand(d.player1, "Test Engine")
        d.giveColorlessMana(d.player1, 2)
        d.submit(
            CastSpell(
                d.player1,
                spell,
                paymentStrategy = PaymentStrategy.FromPool,
                useAlternativeCost = true,
                alternativeCostType = AlternativeCostType.MODAL_BACK_FACE,
            )
        ).error shouldBe null
        d.counterInResponse(spell)
        withClue("only its front face shows in the graveyard") { d.getCardName(spell) shouldBe "Test Tinkerer" }
        d.bothPass()
        d.choose(graveyardAndHand)

        d.state.pendingDecision.shouldBeInstanceOf<SelectCardsDecision>().options shouldBe listOf(engine)
    }

    test("a nonartifact spell doesn't trigger it") {
        val d = driver()
        d.giveMana(d.player1, Color.GREEN, 2)
        d.castSpell(d.player1, d.putCardInHand(d.player1, "Grizzly Bears")).error shouldBe null
        d.stackSize shouldBe 1
        d.state.pendingDecision shouldBe null
        d.getGraveyard(d.player1).shouldBeEmpty()
    }
})
