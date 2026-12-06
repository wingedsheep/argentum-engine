package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.player.LibrariesSearchedThisTurnComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.EmitLibrarySearchedEventEffect
import com.wingedsheep.sdk.scripting.values.DynamicAmount
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * `TurnTracker.LIBRARY_SEARCHES` — how many times a player searched their own library this turn
 * (CR 701.23). One per search, found card or not (CR 701.23b); a search of another player's library
 * doesn't count for the searcher; the tally clears at end of turn.
 */
class LibrarySearchTurnTrackerTest : FunSpec({
    val tutor = card("Plain Tutor") {
        manaCost = "{0}"
        typeLine = "Sorcery"
        spell { effect = Patterns.Library.searchLibrary(GameObjectFilter.Any) }
    }
    val emptyTutor = card("Futile Tutor") {
        manaCost = "{0}"
        typeLine = "Sorcery"
        // Nothing in an all-Island library is an artifact: the search finds nothing.
        spell { effect = Patterns.Library.searchLibrary(GameObjectFilter.Artifact) }
    }
    val everyoneTutors = card("Everyone Tutors") {
        manaCost = "{0}"
        typeLine = "Sorcery"
        spell { effect = Patterns.Library.eachPlayerSearchesLibrary(GameObjectFilter.Any, DynamicAmount.Fixed(1)) }
    }
    val graspTutor = card("Grasp Tutor") {
        manaCost = "{0}"
        typeLine = "Sorcery"
        spell {
            val opponent = target(Targets.Opponent)
            effect = Effects.Pipeline {
                val library = gather(CardSource.FromZone(Zone.LIBRARY, opponent.asPlayer), search = true)
                val found = chooseExactly(1, from = library, prompt = "Search your opponent's library for a card")
                moveTracked(found, CardDestination.ToZone(Zone.EXILE, opponent.asPlayer))
                run(Effects.ShuffleLibrary(opponent))
                run(EmitLibrarySearchedEventEffect)
            }
        }
    }

    fun driver() = GameTestDriver().apply {
        registerCards(TestCards.all + listOf(tutor, emptyTutor, everyoneTutors, graspTutor))
        initMirrorMatch(Deck.of("Island" to 40), skipMulligans = true)
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }
    fun GameTestDriver.castAndResolve(p: EntityId, name: String, targets: List<EntityId> = emptyList()) {
        castSpell(p, putCardInHand(p, name), targets = targets).error shouldBe null
        var guard = 0
        while ((pendingDecision != null || stackSize > 0) && guard++ < 40) {
            if (pendingDecision != null) autoResolveDecision() else bothPass()
        }
    }
    fun GameTestDriver.searches(p: EntityId): Int =
        state.getEntity(p)?.get<LibrariesSearchedThisTurnComponent>()?.count ?: 0

    test("each search of your own library counts once") {
        val d = driver(); val me = d.activePlayer!!; val opp = d.getOpponent(me)
        d.castAndResolve(me, "Plain Tutor")
        d.searches(me) shouldBe 1
        d.castAndResolve(me, "Plain Tutor")
        d.searches(me) shouldBe 2
        withClue("the other player didn't search") { d.searches(opp) shouldBe 0 }
    }

    test("a search that finds nothing is still a search (CR 701.23b)") {
        val d = driver(); val me = d.activePlayer!!
        d.castAndResolve(me, "Futile Tutor")
        d.searches(me) shouldBe 1
    }

    test("each player searching their own library counts for each of them") {
        val d = driver(); val me = d.activePlayer!!; val opp = d.getOpponent(me)
        d.castAndResolve(me, "Everyone Tutors")
        d.searches(me) shouldBe 1
        d.searches(opp) shouldBe 1
    }

    test("searching an opponent's library is not searching your own") {
        val d = driver(); val me = d.activePlayer!!; val opp = d.getOpponent(me)
        d.castAndResolve(me, "Grasp Tutor", targets = listOf(opp))
        withClue("the searched library's owner didn't search") { d.searches(opp) shouldBe 0 }
        withClue("the searcher didn't search their own library") { d.searches(me) shouldBe 0 }
    }

    test("the tally clears at end of turn") {
        val d = driver(); val me = d.activePlayer!!
        d.castAndResolve(me, "Plain Tutor")
        d.searches(me) shouldBe 1
        d.passPriorityUntil(Step.UPKEEP)
        d.searches(me) shouldBe 0
    }
})
