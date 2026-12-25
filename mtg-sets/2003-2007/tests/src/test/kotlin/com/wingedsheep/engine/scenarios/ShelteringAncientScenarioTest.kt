package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.csp.cards.ShelteringAncient
import com.wingedsheep.mtg.sets.definitions.hou.cards.Solemnity
import com.wingedsheep.mtg.sets.definitions.rav.cards.DoublingSeason
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.CantReceiveCounters
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

class ShelteringAncientScenarioTest : FunSpec({
    fun creature(name: String, forbidden: CounterType? = null, locked: Boolean = false) = card(name) {
        manaCost = "{1}"
        typeLine = "Creature — Bear"
        power = 1
        toughness = 1
        if (locked) staticAbility { ability = CantReceiveCounters(filter = GroupFilter.source(), counterType = forbidden) }
    }
    val bear = creature("Test Bear")
    val sealed = creature("Test Sealed Bear", locked = true)
    val noPlus = creature("Test No Plus Bear", forbidden = CounterType.PLUS_ONE_PLUS_ONE, locked = true)
    val noMinus = creature("Test No Minus Bear", forbidden = CounterType.MINUS_ONE_MINUS_ONE, locked = true)
    val shy = card("Test Shy Bear") {
        manaCost = "{1}"
        typeLine = "Creature — Bear"
        power = 1
        toughness = 1
        keywords(Keyword.SHROUD)
    }

    /** The last player's turn is under way; the first player's upkeep, with the Ancient, comes next. */
    class Table(playerCount: Int = 2, age: Int = 0) {
        val d = GameTestDriver().apply {
            registerCards(TestCards.all + listOf(ShelteringAncient, Solemnity, DoublingSeason, bear, sealed, noPlus, noMinus, shy))
        }
        val players = d.initMultiplayer(List(playerCount) { Deck.of("Forest" to 40) }, startingPlayer = playerCount - 1)
        val me: EntityId = players[0]
        val ancient: EntityId
        init {
            d.passPriorityUntil(Step.PRECOMBAT_MAIN)
            ancient = d.putCreatureOnBattlefield(me, "Sheltering Ancient")
            if (age > 0) d.addComponent(ancient, CountersComponent(mapOf(CounterType.AGE to age)))
        }

        fun resolveUpkeep() {
            d.passPriorityUntil(Step.UPKEEP, me)
            var passes = 0
            while (d.stackSize > 0 && d.pendingDecision == null && passes++ < 20) d.passPriority(d.priorityPlayer!!)
        }

        fun pay() = d.submitYesNo(me, true).error shouldBe null

        fun choose(creature: EntityId): List<EntityId> {
            val offered = d.pendingDecision.shouldBeInstanceOf<SelectCardsDecision>().options
            d.submitCardSelection(me, listOf(creature)).error shouldBe null
            return offered
        }

        fun plusCounters(id: EntityId) =
            d.state.getEntity(id)?.get<CountersComponent>()?.getCount(CounterType.PLUS_ONE_PLUS_ONE) ?: 0

        fun shouldBeSacrificedUnasked() {
            d.pendingDecision shouldBe null
            d.getGraveyard(me) shouldContain ancient
        }
        val survived get() = ancient in d.state.getBattlefield()
    }

    test("each age counter chooses any opponent's creature, the same one or another, ignoring shroud") {
        val t = Table(playerCount = 3, age = 2)
        val mine = t.d.putCreatureOnBattlefield(t.me, "Test Bear")
        val theirs = t.d.putCreatureOnBattlefield(t.players[1], "Test Bear")
        val shroud = t.d.putCreatureOnBattlefield(t.players[2], "Test Shy Bear")
        t.resolveUpkeep()
        t.pay()
        t.choose(shroud).shouldContainExactlyInAnyOrder(theirs, shroud)
        t.choose(theirs)
        t.choose(shroud)
        t.d.pendingDecision shouldBe null
        t.plusCounters(shroud) shouldBe 2
        t.plusCounters(theirs) shouldBe 1
        t.plusCounters(mine) shouldBe 0
        t.survived shouldBe true
    }

    test("declining sacrifices it and puts no counter anywhere") {
        val t = Table()
        val theirs = t.d.putCreatureOnBattlefield(t.players[1], "Test Bear")
        t.resolveUpkeep()
        t.d.submitYesNo(t.me, false).error shouldBe null
        t.plusCounters(theirs) shouldBe 0
        t.d.getGraveyard(t.me) shouldContain t.ancient
    }

    test("when no opponent controls a creature it can't be paid") {
        val t = Table()
        t.d.putCreatureOnBattlefield(t.me, "Test Bear")
        t.resolveUpkeep()
        t.shouldBeSacrificedUnasked()
    }

    test("creatures that can't have +1/+1 counters put on them can't pay") {
        val t = Table()
        t.d.putCreatureOnBattlefield(t.players[1], "Test Sealed Bear")
        t.d.putCreatureOnBattlefield(t.players[1], "Test No Plus Bear")
        t.resolveUpkeep()
        t.shouldBeSacrificedUnasked()
    }

    test("they aren't offered next to creatures that can, and a ban on another kind doesn't matter") {
        val t = Table()
        t.d.putCreatureOnBattlefield(t.players[1], "Test Sealed Bear")
        t.d.putCreatureOnBattlefield(t.players[1], "Test No Plus Bear")
        val open = t.d.putCreatureOnBattlefield(t.players[1], "Test Bear")
        val otherKind = t.d.putCreatureOnBattlefield(t.players[1], "Test No Minus Bear")
        t.resolveUpkeep()
        t.pay()
        t.choose(otherKind).shouldContainExactlyInAnyOrder(open, otherKind)
        t.plusCounters(otherKind) shouldBe 1
    }

    test("under Solemnity it can stay without age counters, but not with one") {
        for (age in 0..1) {
            val t = Table(age = age)
            t.d.putCreatureOnBattlefield(t.players[1], "Test Bear")
            t.d.putPermanentOnBattlefield(t.players[1], "Solemnity")
            t.resolveUpkeep()
            if (age == 0) {
                t.pay()
                t.d.pendingDecision shouldBe null
                t.survived shouldBe true
            } else {
                t.shouldBeSacrificedUnasked()
            }
        }
    }

    test("the counters pay a cost, so the opponent's Doubling Season doesn't double them") {
        val t = Table()
        val theirs = t.d.putCreatureOnBattlefield(t.players[1], "Test Bear")
        t.d.putPermanentOnBattlefield(t.players[1], "Doubling Season")
        t.resolveUpkeep()
        t.pay()
        t.plusCounters(theirs) shouldBe 1
    }
})
