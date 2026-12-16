package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.Outcome
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.battlefield.SuspendedComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.fut.cards.Epochrasite
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * Epochrasite — {2} Artifact Creature — Construct 1/1 (Future Sight).
 *
 * "This creature enters with three +1/+1 counters on it if you didn't cast it from your hand.
 * When this creature dies, exile it with three time counters on it and it gains suspend."
 *
 * Cast from hand it's a plain 1/1. When it dies it goes graveyard → exile with three time
 * counters and suspend; cast off suspend (from exile, not hand) it enters as a 4/4 with haste.
 */
class EpochrasiteScenarioTest : FunSpec({

    fun driver() = GameTestDriver().apply {
        registerCards(TestCards.all + listOf(Epochrasite))
        initMirrorMatch(deck = Deck.of("Island" to 40))
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    fun GameTestDriver.counters(id: EntityId, type: CounterType) =
        state.getEntity(id)?.get<CountersComponent>()?.getCount(type) ?: 0

    test("cast from hand it enters with no counters; when it dies it is suspended and returns as a hasty 4/4") {
        val d = driver()
        val owner = d.activePlayer!!

        val epochrasite = d.putCardInHand(owner, "Epochrasite")
        d.giveColorlessMana(owner, 2)
        d.castSpell(owner, epochrasite).outcome shouldBe Outcome.Done
        d.bothPass()

        d.findPermanent(owner, "Epochrasite") shouldBe epochrasite
        d.counters(epochrasite, CounterType.PLUS_ONE_PLUS_ONE) shouldBe 0
        d.state.projectedState.getPower(epochrasite) shouldBe 1

        // Kill it: the dies trigger exiles it from the graveyard with three time counters and suspend.
        val bolt = d.putCardInHand(owner, "Lightning Bolt")
        d.giveMana(owner, Color.RED, 1)
        d.castSpell(owner, bolt, listOf(epochrasite)).outcome shouldBe Outcome.Done
        d.bothPass() // Bolt resolves; Epochrasite dies and its trigger goes on the stack
        d.bothPass() // dies trigger resolves

        d.getGraveyard(owner).contains(epochrasite) shouldBe false
        d.getExile(owner).contains(epochrasite) shouldBe true
        d.counters(epochrasite, CounterType.TIME) shouldBe 3
        d.state.getEntity(epochrasite)?.has<SuspendedComponent>() shouldBe true

        // Count down through three of its owner's upkeeps.
        repeat(3) {
            do {
                d.passPriorityUntil(Step.PRECOMBAT_MAIN)
                d.passPriorityUntil(Step.UPKEEP)
            } while (d.activePlayer != owner)
            d.bothPass()
        }
        d.counters(epochrasite, CounterType.TIME) shouldBe 0
        d.bothPass() // the last-counter cast trigger
        d.submitYesNo(owner, true)
        d.bothPass() // the creature spell resolves

        // Cast from exile — not from hand — so it enters with three +1/+1 counters, and with haste.
        d.findPermanent(owner, "Epochrasite") shouldBe epochrasite
        d.counters(epochrasite, CounterType.PLUS_ONE_PLUS_ONE) shouldBe 3
        d.state.projectedState.getPower(epochrasite) shouldBe 4
        d.state.projectedState.getToughness(epochrasite) shouldBe 4
        d.state.projectedState.hasKeyword(epochrasite, Keyword.HASTE) shouldBe true
    }
})
