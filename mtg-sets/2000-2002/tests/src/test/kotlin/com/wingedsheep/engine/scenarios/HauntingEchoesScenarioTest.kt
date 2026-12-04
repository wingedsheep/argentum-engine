package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.LibraryShuffledEvent
import com.wingedsheep.engine.core.Outcome
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.state.ZoneKey
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.ody.cards.HauntingEchoes
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Haunting Echoes — every non-basic-land card leaves the target player's graveyard, each exiled
 * card drives its own library search for its name, the searcher may leave matches behind, and
 * that player shuffles once at the end.
 */
class HauntingEchoesScenarioTest : FunSpec({

    fun driver(): GameTestDriver {
        val d = GameTestDriver()
        d.registerCards(TestCards.all + HauntingEchoes)
        d.initMirrorMatch(deck = Deck.of("Swamp" to 40), skipMulligans = true, startingPlayer = 0)
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        return d
    }

    fun GameTestDriver.castAt(player: EntityId) {
        giveMana(player1, Color.BLACK, 5)
        val spell = putCardInHand(player1, "Haunting Echoes")
        castSpellWithTargets(player1, spell, listOf(ChosenTarget.Player(player))).outcome shouldBe Outcome.Done
        bothPass()
    }

    fun GameTestDriver.library(player: EntityId): List<EntityId> =
        state.getZone(ZoneKey(player, Zone.LIBRARY))

    fun GameTestDriver.shufflesSince(eventCount: Int): List<EntityId> =
        events.drop(eventCount).filterIsInstance<LibraryShuffledEvent>().map { it.playerId }

    /** Answer each per-card search decision with [pick] over its options, until none is pending. */
    fun GameTestDriver.answerSearches(pick: (List<EntityId>) -> List<EntityId>): Int {
        var searches = 0
        while (pendingDecision != null) {
            val decision = pendingDecision.shouldBeInstanceOf<SelectCardsDecision>()
            decision.playerId shouldBe player1
            decision.minSelections shouldBe 0
            submitCardSelection(player1, pick(decision.options)).error shouldBe null
            searches++
        }
        return searches
    }

    test("exiles the graveyard except basic lands, then the same-named library cards, and that player shuffles") {
        val d = driver()
        val courserInYard = d.putCardInGraveyard(d.player2, "Centaur Courser")
        val lionsInYard = d.putCardInGraveyard(d.player2, "Savannah Lions")
        val swampInYard = d.putCardInGraveyard(d.player2, "Swamp")
        val courserInLibrary = d.putCardOnTopOfLibrary(d.player2, "Centaur Courser")
        val lionsInLibrary = d.putCardOnTopOfLibrary(d.player2, "Savannah Lions")
        val myCourser = d.putCardOnTopOfLibrary(d.player1, "Centaur Courser")
        val before = d.events.size

        d.castAt(d.player2)
        d.answerSearches { options -> options } shouldBe 2

        d.getExile(d.player2) shouldContainExactlyInAnyOrder
            listOf(courserInYard, lionsInYard, courserInLibrary, lionsInLibrary)
        d.getGraveyard(d.player2) shouldContain swampInYard
        d.library(d.player1) shouldContain myCourser
        d.shufflesSince(before) shouldBe listOf(d.player2)
    }

    test("the searcher may leave same-named cards in the library") {
        val d = driver()
        val courserInYard = d.putCardInGraveyard(d.player2, "Centaur Courser")
        val courserInLibrary = d.putCardOnTopOfLibrary(d.player2, "Centaur Courser")

        d.castAt(d.player2)
        d.answerSearches { emptyList() } shouldBe 1

        d.getExile(d.player2) shouldBe listOf(courserInYard)
        d.library(d.player2) shouldContain courserInLibrary
    }

    test("a graveyard of only basic lands exiles nothing but the player still shuffles") {
        val d = driver()
        val swampInYard = d.putCardInGraveyard(d.player2, "Swamp")
        val before = d.events.size

        d.castAt(d.player2)
        d.answerSearches { it } shouldBe 0

        d.getGraveyard(d.player2) shouldContain swampInYard
        d.getExile(d.player2) shouldNotContain swampInYard
        d.shufflesSince(before) shouldBe listOf(d.player2)
    }
})
