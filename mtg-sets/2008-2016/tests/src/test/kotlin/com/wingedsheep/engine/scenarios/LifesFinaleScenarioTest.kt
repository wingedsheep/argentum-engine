package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.LibraryShuffledEvent
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.nph.cards.LifesFinale
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContainAll
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Life's Finale — destroy all creatures, then the caster searches target opponent's library for up
 * to three creature cards, which go to that opponent's graveyard before that player shuffles.
 */
class LifesFinaleScenarioTest : FunSpec({

    fun newGame(): GameTestDriver = GameTestDriver().apply {
        registerCards(TestCards.all + LifesFinale)
        initMirrorMatch(deck = Deck.of("Mountain" to 40))
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    fun GameTestDriver.castFinale(me: EntityId, target: EntityId) =
        putCardInHand(me, "Life's Finale").let { finale ->
            giveMana(me, Color.BLACK, 6)
            castSpell(me, finale, listOf(target))
        }

    test("destroys every creature first, then the caster takes up to three creature cards from the library") {
        val d = newGame()
        val me = d.activePlayer!!
        val opp = d.getOpponent(me)
        val mine = d.putCreatureOnBattlefield(me, "Savannah Lions")
        val theirs = d.putCreatureOnBattlefield(opp, "Grizzly Bears")
        val inLibrary = (1..4).map { d.putCardOnTopOfLibrary(opp, "Grizzly Bears") }
        val librarySize = d.state.getLibrary(opp).size

        d.castFinale(me, opp).error shouldBe null
        d.bothPass()

        // The board is already clear by the time the caster searches.
        d.getCreatures(me) shouldBe emptyList()
        d.getCreatures(opp) shouldBe emptyList()
        d.getGraveyard(me).contains(mine) shouldBe true
        d.getGraveyard(opp) shouldContainExactlyInAnyOrder listOf(theirs)

        val decision = d.pendingDecision.shouldBeInstanceOf<SelectCardsDecision>()
        decision.playerId shouldBe me
        decision.minSelections shouldBe 0
        decision.maxSelections shouldBe 3
        decision.options shouldContainExactlyInAnyOrder inLibrary
        // The caster looks through the whole library; noncreatures can't be taken.
        decision.options.size + decision.nonSelectableOptions.size shouldBe librarySize

        val taken = inLibrary.take(3)
        val result = d.submitCardSelection(me, taken)
        result.error shouldBe null
        d.getGraveyard(opp) shouldContainAll taken
        d.getGraveyard(opp).contains(inLibrary[3]) shouldBe false
        d.state.getLibrary(opp).size shouldBe librarySize - 3
        result.events.filterIsInstance<LibraryShuffledEvent>().map { it.playerId } shouldBe listOf(opp)
    }

    test("the caster may find fewer than three, or none, and the opponent still shuffles") {
        val d = newGame()
        val me = d.activePlayer!!
        val opp = d.getOpponent(me)
        d.putCardOnTopOfLibrary(opp, "Grizzly Bears")
        val librarySize = d.state.getLibrary(opp).size

        d.castFinale(me, opp).error shouldBe null
        d.bothPass()
        d.pendingDecision.shouldBeInstanceOf<SelectCardsDecision>().maxSelections shouldBe 1

        val result = d.submitCardSelection(me, emptyList())
        result.error shouldBe null
        d.getGraveyard(opp) shouldBe emptyList()
        d.state.getLibrary(opp).size shouldBe librarySize
        result.events.filterIsInstance<LibraryShuffledEvent>().map { it.playerId } shouldBe listOf(opp)
    }

    test("only an opponent is a legal target") {
        val d = newGame()
        val me = d.activePlayer!!
        d.castFinale(me, me).error shouldNotBe null
    }
})
