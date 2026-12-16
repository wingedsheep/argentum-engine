package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.fut.cards.LostAuramancers
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Lost Auramancers (FUT #11) — "Vanishing 3. When this creature dies, if it had no time counters on
 * it, you may search your library for an enchantment card, put it onto the battlefield, then shuffle."
 *
 * The intervening "if" reads the time counters it had as it died (last-known information), and the
 * search is optional.
 */
class LostAuramancersScenarioTest : FunSpec({

    val kill = card("Lost Auramancers Test Kill") {
        manaCost = "{B}"; typeLine = "Instant"
        spell { effect = Effects.Destroy(target(TargetFilter.Creature)) }
    }

    fun driver() = GameTestDriver().apply {
        registerCards(TestCards.all + listOf(LostAuramancers, kill))
        initMirrorMatch(deck = Deck.of("Plains" to 40), startingPlayer = 0)
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    /**
     * Resolve the stack, answering the "you may search" prompt with [search] and picking the
     * Test Enchantment from the library. Returns whether the trigger asked at all.
     */
    fun GameTestDriver.settle(search: Boolean = true): Boolean {
        var asked = false
        var guard = 0
        while ((stackSize > 0 || state.pendingDecision != null) && guard++ < 40) {
            when (val decision = state.pendingDecision) {
                is YesNoDecision -> { asked = true; submitYesNo(player1, search) }
                is SelectCardsDecision -> {
                    asked = true
                    val pick = decision.options.firstOrNull { getCardName(it) == "Test Enchantment" }
                    submitCardSelection(player1, listOfNotNull(pick))
                }
                null -> bothPass()
                else -> autoResolveDecision()
            }
        }
        return asked
    }

    fun GameTestDriver.castAuramancers(): EntityId {
        giveMana(player1, Color.WHITE, 4)
        val id = putCardInHand(player1, "Lost Auramancers")
        castSpell(player1, id).error shouldBe null
        bothPass()
        return id
    }

    fun GameTestDriver.destroy(victim: EntityId) {
        giveMana(player1, Color.BLACK, 1)
        castSpell(player1, putCardInHand(player1, kill.name), listOf(victim)).error shouldBe null
        bothPass()
    }

    fun GameTestDriver.timeCounters(id: EntityId): Int =
        state.getEntity(id)?.get<CountersComponent>()?.getCount(CounterType.TIME) ?: 0

    test("vanishing away lets it fetch an enchantment onto the battlefield") {
        val d = driver()
        val auramancers = d.castAuramancers()
        d.timeCounters(auramancers) shouldBe 3

        var asked = false
        repeat(3) { round ->
            d.passPriorityUntil(Step.END)
            // Placed only now so no earlier draw step takes it; the search happens this upkeep.
            if (round == 2) d.putCardOnTopOfLibrary(d.player1, "Test Enchantment")
            d.passPriorityUntil(Step.UPKEEP, d.player1)
            asked = d.settle() || asked
        }

        asked shouldBe true
        d.getGraveyard(d.player1) shouldContain auramancers
        d.findPermanent(d.player1, "Test Enchantment") shouldNotBe null
    }

    test("destroyed while it still has time counters, the trigger does nothing") {
        val d = driver()
        d.putCardOnTopOfLibrary(d.player1, "Test Enchantment")
        val auramancers = d.castAuramancers()
        d.destroy(auramancers)

        d.settle() shouldBe false
        d.getGraveyard(d.player1) shouldContain auramancers
        d.findPermanent(d.player1, "Test Enchantment") shouldBe null
    }

    test("destroyed with no time counters left, it still searches") {
        val d = driver()
        d.putCardOnTopOfLibrary(d.player1, "Test Enchantment")
        val auramancers = d.castAuramancers()
        d.addComponent(auramancers, CountersComponent())
        d.destroy(auramancers)

        d.settle() shouldBe true
        d.findPermanent(d.player1, "Test Enchantment") shouldNotBe null
    }

    test("declining the search leaves the enchantment in the library") {
        val d = driver()
        d.putCardOnTopOfLibrary(d.player1, "Test Enchantment")
        val auramancers = d.castAuramancers()
        d.addComponent(auramancers, CountersComponent())
        d.destroy(auramancers)

        d.settle(search = false) shouldBe true
        d.findPermanent(d.player1, "Test Enchantment") shouldBe null
    }
})
