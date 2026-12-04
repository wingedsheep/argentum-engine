package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.IgnoreStaticEffect
import com.wingedsheep.engine.core.LibrarySearchedEvent
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.core.StaticEffectIgnoredEvent
import com.wingedsheep.engine.handlers.effects.library.LibrarySearchRestrictions
import com.wingedsheep.engine.state.components.player.IgnoresStaticEffectsComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.PlayersCantSearchLibraries
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.values.DynamicAmount
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * The CR 116.2d special action on [PlayersCantSearchLibraries.ignoreCost] — "Any player may pay {2}
 * for that player to ignore this effect until end of turn" (Leonin Arbiter) — pinned against the
 * card's rulings:
 *
 *  - paying is a special action any player may take any time they have priority: no stack, the
 *    payer keeps priority;
 *  - it frees only the payer, and every library for them, for the rest of the turn;
 *  - with two such permanents a player must pay for each;
 *  - it ends at end of turn; a permanent that has lost its abilities offers nothing to pay for.
 */
class IgnoreStaticEffectSpecialActionTest : FunSpec({
    val arbiter = card("Test Arbiter") { manaCost = "{1}{W}"; typeLine = "Creature — Cat Cleric"; power = 2; toughness = 2
        staticAbility { ability = PlayersCantSearchLibraries(Player.Each, ignoreCost = ManaCost.parse("{2}")) } }
    val mandatoryTutor = card("Mandatory Tutor") { manaCost = "{0}"; typeLine = "Sorcery"
        spell { effect = Patterns.Library.searchLibrary(GameObjectFilter.Any) } }
    val everyoneTutors = card("Everyone Tutors") { manaCost = "{0}"; typeLine = "Sorcery"
        spell { effect = Patterns.Library.eachPlayerSearchesLibrary(GameObjectFilter.Any, DynamicAmount.Fixed(1)) } }
    // "Exile target creature you control, then return it to the battlefield" (Momentary Blink).
    val blink = card("Blink Arbiter") { manaCost = "{0}"; typeLine = "Instant"
        spell { val t = target(TargetFilter.CreatureYouControl); effect = Effects.Exile(t) then Effects.Move(t, Zone.BATTLEFIELD) } }
    val mute = card("Mute Arbiter") { manaCost = "{0}"; typeLine = "Instant"
        spell { val t = target(TargetFilter.Permanent); effect = Effects.RemoveAllAbilities(t) } }

    fun driver() = GameTestDriver().apply {
        registerCards(TestCards.all + listOf(arbiter, mandatoryTutor, everyoneTutors, blink, mute))
        initMirrorMatch(Deck.of("Island" to 40)); passPriorityUntil(Step.PRECOMBAT_MAIN)
    }
    fun GameTestDriver.ignoreOffers(p: EntityId) = legalActions(p).filter { it.actionType == "IgnoreStaticEffect" }
    fun GameTestDriver.castAndResolve(p: EntityId, name: String) {
        castSpell(p, putCardInHand(p, name)).error shouldBe null
        bothPass()
    }
    fun GameTestDriver.twoLands(p: EntityId) = repeat(2) { putLandOnBattlefield(p, "Plains") }

    test("without paying, even the Arbiter's controller can't search") {
        val d = driver(); val me = d.activePlayer!!
        d.putPermanentOnBattlefield(me, "Test Arbiter")
        val events = d.run { castSpell(me, putCardInHand(me, "Mandatory Tutor")).error shouldBe null; bothPass().events }
        d.state.pendingDecision shouldBe null
        events.any { it is LibrarySearchedEvent } shouldBe false
    }

    test("paying {2} is a special action: no stack, priority kept, mana spent, and the payer may search") {
        val d = driver(); val me = d.activePlayer!!
        val arb = d.putPermanentOnBattlefield(me, "Test Arbiter")
        d.twoLands(me)
        val offer = d.ignoreOffers(me).single()
        offer.affordable shouldBe true
        offer.manaCostString shouldBe "{2}"

        val result = d.submitSuccess(IgnoreStaticEffect(me, arb))
        result.events.filterIsInstance<StaticEffectIgnoredEvent>().single().sourceId shouldBe arb
        withClue("nothing went on the stack") { d.state.stack.shouldBeEmpty() }
        withClue("the payer keeps priority") { d.state.priorityPlayerId shouldBe me }
        withClue("both lands paid the {2}") { d.getLands(me).all { d.isTapped(it) } shouldBe true }
        withClue("not offered again this turn") { d.ignoreOffers(me).shouldBeEmpty() }
        d.submit(IgnoreStaticEffect(me, arb)).error.shouldNotBeNull()

        d.castAndResolve(me, "Mandatory Tutor")
        d.state.pendingDecision.shouldBeInstanceOf<SelectCardsDecision>()
    }

    test("an opponent's Arbiter binds the player too, and paying frees only the payer") {
        val d = driver(); val me = d.activePlayer!!; val opp = d.getOpponent(me)
        val arb = d.putPermanentOnBattlefield(opp, "Test Arbiter")
        d.twoLands(me)
        d.submitSuccess(IgnoreStaticEffect(me, arb))
        d.castAndResolve(me, "Everyone Tutors")
        val mine = d.state.pendingDecision.shouldBeInstanceOf<SelectCardsDecision>()
        mine.playerId shouldBe me
        d.submitCardSelection(me, emptyList()).error shouldBe null
        withClue("the opponent didn't pay, so their search finds nothing and asks nothing") {
            d.state.pendingDecision shouldBe null
        }
    }

    test("with two Arbiters a player must pay for each") {
        val d = driver(); val me = d.activePlayer!!
        val first = d.putPermanentOnBattlefield(me, "Test Arbiter")
        val second = d.putPermanentOnBattlefield(me, "Test Arbiter")
        repeat(4) { d.putLandOnBattlefield(me, "Plains") }
        d.ignoreOffers(me) shouldHaveSize 2
        d.submitSuccess(IgnoreStaticEffect(me, first))
        LibrarySearchRestrictions.isSearchForbidden(d.state, me, me, listOf(me)) shouldBe true
        d.ignoreOffers(me).single().action shouldBe IgnoreStaticEffect(me, second)
        d.submitSuccess(IgnoreStaticEffect(me, second))
        LibrarySearchRestrictions.isSearchForbidden(d.state, me, me, listOf(me)) shouldBe false
    }

    test("the offer is listed unaffordable without the mana, and paying it then fails") {
        val d = driver(); val me = d.activePlayer!!
        val arb = d.putPermanentOnBattlefield(me, "Test Arbiter")
        d.ignoreOffers(me).single().affordable shouldBe false
        d.submit(IgnoreStaticEffect(me, arb)).error.shouldNotBeNull()
    }

    test("only a player with priority may pay") {
        val d = driver(); val me = d.activePlayer!!; val opp = d.getOpponent(me)
        val arb = d.putPermanentOnBattlefield(me, "Test Arbiter")
        d.twoLands(opp)
        d.ignoreOffers(opp).shouldBeEmpty()
        d.submit(IgnoreStaticEffect(opp, arb)).error.shouldNotBeNull()
    }

    test("the payment ends at end of turn") {
        val d = driver(); val me = d.activePlayer!!; val opp = d.getOpponent(me)
        val arb = d.putPermanentOnBattlefield(me, "Test Arbiter")
        d.twoLands(me)
        d.submitSuccess(IgnoreStaticEffect(me, arb))
        d.passPriorityUntil(Step.END)
        d.passPriorityUntil(Step.UPKEEP)
        d.activePlayer shouldBe opp
        d.state.getEntity(me)!!.has<IgnoresStaticEffectsComponent>() shouldBe false
        LibrarySearchRestrictions.ignoreCost(d.state, me, arb) shouldBe ManaCost.parse("{2}")
        LibrarySearchRestrictions.isSearchForbidden(d.state, me, me, listOf(me)) shouldBe true
    }

    test("an Arbiter that leaves and returns is a new object, and its ban binds again (CR 400.7)") {
        val d = driver(); val me = d.activePlayer!!
        val arb = d.putPermanentOnBattlefield(me, "Test Arbiter")
        d.twoLands(me)
        d.submitSuccess(IgnoreStaticEffect(me, arb))
        LibrarySearchRestrictions.isSearchForbidden(d.state, me, me, listOf(me)) shouldBe false

        d.castSpell(me, d.putCardInHand(me, "Blink Arbiter"), listOf(arb)).error shouldBe null
        d.bothPass()
        val returned = d.findPermanent(me, "Test Arbiter").shouldNotBeNull()
        LibrarySearchRestrictions.isSearchForbidden(d.state, me, me, listOf(me)) shouldBe true
        LibrarySearchRestrictions.ignoreCost(d.state, me, returned) shouldBe ManaCost.parse("{2}")
        d.ignoreOffers(me).single().action shouldBe IgnoreStaticEffect(me, returned)
    }

    test("an Arbiter that has lost its abilities forbids nothing and offers nothing") {
        val d = driver(); val me = d.activePlayer!!
        val arb = d.putPermanentOnBattlefield(me, "Test Arbiter")
        d.castSpell(me, d.putCardInHand(me, "Mute Arbiter"), listOf(arb)).error shouldBe null
        d.bothPass()
        d.ignoreOffers(me).shouldBeEmpty()
        d.castAndResolve(me, "Mandatory Tutor")
        d.state.pendingDecision.shouldBeInstanceOf<SelectCardsDecision>()
    }
})
